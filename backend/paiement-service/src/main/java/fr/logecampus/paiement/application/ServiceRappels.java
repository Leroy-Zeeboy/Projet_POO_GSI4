package fr.logecampus.paiement.application;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.paiement.domaine.Decaissement;
import fr.logecampus.paiement.domaine.GrandLivre;
import fr.logecampus.paiement.domaine.Operateur;
import fr.logecampus.paiement.domaine.Paiement;
import fr.logecampus.paiement.domaine.StatutDecaissement;
import fr.logecampus.paiement.domaine.StatutPaiement;
import fr.logecampus.paiement.domaine.TypePaiement;
import fr.logecampus.paiement.infrastructure.operateur.SignatureMomo;
import fr.logecampus.paiement.infrastructure.persistance.BailSuiviRepository;
import fr.logecampus.paiement.infrastructure.persistance.DecaissementRepository;
import fr.logecampus.paiement.infrastructure.persistance.GrandLivreRepository;
import fr.logecampus.paiement.infrastructure.persistance.PaiementRepository;
import fr.logecampus.paiement.infrastructure.persistance.QuittanceRepository;

/**
 * Rappels signés des opérateurs : seul chemin vers « Confirmé » ou « Échec » (RG-09).
 * Un rappel déjà traité (même référence opérateur, ou opération déjà terminée) est ignoré sans effet.
 */
@Service
public class ServiceRappels {

    private static final Logger LOG = LoggerFactory.getLogger(ServiceRappels.class);

    private final SignatureMomo signature;
    private final ObjectMapper json;
    private final PaiementRepository paiements;
    private final DecaissementRepository decaissements;
    private final QuittanceRepository quittances;
    private final GrandLivreRepository grandLivre;
    private final BailSuiviRepository baux;
    private final ServiceDecaissements serviceDecaissements;
    private final PublicateurEvenements publicateur;
    private final Journal journal;
    private final Clock horloge;

    @SuppressWarnings("java:S107")
    public ServiceRappels(SignatureMomo signature, ObjectMapper json, PaiementRepository paiements,
            DecaissementRepository decaissements, QuittanceRepository quittances, GrandLivreRepository grandLivre,
            BailSuiviRepository baux, ServiceDecaissements serviceDecaissements, PublicateurEvenements publicateur,
            Journal journal, Clock horloge) {
        this.signature = signature;
        this.json = json;
        this.paiements = paiements;
        this.decaissements = decaissements;
        this.quittances = quittances;
        this.grandLivre = grandLivre;
        this.baux = baux;
        this.serviceDecaissements = serviceDecaissements;
        this.publicateur = publicateur;
        this.journal = journal;
        this.horloge = horloge;
    }

    @Transactional
    public void traiter(String operateurChemin, String corps, String signatureRecue) {
        if (!signature.valide(corps, signatureRecue)) {
            throw new SignatureInvalideException();
        }
        Operateur operateur;
        RappelOperateur rappel;
        try {
            operateur = Operateur.depuisChemin(operateurChemin);
            rappel = json.readValue(corps, RappelOperateur.class);
        } catch (JsonProcessingException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Rappel de l'opérateur illisible.");
        }
        rappel.verifier();
        UUID referenceClient = uuid(rappel.referenceClient());
        if ("COLLECTE".equals(rappel.nature())) {
            Paiement p = paiements.trouverPourMiseAJour(referenceClient)
                    .orElseThrow(() -> new IntrouvableException("Référence client inconnue."));
            verifierOperateur(operateur, p.operateur());
            if (dejaTraite(rappel, p.statut() != StatutPaiement.EN_ATTENTE, p.referenceOperateur())) {
                return;
            }
            traiterPaiement(rappel, p);
        } else {
            Decaissement d = decaissements.trouverPourMiseAJour(referenceClient)
                    .orElseThrow(() -> new IntrouvableException("Référence client inconnue."));
            verifierOperateur(operateur, d.operateur());
            if (dejaTraite(rappel, d.statut() != StatutDecaissement.EN_ATTENTE, d.referenceOperateur())) {
                return;
            }
            serviceDecaissements.traiterRappel(rappel, d);
        }
    }

    private boolean dejaTraite(RappelOperateur rappel, boolean termine, String referenceConnue) {
        if (termine) {
            if (!rappel.referenceOperateur().equals(referenceConnue)) {
                LOG.warn("Rappel {} ignoré : opération {} déjà terminée", rappel.referenceOperateur(),
                        rappel.referenceClient());
            }
            return true;
        }
        if (paiements.referenceOperateurConnue(rappel.referenceOperateur())) {
            LOG.warn("Rappel ignoré : référence opérateur {} déjà comptabilisée", rappel.referenceOperateur());
            return true;
        }
        return false;
    }

    private void traiterPaiement(RappelOperateur rappel, Paiement p) {
        Instant maintenant = Instant.now(horloge);
        if (!rappel.confirme()) {
            // RG-09 : aucune écriture, aucun reçu, aucun déblocage.
            p.echouer(rappel.referenceOperateur(), "Paiement refusé par l'opérateur. Vous pouvez réessayer.", maintenant);
            paiements.enregistrerResultat(p);
            GrandLivre.ecrituresDEchec().forEach(e -> grandLivre.inserer(e, p.id()));
            publicateur.publier(Topics.PAIEMENT_ECHOUE, p.id().toString(), Map.of(
                    "paiementId", p.id().toString(), "type", p.type().name(), "motif", p.motifEchec(),
                    "etudiantId", p.etudiantId().toString()));
            journal.tracer("PAIEMENT_ECHEC", Journal.SYSTEME, p.id(), p.montant(), rappel.referenceOperateur());
            return;
        }
        if (rappel.montantFcfa() != p.montant().valeur()) {
            journal.tracerToujours("PAIEMENT_MONTANT_INCOHERENT", Journal.SYSTEME, p.id(), p.montant(),
                    "recu " + rappel.montantFcfa() + " ; ref " + rappel.referenceOperateur());
            throw new ConflitException("Montant du rappel différent du montant attendu : rien n'est confirmé.");
        }
        String numero = quittances.prochainNumero(maintenant);
        p.confirmer(rappel.referenceOperateur(), numero, maintenant);
        paiements.enregistrerResultat(p);
        quittances.emettre(numero, p, maintenant);
        GrandLivre.ecrituresDeConfirmation(p.type(), p.montant(), p.bailleurId(), p.logementId(),
                p.referenceOperateur(), numero).forEach(e -> grandLivre.inserer(e, p.id()));
        if (p.type() == TypePaiement.LOYER) {
            baux.marquerPayees(p.bailId(), p.moisCouverts(), numero);
            Map<String, Object> loyer = new HashMap<>();
            loyer.put("bailId", p.bailId().toString());
            loyer.put("paiementId", p.id().toString());
            loyer.put("periode", p.periode().name());
            loyer.put("moisCouverts", p.moisCouverts().stream().map(Object::toString).toList());
            loyer.put("quittanceNumero", numero);
            // Destinataires de la notification « Loyer payé » (EF-62).
            loyer.put("etudiantId", p.etudiantId().toString());
            if (p.bailleurId() != null) {
                loyer.put("bailleurId", p.bailleurId().toString());
            }
            publicateur.publier(Topics.LOYER_PAYE, p.bailId().toString(), loyer);
        }
        publicateur.publier(Topics.PAIEMENT_CONFIRME, p.id().toString(), payloadConfirmation(p));
        journal.tracer("PAIEMENT_CONFIRME", Journal.SYSTEME, p.id(), p.montant(),
                p.type() + " ; quittance " + numero + " ; ref " + p.referenceOperateur());
    }

    private static Map<String, Object> payloadConfirmation(Paiement p) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("paiementId", p.id().toString());
        payload.put("type", p.type().name());
        payload.put("montantFcfa", p.montant().valeur());
        payload.put("referenceOperateur", p.referenceOperateur());
        payload.put("etudiantId", p.etudiantId().toString());
        payload.put("quittanceNumero", p.quittanceNumero());
        Optional.ofNullable(p.bailleurId()).ifPresent(v -> payload.put("bailleurId", v.toString()));
        Optional.ofNullable(p.logementId()).ifPresent(v -> payload.put("logementId", v.toString()));
        Optional.ofNullable(p.bailId()).ifPresent(v -> payload.put("bailId", v.toString()));
        return payload;
    }

    private static void verifierOperateur(Operateur recu, Operateur attendu) {
        if (recu != attendu) {
            throw new ConflitException("Le rappel ne vient pas de l'opérateur du paiement.");
        }
    }

    private static UUID uuid(String valeur) {
        try {
            return UUID.fromString(valeur);
        } catch (IllegalArgumentException e) {
            throw new IntrouvableException("Référence client inconnue.");
        }
    }
}
