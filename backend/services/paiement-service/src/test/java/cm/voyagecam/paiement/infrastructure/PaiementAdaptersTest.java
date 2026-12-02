package cm.voyagecam.paiement.infrastructure;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.paiement.domain.model.*;
import cm.voyagecam.paiement.infrastructure.messaging.PaiementKafkaAdapter;
import cm.voyagecam.paiement.infrastructure.persistence.*;
import cm.voyagecam.paiement.infrastructure.provider.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaiementAdaptersTest {

    @Mock private SpringDataPaiementRepo jpaRepo;
    @Mock private KafkaTemplate<String, String> kafka;
    @Mock private CircuitBreakerFactory<?, ?> cbFactory;
    @Mock private CircuitBreaker cb;

    @Test
    @SuppressWarnings("unchecked")
    void teste_providers_circuit_breaker_jpa_et_kafka() {
        when(cbFactory.create(anyString())).thenReturn(cb);
        when(cb.run(any(Supplier.class), any(Function.class)))
                .thenAnswer(inv -> ((Supplier<String>) inv.getArgument(0)).get());

        UUID pId = UUID.randomUUID(), rId = UUID.randomUUID();
        assertThat(new MtnMomoProvider(cbFactory).debiter(pId, 5000, "677")).startsWith("MOMO-");
        assertThat(new OrangeMoneyProvider(cbFactory).debiter(pId, 5000, "699")).startsWith("OM-");
        assertThat(new EspecesProvider().debiter(pId, 5000, null)).startsWith("ESP-");

        when(cb.run(any(Supplier.class), any(Function.class)))
                .thenAnswer(inv -> ((Function<Throwable, String>) inv.getArgument(1)).apply(new RuntimeException("timeout")));
        assertThatThrownBy(() -> new MtnMomoProvider(cbFactory).debiter(pId, 5000, "677"))
                .isInstanceOf(BusinessException.class).extracting("code").isEqualTo("PAIEMENT_INDISPONIBLE");

        Paiement p = new Paiement(pId, rId, 5000, ModePaiement.MTN_MOMO, StatutPaiement.REUSSI, "k1", "MOMO-1", Instant.now());
        PaiementJpaEntity entity = PaiementJpaEntity.fromDomain(p);
        when(jpaRepo.save(any())).thenReturn(entity);
        when(jpaRepo.findById(pId)).thenReturn(Optional.of(entity));
        when(jpaRepo.findByIdempotencyKey("k1")).thenReturn(Optional.of(entity));

        PaiementJpaAdapter adapter = new PaiementJpaAdapter(jpaRepo);
        assertThat(adapter.sauvegarder(p).id()).isEqualTo(pId);
        assertThat(adapter.trouverParId(pId)).isPresent();
        assertThat(adapter.trouverParIdempotencyKey("k1")).isPresent();

        PaiementKafkaAdapter pub = new PaiementKafkaAdapter(kafka, new ObjectMapper().findAndRegisterModules());
        pub.publierPaiementConfirme(p, Instant.now());
        verify(kafka).send(eq("paiement.confirme"), eq(rId.toString()), anyString());
    }
}
