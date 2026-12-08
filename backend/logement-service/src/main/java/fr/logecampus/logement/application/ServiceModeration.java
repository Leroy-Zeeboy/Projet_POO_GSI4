package fr.logecampus.logement.application;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.logement.domaine.annonce.Annonce;
import fr.logecampus.logement.domaine.annonce.EtatAnnonce;
import fr.logecampus.logement.domaine.commun.AccesRefuseException;
import fr.logecampus.logement.domaine.commun.RessourceIntrouvableException;
import fr.logecampus.logement.domaine.moderation.ActionAuditee;
import fr.logecampus.logement.domaine.moderation.EntreeAudit;
import fr.logecampus.logement.domaine.moderation.Signalement;
import fr.logecampus.logement.domaine.moderation.StatutSignalement;
import fr.logecampus.logement.domaine.port.DepotAnnonces;
import fr.logecampus.logement.domaine.port.DepotModeration;
import fr.logecampus.logement.domaine.port.VerificationVisites;

/** Signalements et modération des annonces (EF-32, EF-58, EF-60 ; RG-16). */
@Service
public class ServiceModeration {

    private final DepotAnnonces annonces;
    private final DepotModeration moderation;
    private final VerificationVisites visites;
    private final ServiceAnnonces serviceAnnonces;
    private final Clock horloge;

    public ServiceModeration(DepotAnnonces annonces, DepotModeration moderation, VerificationVisites visites,
            ServiceAnnonces serviceAnnonces, Clock horloge) {
        this.annonces = annonces;
        this.moderation = moderation;
        this.visites = visites;
        this.serviceAnnonces = serviceAnnonces;
        this.horloge = horloge;
    }

    /** EF-32 : un étudiant signale une annonce non conforme après l'avoir visitée. */
    @Transactional
    public Signalement signaler(UUID etudiantId, UUID logementId, String motif) {
        serviceAnnonces.trouver(logementId);
        if (!visites.aVisite(etudiantId, logementId)) {
            throw new AccesRefuseException("Le signalement n'est possible qu'après une visite confirmée (EF-32).");
        }
        Signalement signalement = new Signalement(UUID.randomUUID(), logementId, etudiantId, motif,
                StatutSignalement.OUVERT, horloge.instant(), null);
        moderation.signaler(signalement);
        return signalement;
    }

    @Transactional(readOnly = true)
    public List<Signalement> signalements(StatutSignalement statut) {
        return moderation.signalements(statut);
    }

    /** A03 : annonces ayant au moins un signalement ouvert, la plus récemment signalée d'abord. */
    @Transactional(readOnly = true)
    public List<AnnonceSignalee> annoncesSignalees() {
        Map<UUID, List<Signalement>> parAnnonce = moderation.signalements(StatutSignalement.OUVERT).stream()
                .collect(Collectors.groupingBy(Signalement::logementId));
        return parAnnonce.entrySet().stream().map(e -> {
            Signalement dernier = e.getValue().stream().max(Comparator.comparing(Signalement::creeLe)).orElseThrow();
            Annonce annonce = serviceAnnonces.trouver(e.getKey());
            return new AnnonceSignalee(annonce.id(), annonce.caracteristiques().titre(), annonce.bailleurId(),
                    dernier.motif(), e.getValue().size(), dernier.creeLe());
        }).sorted(Comparator.comparing(AnnonceSignalee::signaleeLe).reversed()).toList();
    }

    public record AnnonceSignalee(UUID logementId, String titre, UUID bailleurId, String motif,
            int nombreSignalements, Instant signaleeLe) {
    }

    /** EF-58 : l'annonce sort du catalogue ; ses signalements ouverts sont traités. */
    @Transactional
    public Annonce suspendre(UUID logementId, String motif, UUID administrateur) {
        Annonce annonce = serviceAnnonces.trouver(logementId);
        Instant maintenant = horloge.instant();
        annonce.suspendre();
        annonces.mettreAJour(annonce);
        moderation.traiterSignalements(logementId, StatutSignalement.ANNONCE_SUSPENDUE, maintenant);
        moderation.auditer(new EntreeAudit(UUID.randomUUID(), ActionAuditee.ANNONCE_SUSPENDUE, administrateur,
                logementId, motif, maintenant));
        serviceAnnonces.publierStatut(annonce);
        return annonce;
    }

    @Transactional
    public Annonce retablir(UUID logementId, String motif, UUID administrateur) {
        Annonce annonce = serviceAnnonces.trouver(logementId);
        annonce.retablir();
        annonces.mettreAJour(annonce);
        moderation.auditer(new EntreeAudit(UUID.randomUUID(), ActionAuditee.ANNONCE_RETABLIE, administrateur,
                logementId, motif, horloge.instant()));
        serviceAnnonces.publierStatut(annonce);
        return annonce;
    }

    @Transactional
    public void classer(UUID signalementId, String motif, UUID administrateur) {
        Signalement signalement = moderation.signalement(signalementId)
                .orElseThrow(() -> new RessourceIntrouvableException("Signalement introuvable."));
        Instant maintenant = horloge.instant();
        moderation.traiterSignalement(signalementId, StatutSignalement.CLASSE, maintenant);
        moderation.auditer(new EntreeAudit(UUID.randomUUID(), ActionAuditee.SIGNALEMENT_CLASSE, administrateur,
                signalement.logementId(), motif, maintenant));
    }

    /** RG-16 : bailleur suspendu, ses annonces publiées sortent du catalogue ; les baux en cours restent honorés. */
    @Transactional
    public void suspendreAnnoncesDuBailleur(UUID bailleurId) {
        for (Annonce annonce : annonces.duBailleur(bailleurId, EtatAnnonce.PUBLIEE)) {
            annonce.suspendre();
            annonces.mettreAJour(annonce);
            serviceAnnonces.publierStatut(annonce);
        }
    }

    @Transactional(readOnly = true)
    public List<EntreeAudit> journal(int page, int taille) {
        return moderation.journal(page, taille);
    }
}
