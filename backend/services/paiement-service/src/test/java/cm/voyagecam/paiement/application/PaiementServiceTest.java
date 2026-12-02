package cm.voyagecam.paiement.application;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.paiement.domain.model.*;
import cm.voyagecam.paiement.domain.port.*;
import cm.voyagecam.paiement.infrastructure.provider.EspecesProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaiementServiceTest {

    @Mock private PaiementRepositoryPort repo;
    @Mock private PaiementEventPublisherPort publisher;
    @Mock private PaiementProvider momoMock;
    private PaiementApplicationService service;

    @BeforeEach
    void setUp() {
        when(momoMock.mode()).thenReturn(ModePaiement.MTN_MOMO);
        service = new PaiementApplicationService(repo, publisher, List.of(momoMock, new EspecesProvider()));
    }

    @Test
    void paiement_reussi_et_idempotence_evite_double_debit() {
        UUID resId = UUID.randomUUID();
        when(repo.trouverParIdempotencyKey("key-1")).thenReturn(Optional.empty());
        when(repo.sauvegarder(any())).thenAnswer(inv -> inv.getArgument(0));
        when(momoMock.debiter(any(), eq(5000), eq("677000000"))).thenReturn("MOMO-123");

        Paiement p = service.effectuerPaiement(resId, 5000, ModePaiement.MTN_MOMO, "677000000", "key-1", Instant.now());
        assertThat(p.statut()).isEqualTo(StatutPaiement.REUSSI);
        assertThat(p.referenceExterne()).isEqualTo("MOMO-123");
        verify(publisher).publierPaiementConfirme(eq(p), any());

        when(repo.trouverParIdempotencyKey("key-1")).thenReturn(Optional.of(p));
        Paiement doublon = service.effectuerPaiement(resId, 5000, ModePaiement.MTN_MOMO, "677000000", "key-1", Instant.now());
        assertThat(doublon.id()).isEqualTo(p.id());
        verify(momoMock, times(1)).debiter(any(), anyInt(), any());

        when(repo.trouverParId(p.id())).thenReturn(Optional.of(p));
        assertThat(service.rembourser(p.id()).statut()).isEqualTo(StatutPaiement.REMBOURSE);
    }

    @Test
    void gere_echec_fournisseur_et_validation() {
        UUID resId = UUID.randomUUID();
        when(repo.trouverParIdempotencyKey("key-err")).thenReturn(Optional.empty());
        when(repo.sauvegarder(any())).thenAnswer(inv -> inv.getArgument(0));
        when(momoMock.debiter(any(), anyInt(), any())).thenThrow(new BusinessException(503, "PAIEMENT_INDISPONIBLE", "HS"));

        assertThatThrownBy(() -> service.effectuerPaiement(resId, 5000, ModePaiement.MTN_MOMO, "677", "key-err", Instant.now()))
                .extracting("code").isEqualTo("PAIEMENT_INDISPONIBLE");
        verify(repo, times(2)).sauvegarder(any());

        assertThatThrownBy(() -> service.effectuerPaiement(resId, 5000, ModePaiement.MTN_MOMO, "677", " ", Instant.now()))
                .extracting("code").isEqualTo("IDEMPOTENCY_KEY_MANQUANTE");
        assertThatThrownBy(() -> service.effectuerPaiement(resId, 5000, ModePaiement.ORANGE_MONEY, "699", "k2", Instant.now()))
                .extracting("code").isEqualTo("MODE_PAIEMENT_INCONNU");

        Paiement echoue = new Paiement(UUID.randomUUID(), resId, 5000, ModePaiement.ESPECES, StatutPaiement.ECHOUE, "k3", null, Instant.now());
        when(repo.trouverParId(echoue.id())).thenReturn(Optional.of(echoue));
        assertThatThrownBy(() -> service.rembourser(echoue.id())).extracting("code").isEqualTo("REMBOURSEMENT_IMPOSSIBLE");
        assertThatThrownBy(() -> new Paiement(UUID.randomUUID(), resId, 0, ModePaiement.ESPECES, StatutPaiement.INITIE, "k", null, Instant.now()))
                .isInstanceOf(BusinessException.class);
    }
}
