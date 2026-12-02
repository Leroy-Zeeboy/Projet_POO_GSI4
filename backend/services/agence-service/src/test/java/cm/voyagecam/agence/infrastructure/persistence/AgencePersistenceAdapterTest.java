package cm.voyagecam.agence.infrastructure.persistence;

import cm.voyagecam.agence.domain.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgencePersistenceAdapterTest {

    @Mock private SpringDataAgenceRepo agenceRepo;
    @Mock private SpringDataLigneRepo ligneRepo;

    @Test
    void mappe_agences_et_lignes_entre_domaine_et_jpa() {
        AgenceJpaAdapter agenceAdapter = new AgenceJpaAdapter(agenceRepo);
        LigneJpaAdapter ligneAdapter = new LigneJpaAdapter(ligneRepo);

        UUID aId = UUID.randomUUID();
        Agence agence = new Agence(aId, "Finexs", "Douala", "677000000");
        AgenceJpaEntity aEntity = AgenceJpaEntity.fromDomain(agence);
        when(agenceRepo.save(any())).thenReturn(aEntity);
        when(agenceRepo.findById(aId)).thenReturn(Optional.of(aEntity));
        when(agenceRepo.findAll()).thenReturn(List.of(aEntity));

        assertThat(agenceAdapter.sauvegarder(agence).nom()).isEqualTo("Finexs");
        assertThat(agenceAdapter.trouverParId(aId)).isPresent();
        assertThat(agenceAdapter.listerTout()).hasSize(1);

        UUID lId = UUID.randomUUID();
        Ligne ligne = new Ligne(lId, aId, "Yaoundé", "Ebolowa",
                new TarifLigne(MontantFCFA.de(3500), MontantFCFA.de(6000), 50));
        LigneJpaEntity lEntity = LigneJpaEntity.fromDomain(ligne);
        when(ligneRepo.save(any())).thenReturn(lEntity);
        when(ligneRepo.findById(lId)).thenReturn(Optional.of(lEntity));

        assertThat(ligneAdapter.sauvegarder(ligne).villeArrivee()).isEqualTo("Ebolowa");
        assertThat(ligneAdapter.trouverParId(lId)).isPresent();
    }
}
