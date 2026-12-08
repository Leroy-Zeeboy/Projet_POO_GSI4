package fr.logecampus.paiement.application;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.paiement.domaine.BailleurNonValideException;
import fr.logecampus.paiement.domaine.ComptesBailleurs;
import fr.logecampus.paiement.domaine.ComptesBailleurs.CompteRetrait;
import fr.logecampus.paiement.domaine.Decaissement;
import fr.logecampus.paiement.domaine.NatureDecaissement;
import fr.logecampus.paiement.domaine.ReglesRetrait;
import fr.logecampus.paiement.domaine.StatutDecaissement;
import fr.logecampus.paiement.infrastructure.persistance.DecaissementRepository;
import fr.logecampus.paiement.infrastructure.persistance.GrandLivreRepository;

/** Retraits du bailleur vers son seul numéro enregistré (EF-41, RG-10). */
@Service
public class ServiceRetraits {

    private final DecaissementRepository decaissements;
    private final GrandLivreRepository grandLivre;
    private final ComptesBailleurs comptes;
    private final ServiceDecaissements serviceDecaissements;
    private final Journal journal;
    private final Clock horloge;

    public ServiceRetraits(DecaissementRepository decaissements, GrandLivreRepository grandLivre,
            ComptesBailleurs comptes, ServiceDecaissements serviceDecaissements, Journal journal, Clock horloge) {
        this.decaissements = decaissements;
        this.grandLivre = grandLivre;
        this.comptes = comptes;
        this.serviceDecaissements = serviceDecaissements;
        this.journal = journal;
        this.horloge = horloge;
    }

    @Transactional
    public Resultat<Decaissement> demander(UUID bailleurId, MontantFcfa montant, UUID cle) {
        Optional<Decaissement> existant = decaissements.parCleIdempotence(bailleurId, cle);
        if (existant.isPresent()) {
            if (!existant.get().montant().equals(montant)) {
                throw new ConflitException("Cette clé d'idempotence a déjà servi pour un autre montant.");
            }
            return new Resultat<>(existant.get(), false);
        }
        CompteRetrait compte = comptes.compteRetrait(bailleurId).orElseThrow(BailleurNonValideException::new);
        decaissements.verrouillerDecaissements();
        try {
            ReglesRetrait.verifier(compte.valide(), montant, grandLivre.soldeBailleur(bailleurId),
                    serviceDecaissements.liquiditesDisponibles());
        } catch (RuntimeException refus) {
            journal.tracerToujours("RETRAIT_REFUSE", bailleurId.toString(), bailleurId, montant, refus.getMessage());
            throw refus;
        }
        Decaissement retrait = new Decaissement(UUID.randomUUID(), NatureDecaissement.RETRAIT,
                StatutDecaissement.EN_ATTENTE, bailleurId, bailleurId, null, null, null, montant, compte.operateur(),
                compte.numeroRetrait(), null, null, cle, Instant.now(horloge), null);
        serviceDecaissements.lancer(retrait, bailleurId.toString());
        return new Resultat<>(retrait, true);
    }

    @Transactional(readOnly = true)
    public Page<Decaissement> lister(UUID bailleurId, int page, int taille) {
        return new Page<>(decaissements.retraits(bailleurId, page, taille), page, taille,
                decaissements.compterRetraits(bailleurId));
    }

    @Transactional(readOnly = true)
    public Decaissement lire(UUID bailleurId, UUID retraitId) {
        Decaissement d = decaissements.trouver(retraitId)
                .filter(r -> r.nature() == NatureDecaissement.RETRAIT)
                .orElseThrow(() -> new IntrouvableException("Retrait introuvable."));
        if (!d.bailleurId().equals(bailleurId)) {
            throw new AccesInterditException("Ce retrait n'est pas le vôtre.");
        }
        return d;
    }
}
