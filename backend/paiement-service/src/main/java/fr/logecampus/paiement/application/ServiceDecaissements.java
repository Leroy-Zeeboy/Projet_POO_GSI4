package fr.logecampus.paiement.application;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.paiement.domaine.Decaissement;
import fr.logecampus.paiement.domaine.NatureDecaissement;
import fr.logecampus.paiement.domaine.OperateurMobileMoney;
import fr.logecampus.paiement.infrastructure.persistance.DecaissementRepository;
import fr.logecampus.paiement.infrastructure.persistance.DecompteRepository;
import fr.logecampus.paiement.infrastructure.persistance.GrandLivreRepository;
import fr.logecampus.paiement.infrastructure.persistance.PaiementRepository;

/** Sorties d'argent : écriture à la demande, puis confirmation ou annulation sur le rappel signé. */
@Service
public class ServiceDecaissements {

    private static final Logger LOG = LoggerFactory.getLogger(ServiceDecaissements.class);

    private final DecaissementRepository decaissements;
    private final GrandLivreRepository grandLivre;
    private final PaiementRepository paiements;
    private final DecompteRepository decomptes;
    private final OperateurMobileMoney operateur;
    private final PublicateurEvenements publicateur;
    private final Journal journal;

    public ServiceDecaissements(DecaissementRepository decaissements, GrandLivreRepository grandLivre,
            PaiementRepository paiements, DecompteRepository decomptes, OperateurMobileMoney operateur,
            PublicateurEvenements publicateur, Journal journal) {
        this.decaissements = decaissements;
        this.grandLivre = grandLivre;
        this.paiements = paiements;
        this.decomptes = decomptes;
        this.operateur = operateur;
        this.publicateur = publicateur;
        this.journal = journal;
    }

    /** À appeler sous {@link DecaissementRepository#verrouillerDecaissements()}, dans la transaction de l'appelant. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void lancer(Decaissement d, String acteur) {
        decaissements.inserer(d);
        grandLivre.inserer(d.ecritureDeDemande(), d.id());
        operateur.decaisser(d.operateur(), d.id().toString(), d.montant(), d.numero());
        journal.tracer(d.nature() + "_DEMANDE", acteur, d.id(), d.montant(), "operateur " + d.operateur());
    }

    /** Liquidités disponibles : argent détenu moins les décaissements déjà demandés et pas encore confirmés. */
    @Transactional(propagation = Propagation.MANDATORY)
    public MontantFcfa liquiditesDisponibles() {
        return grandLivre.liquidites().moins(decaissements.enAttente());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void traiterRappel(RappelOperateur rappel, Decaissement d) {
        if (rappel.confirme()) {
            if (rappel.montantFcfa() != d.montant().valeur()) {
                throw new ConflitException("Montant du rappel différent du montant attendu : rien n'est confirmé.");
            }
            d.confirmer(rappel.referenceOperateur(), java.time.Instant.now());
            decaissements.enregistrerResultat(d);
            grandLivre.inserer(d.ecritureDeConfirmation(), d.id());
            apresConfirmation(d);
            journal.tracer(d.nature() + "_CONFIRME", Journal.SYSTEME, d.id(), d.montant(), rappel.referenceOperateur());
        } else {
            d.echouer(rappel.referenceOperateur(), "Versement refusé par l'opérateur", java.time.Instant.now());
            decaissements.enregistrerResultat(d);
            grandLivre.inserer(d.ecritureDAnnulation(), d.id());
            LOG.warn("Décaissement {} {} en échec : solde virtuel recrédité", d.nature(), d.id());
            journal.tracer(d.nature() + "_ECHEC", Journal.SYSTEME, d.id(), d.montant(), rappel.referenceOperateur());
        }
    }

    private void apresConfirmation(Decaissement d) {
        if (d.nature() == NatureDecaissement.RETRAIT) {
            publicateur.publier(Topics.RETRAIT_EFFECTUE, d.bailleurId().toString(), Map.of(
                    "retraitId", d.id().toString(),
                    "bailleurId", d.bailleurId().toString(),
                    "montantFcfa", d.montant().valeur()));
        } else if (d.nature() == NatureDecaissement.REMBOURSEMENT_CAUTION) {
            paiements.trouverPourMiseAJour(d.paiementId()).ifPresent(p -> {
                p.rembourser();
                paiements.enregistrerResultat(p);
                publicateur.publier(Topics.PAIEMENT_REMBOURSE, p.id().toString(), Map.of(
                        "paiementId", p.id().toString(),
                        "type", p.type().name(),
                        "montantFcfa", p.montant().valeur(),
                        "etudiantId", p.etudiantId().toString(),
                        "logementId", String.valueOf(p.logementId()),
                        "bailleurId", String.valueOf(p.bailleurId())));
            });
        } else {
            decomptes.marquerVerse(d.bailId());
        }
    }
}
