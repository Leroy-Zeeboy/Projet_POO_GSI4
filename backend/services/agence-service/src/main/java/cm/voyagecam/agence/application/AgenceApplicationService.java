package cm.voyagecam.agence.application;

import cm.voyagecam.agence.domain.model.*;
import cm.voyagecam.agence.domain.port.AgenceRepositoryPort;
import cm.voyagecam.agence.domain.port.LigneRepositoryPort;
import cm.voyagecam.agence.domain.service.CalculateurTarif;
import cm.voyagecam.common.BusinessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AgenceApplicationService {

    private final AgenceRepositoryPort agenceRepo;
    private final LigneRepositoryPort ligneRepo;
    private final CalculateurTarif calculateurTarif = CalculateurTarif.parDefaut();

    public AgenceApplicationService(AgenceRepositoryPort agenceRepo, LigneRepositoryPort ligneRepo) {
        this.agenceRepo = agenceRepo;
        this.ligneRepo = ligneRepo;
    }

    public Agence creerAgence(String nom, String ville, String telephone) {
        Agence agence = new Agence(UUID.randomUUID(), nom, ville, telephone);
        return agenceRepo.sauvegarder(agence);
    }

    public List<Agence> listerAgences() {
        return agenceRepo.listerTout();
    }

    public Ligne creerLigne(UUID agenceId, String depart, String arrivee, int prixClassique, int prixVip, int reductionEnfant) {
        agenceRepo.trouverParId(agenceId)
                .orElseThrow(() -> new BusinessException(404, "AGENCE_INTROUVABLE", "Agence introuvable"));
        TarifLigne tarif = new TarifLigne(MontantFCFA.de(prixClassique), MontantFCFA.de(prixVip), reductionEnfant);
        Ligne ligne = new Ligne(UUID.randomUUID(), agenceId, depart, arrivee, tarif);
        return ligneRepo.sauvegarder(ligne);
    }

    public MontantFCFA calculerTarif(UUID ligneId, ClasseBus classe, CategoriePassager categorie) {
        Ligne ligne = ligneRepo.trouverParId(ligneId)
                .orElseThrow(() -> new BusinessException(404, "LIGNE_INTROUVABLE", "Ligne introuvable"));
        return calculateurTarif.calculer(ligne.tarif(), classe, categorie);
    }
}
