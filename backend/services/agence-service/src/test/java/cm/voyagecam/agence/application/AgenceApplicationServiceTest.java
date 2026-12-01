package cm.voyagecam.agence.application;

import cm.voyagecam.agence.domain.model.*;
import cm.voyagecam.agence.domain.port.AgenceRepositoryPort;
import cm.voyagecam.agence.domain.port.LigneRepositoryPort;
import cm.voyagecam.common.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgenceApplicationServiceTest {

    @Mock private AgenceRepositoryPort agenceRepo;
    @Mock private LigneRepositoryPort ligneRepo;
    @InjectMocks private AgenceApplicationService service;

    @Test
    void cree_et_liste_agences_et_lignes_et_calcule_tarif() {
        UUID agenceId = UUID.randomUUID();
        Agence agence = new Agence(agenceId, "Touristique Express", "Yaoundé", "+237699000000");
        when(agenceRepo.sauvegarder(any())).thenAnswer(inv -> inv.getArgument(0));
        when(agenceRepo.listerTout()).thenReturn(List.of(agence));
        when(agenceRepo.trouverParId(agenceId)).thenReturn(Optional.of(agence));
        when(ligneRepo.sauvegarder(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.creerAgence("Touristique", "Yaoundé", "699").nom()).isEqualTo("Touristique");
        assertThat(service.listerAgences()).hasSize(1);

        Ligne ligne = service.creerLigne(agenceId, "Yaoundé", "Douala", 5000, 8000, 50);
        when(ligneRepo.trouverParId(ligne.id())).thenReturn(Optional.of(ligne));
        assertThat(service.calculerTarif(ligne.id(), ClasseBus.VIP, CategoriePassager.ENFANT).valeur()).isEqualTo(4000);
    }

    @Test
    void refuse_agence_ou_ligne_inconnue_et_villes_identiques() {
        UUID inconnu = UUID.randomUUID();
        when(agenceRepo.trouverParId(inconnu)).thenReturn(Optional.empty());
        when(ligneRepo.trouverParId(inconnu)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.creerLigne(inconnu, "Yaoundé", "Douala", 5000, 8000, 50))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> service.calculerTarif(inconnu, ClasseBus.CLASSIQUE, CategoriePassager.ADULTE))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> new Ligne(UUID.randomUUID(), inconnu, "Douala", "Douala",
                new TarifLigne(MontantFCFA.de(5000), MontantFCFA.de(8000), 50)))
                .isInstanceOf(BusinessException.class);
    }
}
