package cm.voyagecam.embarquement.application;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.embarquement.domain.model.*;
import cm.voyagecam.embarquement.domain.port.*;
import cm.voyagecam.embarquement.domain.service.VerificateurQrHmac;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmbarquementServiceTest {

    @Mock private EmbarquementRepositoryPort repo;
    @Mock private EmbarquementEventPublisherPort publisher;
    private EmbarquementApplicationService service;
    private final VerificateurQrHmac qrTool = new VerificateurQrHmac();
    private final String secret = "secret-test";

    @BeforeEach
    void setUp() {
        service = new EmbarquementApplicationService(repo, publisher, secret);
    }

    @Test
    void accepte_scan_valide_une_seule_fois_et_refuse_doublon_ou_annule() {
        UUID dId = UUID.randomUUID(), bId = UUID.randomUUID();
        String qr = qrTool.signerPourTest(bId, dId, secret);
        BilletAutorise billet = new BilletAutorise(bId, dId, 7, "Paul", qr, false);

        service.enregistrerBilletEmis(bId, dId, 7, "Paul", qr);
        verify(repo).sauvegarderBilletAutorise(billet);

        when(repo.trouverBilletAutorise(bId)).thenReturn(Optional.of(billet));
        when(repo.estDejaEmbarque(bId)).thenReturn(false);
        when(repo.sauvegarderEmbarquement(any())).thenAnswer(inv -> inv.getArgument(0));

        EmbarquementPassager emb = service.embarquerParQr(dId, qr, "CNI12345", "699112233", Instant.now());
        assertThat(emb.nomPassager()).isEqualTo("Paul");
        verify(publisher).publierPassagerEmbarque(emb);

        when(repo.estDejaEmbarque(bId)).thenReturn(true);
        assertThatThrownBy(() -> service.embarquerParQr(dId, qr, "CNI12345", "699112233", Instant.now()))
                .extracting("code").isEqualTo("BILLET_DEJA_EMBARQUE");

        when(repo.trouverBilletAutorise(bId)).thenReturn(Optional.of(billet.marquerAnnule()));
        assertThatThrownBy(() -> service.embarquerParQr(dId, qr, "CNI12345", "699112233", Instant.now()))
                .extracting("code").isEqualTo("BILLET_ANNULE");
    }

    @Test
    void cloture_manifeste_echoue_sans_noms_cni_urgence_et_reussit_si_complet() {
        UUID dId = UUID.randomUUID(), bId = UUID.randomUUID();
        EmbarquementPassager incomplet = new EmbarquementPassager(UUID.randomUUID(), dId, bId, 1, "Paul", "", "699", Instant.now());
        EmbarquementPassager complet = new EmbarquementPassager(UUID.randomUUID(), dId, bId, 1, "Paul", "CNI-99", "699", Instant.now());

        when(repo.chargerManifeste(dId)).thenReturn(new Manifeste(dId, false, null, List.of()));
        assertThatThrownBy(() -> service.cloturerManifeste(dId)).extracting("code").isEqualTo("MANIFESTE_INCOMPLET");

        when(repo.chargerManifeste(dId)).thenReturn(new Manifeste(dId, false, null, List.of(incomplet)));
        assertThatThrownBy(() -> service.cloturerManifeste(dId)).extracting("code").isEqualTo("MANIFESTE_INCOMPLET");

        when(repo.chargerManifeste(dId)).thenReturn(new Manifeste(dId, false, null, List.of(complet)));
        when(repo.sauvegarderManifeste(any())).thenAnswer(inv -> inv.getArgument(0));
        Manifeste cloture = service.cloturerManifeste(dId);
        assertThat(cloture.cloture()).isTrue();
        assertThatThrownBy(() -> cloture.cloturer(Instant.now())).extracting("code").isEqualTo("MANIFESTE_DEJA_CLOTURE");

        assertThatThrownBy(() -> service.embarquerParQr(dId, "mauvais-qr", "CNI", "699", null))
                .extracting("code").isEqualTo("QR_INVALIDE");
        assertThatThrownBy(() -> service.embarquerParQr(UUID.randomUUID(), qrTool.signerPourTest(bId, dId, secret), "CNI", "699", null))
                .extracting("code").isEqualTo("BILLET_MAUVAIS_DEPART");
    }
}
