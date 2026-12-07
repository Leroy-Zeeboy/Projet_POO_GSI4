package fr.logecampus.logement.application;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.logement.domaine.annonce.Annonce;
import fr.logecampus.logement.domaine.avis.Avis;
import fr.logecampus.logement.domaine.commun.AccesRefuseException;
import fr.logecampus.logement.domaine.commun.ConflitException;
import fr.logecampus.logement.domaine.commun.RessourceIntrouvableException;
import fr.logecampus.logement.domaine.moderation.ActionAuditee;
import fr.logecampus.logement.domaine.moderation.EntreeAudit;
import fr.logecampus.logement.domaine.port.DepotAvis;
import fr.logecampus.logement.domaine.port.DepotModeration;

/** Avis sur un logement et son bailleur (EF-08, RG-17) ; modération des avis signalés (EF-58, EF-60). */
@Service
public class ServiceAvis {

    public enum Decision { MASQUER, CONSERVER }

    /** Avis affichés d'un logement, avec les moyennes du logement et du bailleur (sur tous ses logements). */
    public record Synthese(List<Avis> avis, Double noteMoyenneLogement, int nombreAvisLogement,
            Double noteMoyenneBailleur, int nombreAvisBailleur) {
    }

    public record AvisSignale(Avis avis, String titreLogement) {
    }

    private final DepotAvis depot;
    private final DepotModeration moderation;
    private final ServiceAnnonces annonces;
    private final Clock horloge;

    public ServiceAvis(DepotAvis depot, DepotModeration moderation, ServiceAnnonces annonces, Clock horloge) {
        this.depot = depot;
        this.moderation = moderation;
        this.annonces = annonces;
        this.horloge = horloge;
    }

    @Transactional
    public Avis deposer(UUID etudiantId, UUID logementId, int note, String commentaire) {
        Annonce annonce = annonces.trouver(logementId);
        if (!depot.aEuUnBail(etudiantId, annonce.bailleurId())) {
            throw new AccesRefuseException("Seul un locataire ayant un bail avec ce bailleur peut donner son avis (RG-17).");
        }
        if (depot.existe(logementId, etudiantId)) {
            throw new ConflitException("Vous avez déjà donné votre avis sur ce logement.");
        }
        Avis avis = Avis.deposer(UUID.randomUUID(), logementId, annonce.bailleurId(), etudiantId, note, commentaire,
                horloge.instant());
        depot.creer(avis);
        return avis;
    }

    @Transactional(readOnly = true)
    public Synthese duLogement(UUID logementId) {
        Annonce annonce = annonces.trouver(logementId);
        List<Avis> duLogement = depot.affichesDuLogement(logementId);
        List<Avis> duBailleur = depot.affichesDuBailleur(annonce.bailleurId());
        return new Synthese(duLogement, moyenne(duLogement), duLogement.size(), moyenne(duBailleur), duBailleur.size());
    }

    /** EF-58 : un étudiant inscrit ou le bailleur concerné signale un avis ; il reste affiché jusqu'à la décision. */
    @Transactional
    public void signaler(UUID avisId, String motif) {
        Avis avis = trouver(avisId);
        avis.signaler(motif, horloge.instant());
        depot.mettreAJour(avis);
    }

    @Transactional(readOnly = true)
    public List<AvisSignale> signales() {
        return depot.signales().stream()
                .map(a -> new AvisSignale(a, annonces.trouver(a.logementId()).caracteristiques().titre())).toList();
    }

    @Transactional
    public Avis moderer(UUID avisId, Decision decision, String motif, UUID administrateur) {
        Avis avis = trouver(avisId);
        Instant maintenant = horloge.instant();
        if (decision == Decision.MASQUER) {
            avis.masquer();
        } else {
            avis.conserver();
        }
        depot.mettreAJour(avis);
        moderation.auditer(new EntreeAudit(UUID.randomUUID(),
                decision == Decision.MASQUER ? ActionAuditee.AVIS_MASQUE : ActionAuditee.AVIS_CONSERVE,
                administrateur, avisId, motif, maintenant));
        return avis;
    }

    private Avis trouver(UUID avisId) {
        return depot.trouver(avisId).orElseThrow(() -> new RessourceIntrouvableException("Avis introuvable."));
    }

    /** Moyenne arrondie au dixième ; absente sans avis. */
    private static Double moyenne(List<Avis> avis) {
        if (avis.isEmpty()) {
            return null;
        }
        double somme = avis.stream().mapToInt(Avis::note).sum();
        return Math.round(somme * 10 / avis.size()) / 10.0;
    }
}
