package cm.voyagecam.reservation.application;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.reservation.domain.model.*;
import cm.voyagecam.reservation.domain.port.*;
import cm.voyagecam.reservation.domain.service.SigneurQrHmac;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationApplicationServiceTest {

    @Mock private ReservationRepositoryPort resRepo;
    @Mock private BilletRepositoryPort billetRepo;
    @Mock private TrajetClientPort trajetClient;
    @Mock private ReservationEventPublisherPort eventPub;

    @Test
    void cycle_complet_reservation_confirmation_annulation_et_report() {
        SigneurQrHmac signeur = new SigneurQrHmac("secret-test");
        ReservationApplicationService svc = new ReservationApplicationService(resRepo, billetRepo, trajetClient, eventPub, signeur);
        when(resRepo.sauvegarder(any())).thenAnswer(inv -> inv.getArgument(0));
        when(billetRepo.sauvegarder(any())).thenAnswer(inv -> inv.getArgument(0));

        UUID departId = UUID.randomUUID();
        Instant dateDep = Instant.now().plus(48, ChronoUnit.HOURS);
        Reservation res = svc.creerReservation(departId, 10, "Alice", "699", 8000, dateDep);
        verify(trajetClient).bloquerSiege(departId, 10, res.id());

        when(resRepo.trouverParId(res.id())).thenReturn(Optional.of(res));
        Billet billet = svc.confirmerApresPaiement(res.id());
        assertThat(billet.statut()).isEqualTo(StatutBillet.EMIS);
        assertThat(signeur.verifier(billet.qrContenu())).isTrue();
        verify(eventPub).publierBilletEmis(billet);

        when(billetRepo.trouverParId(billet.id())).thenReturn(Optional.of(billet));
        assertThat(svc.obtenirQrPng(billet.id()).length).isGreaterThan(100);
        assertThat(svc.annulerBillet(billet.id(), Instant.now()).montantRembourse()).isEqualTo(6400);

        UUID newDep = UUID.randomUUID();
        Billet nouveau = svc.reporterBillet(billet.id(), newDep, 14, dateDep.plus(24, ChronoUnit.HOURS), Instant.now());
        assertThat(nouveau.departId()).isEqualTo(newDep);
        assertThat(nouveau.statut()).isEqualTo(StatutBillet.EMIS);

        when(billetRepo.trouverParId(any())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> svc.obtenirBillet(UUID.randomUUID())).isInstanceOf(BusinessException.class);
    }
}
