package fr.logecampus.paiement.application;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.paiement.domaine.Echeance;
import fr.logecampus.paiement.domaine.Echeancier;
import fr.logecampus.paiement.domaine.EtapeRelance;
import fr.logecampus.paiement.domaine.ReglesRetard;
import fr.logecampus.paiement.infrastructure.persistance.BailSuiviRepository;
import fr.logecampus.paiement.infrastructure.persistance.BailSuiviRepository.BailSuivi;

/** Échéancier des loyers (EF-36), relances et passage en retard (EF-39, RG-11). */
@Service
public class ServiceEcheancier {

    private static final Logger LOG = LoggerFactory.getLogger(ServiceEcheancier.class);

    /** Échéance avec son statut et sa pénalité calculés au jour de la lecture. */
    public record EcheanceVue(Echeance echeance, String statut, MontantFcfa penalite) {
    }

    public record EcheancierVue(BailSuivi bail, List<EcheanceVue> echeances) {
    }

    private final BailSuiviRepository baux;
    private final ProprietesPaiement proprietes;
    private final PublicateurEvenements publicateur;
    private final Clock horloge;

    public ServiceEcheancier(BailSuiviRepository baux, ProprietesPaiement proprietes,
            PublicateurEvenements publicateur, Clock horloge) {
        this.baux = baux;
        this.proprietes = proprietes;
        this.publicateur = publicateur;
        this.horloge = horloge;
    }

    /** Réception de bail.signe : crée l'échéancier une seule fois. */
    @Transactional
    public void surBailSigne(BailSuivi bail) {
        List<Echeance> echeances = Echeancier.generer(bail.dateDebut(), bail.dureeMois(), bail.loyerMensuel());
        if (!baux.creer(bail, echeances)) {
            LOG.info("Échéancier du bail {} déjà créé", bail.bailId());
        }
    }

    @Transactional(readOnly = true)
    public EcheancierVue lire(UUID bailId, UUID utilisateurId) {
        BailSuivi bail = baux.trouver(bailId).orElseThrow(() -> new IntrouvableException("Bail introuvable."));
        if (!bail.etudiantId().equals(utilisateurId) && !bail.bailleurId().equals(utilisateurId)) {
            throw new AccesInterditException("Ce bail n'est pas le vôtre.");
        }
        ReglesRetard regles = regles();
        LocalDate jour = aujourdhui();
        List<EcheanceVue> vues = baux.echeances(bailId).stream()
                .map(e -> new EcheanceVue(e, regles.statut(e, jour).name(), regles.penalite(e, jour, bail.penaliteRetard())))
                .toList();
        return new EcheancierVue(bail, vues);
    }

    /** Relances J-3, J+1, J+7 ; chaque relance n'est envoyée qu'une fois, même après un redémarrage. */
    @Scheduled(cron = "${logecampus.paiement.relances-cron:0 0 8 * * *}", zone = "${logecampus.paiement.fuseau:Africa/Douala}")
    @Transactional
    public void relancer() {
        LocalDate jour = aujourdhui();
        ReglesRetard regles = regles();
        for (BailSuivi bail : baux.bauxAvecImpayes(jour.plusDays(-EtapeRelance.J_MOINS_3.decalageJours()))) {
            for (Echeance e : baux.echeances(bail.bailId())) {
                for (EtapeRelance etape : regles.relancesDues(e, jour)) {
                    if (baux.marquerRelance(bail.bailId(), e.mois(), etape.name())) {
                        publier(bail, e, etape);
                    }
                }
            }
        }
    }

    private void publier(BailSuivi bail, Echeance e, EtapeRelance etape) {
        String cle = bail.bailId().toString();
        publicateur.publier(Topics.LOYER_RELANCE, cle, Map.of(
                "bailId", cle,
                "etudiantId", bail.etudiantId().toString(),
                "mois", e.mois().toString(),
                "dateEcheance", e.dateEcheance().toString(),
                "montantFcfa", e.montant().valeur(),
                "etape", etape.name()));
        if (etape == EtapeRelance.J_PLUS_1) {
            publicateur.publier(Topics.LOYER_EN_RETARD, cle, Map.of(
                    "bailId", cle,
                    "etudiantId", bail.etudiantId().toString(),
                    "mois", e.mois().toString(),
                    "dateEcheance", e.dateEcheance().toString()));
        }
    }

    private ReglesRetard regles() {
        return new ReglesRetard(proprietes.delaiGraceJours());
    }

    private LocalDate aujourdhui() {
        return LocalDate.now(horloge.withZone(proprietes.fuseau()));
    }
}
