package cm.voyagecam.trajet.infrastructure;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.trajet.application.TrajetApplicationService;
import cm.voyagecam.trajet.domain.model.Depart;
import cm.voyagecam.trajet.domain.port.*;
import cm.voyagecam.trajet.infrastructure.messaging.MessagingTrajetAdapter;
import cm.voyagecam.trajet.infrastructure.messaging.SiegeExpirationListener;
import cm.voyagecam.trajet.infrastructure.persistence.*;
import cm.voyagecam.trajet.infrastructure.redis.RedisSiegeLockAdapter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrajetAdaptersTest {

    @Mock private SpringDataDepartRepo departRepo;
    @Mock private SpringDataSiegeVenduRepo siegeRepo;
    @Mock private StringRedisTemplate redis;
    @Mock private ValueOperations<String, String> valueOps;
    @Mock private KafkaTemplate<String, String> kafka;
    @Mock private RabbitTemplate rabbit;
    @Mock private TrajetApplicationService appService;

    @Test
    void jpa_adapter_gere_depart_et_conflit_unique_siege() {
        TrajetJpaAdapter adapter = new TrajetJpaAdapter(departRepo, siegeRepo);
        Depart d = new Depart(UUID.randomUUID(), UUID.randomUUID(), "Yaoundé", "Douala",
                Instant.now().plusSeconds(7200), "VIP", 70, 70, 8000, 0L);
        DepartJpaEntity entity = DepartJpaEntity.fromDomain(d);

        when(departRepo.save(any())).thenReturn(entity);
        when(departRepo.findById(d.id())).thenReturn(Optional.of(entity));
        when(departRepo.findByVilleDepartIgnoreCaseAndVilleArriveeIgnoreCase("Yaoundé", "Douala")).thenReturn(List.of(entity));
        when(siegeRepo.existsByDepartIdAndNumeroSiege(d.id(), 5)).thenReturn(true);

        assertThat(adapter.sauvegarder(d).villeDepart()).isEqualTo("Yaoundé");
        assertThat(adapter.trouverParId(d.id())).isPresent();
        assertThat(adapter.rechercher("Yaoundé", "Douala")).hasSize(1);
        assertThat(adapter.estSiegeVendu(d.id(), 5)).isTrue();

        SiegeVenduJpaEntity sv = new SiegeVenduJpaEntity(UUID.randomUUID(), d.id(), 5);
        assertThat(sv.getDepartId()).isEqualTo(d.id());
        assertThat(sv.getNumeroSiege()).isEqualTo(5);

        adapter.marquerSiegeVendu(d.id(), 5);
        when(siegeRepo.save(any())).thenThrow(new DataIntegrityViolationException("dup"));
        assertThatThrownBy(() -> adapter.marquerSiegeVendu(d.id(), 5))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("SIEGE_DEJA_BLOQUE");

        TrajetApplicationService svc = new TrajetApplicationService(adapter, mock(SiegeLockPort.class), mock(TrajetEventPublisherPort.class));
        assertThat(svc.creerDepart(d.ligneId(), "Yaoundé", "Douala", d.dateDepart(), "VIP", 70, 8000)).isNotNull();
    }

    @Test
    void redis_et_messaging_adapters_fonctionnent() throws Exception {
        when(redis.opsForValue()).thenReturn(valueOps);
        UUID dId = UUID.randomUUID(), rId = UUID.randomUUID();
        when(valueOps.setIfAbsent(anyString(), eq(rId.toString()), eq(Duration.ofMinutes(10)))).thenReturn(true);

        RedisSiegeLockAdapter lock = new RedisSiegeLockAdapter(redis);
        assertThat(lock.tenterBlocage(dId, 1, rId, Duration.ofMinutes(10))).isTrue();
        lock.libererBlocage(dId, 1);
        verify(redis).delete("lock:depart:" + dId + ":siege:1");

        MessagingTrajetAdapter pub = new MessagingTrajetAdapter(kafka, rabbit, new ObjectMapper().findAndRegisterModules());
        pub.publierSiegeBloque(dId, 1, rId, Instant.now());
        pub.planifierExpirationSiege(dId, 1, rId);
        verify(kafka).send(eq("siege.bloque"), eq(dId.toString()), anyString());
        verify(rabbit).convertAndSend(eq("siege.expiration.delay"), anyString());

        SiegeExpirationListener listener = new SiegeExpirationListener(appService, new ObjectMapper().findAndRegisterModules());
        listener.onExpiration("{\"departId\":\"" + dId + "\",\"siegeNumero\":1}");
        verify(appService).libererSiegeSiNonVendu(dId, 1);
    }
}
