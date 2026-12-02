package cm.voyagecam.trajet.application;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.trajet.domain.model.Depart;
import cm.voyagecam.trajet.domain.port.DepartRepositoryPort;
import cm.voyagecam.trajet.domain.port.SiegeLockPort;
import cm.voyagecam.trajet.domain.port.TrajetEventPublisherPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrajetBlocageSiegeTest {

    @Mock private DepartRepositoryPort departRepo;
    @Mock private SiegeLockPort lockPort;
    @Mock private TrajetEventPublisherPort eventPublisher;
    @InjectMocks private TrajetApplicationService service;

    private Depart departDans(long minutes) {
        return new Depart(UUID.randomUUID(), UUID.randomUUID(), "Yaoundé", "Douala",
                Instant.now().plus(minutes, ChronoUnit.MINUTES), "VIP", 70, 70, 8000, 0L);
    }

    @Test
    void bloque_un_siege_disponible_pour_10_minutes_et_emet_les_evenements() {
        Depart d = departDans(120);
        UUID resId = UUID.randomUUID();
        when(departRepo.trouverParId(d.id())).thenReturn(Optional.of(d));
        when(departRepo.estSiegeVendu(d.id(), 12)).thenReturn(false);
        when(lockPort.tenterBlocage(d.id(), 12, resId, Duration.ofMinutes(10))).thenReturn(true);

        Instant expireAt = service.bloquerSiege(d.id(), 12, resId, Instant.now());

        assertThat(expireAt).isAfter(Instant.now().plus(9, ChronoUnit.MINUTES));
        verify(eventPublisher).publierSiegeBloque(eq(d.id()), eq(12), eq(resId), any());
        verify(eventPublisher).planifierExpirationSiege(d.id(), 12, resId);
    }

    @Test
    void refuse_si_vente_fermee_moins_de_30_minutes_avant_depart() {
        Depart d = departDans(20);
        when(departRepo.trouverParId(d.id())).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.bloquerSiege(d.id(), 5, UUID.randomUUID(), Instant.now()))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("DEPART_FERME");

        verifyNoInteractions(lockPort, eventPublisher);
    }

    @Test
    void refuse_si_siege_deja_bloque_dans_redis_ou_deja_vendu() {
        Depart d = departDans(90);
        UUID resId = UUID.randomUUID();
        when(departRepo.trouverParId(d.id())).thenReturn(Optional.of(d));
        when(departRepo.estSiegeVendu(d.id(), 12)).thenReturn(false);
        when(lockPort.tenterBlocage(d.id(), 12, resId, Duration.ofMinutes(10))).thenReturn(false);

        assertThatThrownBy(() -> service.bloquerSiege(d.id(), 12, resId, Instant.now()))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("SIEGE_DEJA_BLOQUE");

        when(departRepo.estSiegeVendu(d.id(), 13)).thenReturn(true);
        assertThatThrownBy(() -> service.bloquerSiege(d.id(), 13, resId, Instant.now()))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("SIEGE_DEJA_BLOQUE");
    }

    @Test
    void refuse_numero_siege_invalide_et_confirme_ou_libere_correctement() {
        Depart d = departDans(90);
        UUID resId = UUID.randomUUID();
        when(departRepo.trouverParId(d.id())).thenReturn(Optional.of(d));
        when(departRepo.sauvegarder(any())).thenAnswer(inv -> inv.getArgument(0));
        when(departRepo.rechercher("Yaoundé", "Douala")).thenReturn(List.of(d));

        assertThatThrownBy(() -> service.bloquerSiege(d.id(), 99, resId, Instant.now()))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("SIEGE_INVALIDE");

        service.confirmerSiege(d.id(), 12);
        verify(departRepo).marquerSiegeVendu(d.id(), 12);
        verify(lockPort).libererBlocage(d.id(), 12);

        service.libererSiegeSiNonVendu(d.id(), 14);
        verify(lockPort).libererBlocage(d.id(), 14);

        assertThat(service.rechercherDeparts("Yaoundé", "Douala")).hasSize(1);
    }

    @Test
    void valide_invariants_domaine_depart() {
        Depart d = departDans(60);
        assertThat(d.decrementerPlaces().placesDisponibles()).isEqualTo(69);
        assertThatThrownBy(() -> new Depart(UUID.randomUUID(), UUID.randomUUID(), "A", "B",
                Instant.now(), "VIP", 0, 0, 5000, 0L)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> new Depart(UUID.randomUUID(), UUID.randomUUID(), "A", "B",
                Instant.now(), "VIP", 10, 0, 5000, 0L).decrementerPlaces()).isInstanceOf(BusinessException.class);
    }
}
