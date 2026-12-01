package cm.voyagecam.reservation.application;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.reservation.domain.model.*;
import cm.voyagecam.reservation.domain.port.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationApplicationServiceTest {

    @Mock private ReservationRepositoryPort repo;
    @Mock private TrajetPort trajetPort;
    @Mock private ReservationEventPublisherPort eventPublisher;
    private ReservationApplicationService service;

    @BeforeEach
    void setUp() {
        service = new ReservationApplicationService(repo, trajetPort, eventPublisher, "secret-test");
    }

    @Test
    void cycle_complet_reservation_confirmation_annulation_et_report() {
        UUID dId = UUID.randomUUID(), pId = UUID.randomUUID();
        when(trajetPort.bloquerSiege(eq(dId), eq(10), any())).thenReturn(Instant.now().plusSeconds(600));
        when(repo.sauvegarder(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repo.sauvegarderBillet(any())).thenAnswer(inv -> inv.getArgument(0));

        Reservation r = service.creerReservation(dId, 10, pId, "Eric", 5000);
        assertThat(r.statut()).isEqualTo(StatutReservation.EN_ATTENTE_PAIEMENT);

        when(repo.trouverReservation(r.id())).thenReturn(Optional.of(r));
        Billet b = service.confirmerApresPaiement(r.id(), Instant.now().plus(6, ChronoUnit.HOURS));
        assertThat(b.getStatut()).isEqualTo(StatutBillet.EMIS);
        verify(trajetPort).confirmerSiege(dId, 10);
        verify(eventPublisher).publierBilletEmis(b);

        when(repo.trouverBillet(b.getId())).thenReturn(Optional.of(b));
        Billet annule = service.annulerBillet(b.getId(), Instant.now());
        assertThat(annule.getStatut()).isEqualTo(StatutBillet.ANNULE);
        verify(eventPublisher).publierBilletAnnule(annule);

        Billet b2 = new Billet(UUID.randomUUID(), r.id(), dId, 11, "Eric", Instant.now().plus(6, ChronoUnit.HOURS), StatutBillet.EMIS, "qr");
        when(repo.trouverBillet(b2.getId())).thenReturn(Optional.of(b2));
        assertThat(service.reporterBillet(b2.getId(), Instant.now()).getStatut()).isEqualTo(StatutBillet.REPORTE);

        service.expirerReservation(r.id());
        assertThat(service.trouverReservation(r.id())).isNotNull();
    }

    @Test
    void refuse_reservation_expiree_ou_introuvable() {
        UUID id = UUID.randomUUID();
        when(repo.trouverReservation(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.trouverReservation(id)).isInstanceOf(BusinessException.class);

        Reservation expiree = new Reservation(id, UUID.randomUUID(), 1, UUID.randomUUID(), "X", 5000,
                StatutReservation.EXPIREE, Instant.now(), Instant.now());
        assertThatThrownBy(expiree::confirmer).isInstanceOf(BusinessException.class);
        assertThat(expiree.expirerSiEnAttente().statut()).isEqualTo(StatutReservation.EXPIREE);
    }
}
