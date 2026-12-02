package cm.voyagecam.reservation.infrastructure;

import cm.voyagecam.reservation.application.ReservationApplicationService;
import cm.voyagecam.reservation.domain.model.*;
import cm.voyagecam.reservation.infrastructure.client.TrajetFeignAdapter;
import cm.voyagecam.reservation.infrastructure.client.TrajetFeignClient;
import cm.voyagecam.reservation.infrastructure.messaging.PaiementConfirmeListener;
import cm.voyagecam.reservation.infrastructure.messaging.ReservationKafkaAdapter;
import cm.voyagecam.reservation.infrastructure.persistence.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationAdaptersTest {

    @Mock private SpringDataReservationRepo resRepo;
    @Mock private SpringDataBilletRepo billetRepo;
    @Mock private TrajetFeignClient feignClient;
    @Mock private KafkaTemplate<String, String> kafka;
    @Mock private ReservationApplicationService appService;

    @Test
    void teste_jpa_feign_et_kafka_adapters() throws Exception {
        ReservationJpaAdapter jpa = new ReservationJpaAdapter(resRepo, billetRepo);
        UUID rId = UUID.randomUUID(), dId = UUID.randomUUID(), bId = UUID.randomUUID();
        Reservation r = new Reservation(rId, dId, 3, UUID.randomUUID(), "Paul", 5000, StatutReservation.EN_ATTENTE_PAIEMENT, Instant.now(), Instant.now());
        ReservationJpaEntity rEnt = ReservationJpaEntity.fromDomain(r);
        when(resRepo.save(any())).thenReturn(rEnt);
        when(resRepo.findById(rId)).thenReturn(Optional.of(rEnt));
        assertThat(jpa.sauvegarder(r).id()).isEqualTo(rId);
        assertThat(jpa.trouverReservation(rId)).isPresent();

        Billet b = new Billet(bId, rId, dId, 3, "Paul", Instant.now().plusSeconds(36000), StatutBillet.EMIS, "qr");
        BilletJpaEntity bEnt = BilletJpaEntity.fromDomain(b);
        when(billetRepo.save(any())).thenReturn(bEnt);
        when(billetRepo.findById(bId)).thenReturn(Optional.of(bEnt));
        assertThat(jpa.sauvegarderBillet(b).getId()).isEqualTo(bId);
        assertThat(jpa.trouverBillet(bId)).isPresent();

        TrajetFeignAdapter feign = new TrajetFeignAdapter(feignClient);
        when(feignClient.bloquerSiege(eq(dId), eq(3), any())).thenReturn(new TrajetFeignClient.BlocageRes(dId, 3, rId, Instant.now()));
        assertThat(feign.bloquerSiege(dId, 3, rId)).isNotNull();
        feign.confirmerSiege(dId, 3);
        verify(feignClient).confirmerSiege(dId, 3);

        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
        ReservationKafkaAdapter pub = new ReservationKafkaAdapter(kafka, mapper);
        pub.publierBilletEmis(b);
        pub.publierBilletAnnule(b);
        verify(kafka).send(eq("billet.emis"), eq(bId.toString()), anyString());
        verify(kafka).send(eq("billet.annule"), eq(bId.toString()), anyString());

        PaiementConfirmeListener listener = new PaiementConfirmeListener(appService, mapper);
        listener.onPaiementConfirme("{\"data\":{\"reservationId\":\"" + rId + "\"}}");
        verify(appService).confirmerApresPaiement(eq(rId), any());
    }
}
