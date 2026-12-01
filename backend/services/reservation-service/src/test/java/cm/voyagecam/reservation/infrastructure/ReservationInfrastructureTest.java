package cm.voyagecam.reservation.infrastructure;

import cm.voyagecam.reservation.application.ReservationApplicationService;
import cm.voyagecam.reservation.domain.model.*;
import cm.voyagecam.reservation.infrastructure.client.TrajetFeignAdapter;
import cm.voyagecam.reservation.infrastructure.client.TrajetFeignClient;
import cm.voyagecam.reservation.infrastructure.messaging.MessagingReservationAdapter;
import cm.voyagecam.reservation.infrastructure.messaging.PaiementConfirmeListener;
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
class ReservationInfrastructureTest {

    @Mock private SpringDataReservationRepo resRepo;
    @Mock private SpringDataBilletRepo billetRepo;
    @Mock private TrajetFeignClient feignClient;
    @Mock private KafkaTemplate<String, String> kafka;
    @Mock private ReservationApplicationService appService;

    @Test
    void adapters_jpa_feign_et_kafka_fonctionnent() throws Exception {
        UUID dId = UUID.randomUUID(), rId = UUID.randomUUID(), bId = UUID.randomUUID();
        Reservation r = new Reservation(rId, dId, 3, "Bob", "677", 5000, Instant.now(), StatutReservation.EN_ATTENTE_PAIEMENT);
        ReservationJpaEntity rEnt = ReservationJpaEntity.fromDomain(r);
        when(resRepo.save(any())).thenReturn(rEnt);
        when(resRepo.findById(rId)).thenReturn(Optional.of(rEnt));

        ReservationJpaAdapter resAdapter = new ReservationJpaAdapter(resRepo);
        assertThat(resAdapter.sauvegarder(r).passagerNom()).isEqualTo("Bob");
        assertThat(resAdapter.trouverParId(rId)).isPresent();

        Billet b = new Billet(bId, rId, dId, 3, "Bob", "677", 5000, Instant.now(), StatutBillet.EMIS, "qr");
        BilletJpaEntity bEnt = BilletJpaEntity.fromDomain(b);
        when(billetRepo.save(any())).thenReturn(bEnt);
        when(billetRepo.findById(bId)).thenReturn(Optional.of(bEnt));

        BilletJpaAdapter billetAdapter = new BilletJpaAdapter(billetRepo);
        assertThat(billetAdapter.sauvegarder(b).siegeNumero()).isEqualTo(3);
        assertThat(billetAdapter.trouverParId(bId)).isPresent();

        TrajetFeignAdapter feign = new TrajetFeignAdapter(feignClient);
        feign.bloquerSiege(dId, 3, rId);
        feign.confirmerSiege(dId, 3);
        verify(feignClient).bloquerSiege(eq(dId), eq(3), any());
        verify(feignClient).confirmerSiege(dId, 3);

        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
        MessagingReservationAdapter pub = new MessagingReservationAdapter(kafka, mapper);
        pub.publierBilletEmis(b);
        verify(kafka).send(eq("billet.emis"), eq(bId.toString()), anyString());

        PaiementConfirmeListener listener = new PaiementConfirmeListener(appService, mapper);
        listener.onPaiementConfirme("{\"data\":{\"reservationId\":\"" + rId + "\"}}");
        verify(appService).confirmerApresPaiement(rId);
    }
}
