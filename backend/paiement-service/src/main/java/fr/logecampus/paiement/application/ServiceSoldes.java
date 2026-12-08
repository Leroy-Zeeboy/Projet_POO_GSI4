package fr.logecampus.paiement.application;

import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.paiement.domaine.BailleurNonValideException;
import fr.logecampus.paiement.domaine.ComptesBailleurs;
import fr.logecampus.paiement.domaine.NumeroMasque;
import fr.logecampus.paiement.domaine.Operateur;
import fr.logecampus.paiement.infrastructure.persistance.AuditRepository;
import fr.logecampus.paiement.infrastructure.persistance.AuditRepository.EntreeAudit;
import fr.logecampus.paiement.infrastructure.persistance.GrandLivreRepository;
import fr.logecampus.paiement.infrastructure.persistance.GrandLivreRepository.Mouvement;
import fr.logecampus.paiement.infrastructure.persistance.TransactionRepository;
import fr.logecampus.paiement.infrastructure.persistance.TransactionRepository.Filtre;
import fr.logecampus.paiement.infrastructure.persistance.TransactionRepository.Transaction;

/** Solde virtuel du bailleur (EF-40, EF-41), compte de collecte (EF-57), journal d'audit (EF-60). */
@Service
public class ServiceSoldes {

    private static final Logger LOG = LoggerFactory.getLogger(ServiceSoldes.class);

    public record SoldeBailleur(MontantFcfa solde, String numeroRetraitMasque, Operateur operateurRetrait,
            Instant misAJourLe) {
    }

    public record CompteCollecte(MontantFcfa liquidites, MontantFcfa soldesDusBailleurs,
            MontantFcfa encaissementsNets, Instant misAJourLe) {
    }

    private final GrandLivreRepository grandLivre;
    private final TransactionRepository transactions;
    private final AuditRepository audit;
    private final ComptesBailleurs comptes;

    public ServiceSoldes(GrandLivreRepository grandLivre, TransactionRepository transactions, AuditRepository audit,
            ComptesBailleurs comptes) {
        this.grandLivre = grandLivre;
        this.transactions = transactions;
        this.audit = audit;
        this.comptes = comptes;
    }

    @Transactional(readOnly = true)
    public SoldeBailleur solde(UUID bailleurId) {
        ComptesBailleurs.CompteRetrait compte = comptes.compteRetrait(bailleurId)
                .orElseThrow(BailleurNonValideException::new);
        return new SoldeBailleur(grandLivre.soldeBailleur(bailleurId), NumeroMasque.masquer(compte.numeroRetrait()),
                compte.operateur(), grandLivre.derniereEcriture(bailleurId));
    }

    @Transactional(readOnly = true)
    public Page<Mouvement> mouvements(UUID bailleurId, int page, int taille) {
        return new Page<>(grandLivre.mouvements(bailleurId, page, taille), page, taille,
                grandLivre.compterMouvements(bailleurId));
    }

    @Transactional(readOnly = true)
    public CompteCollecte compteCollecte() {
        MontantFcfa liquidites = grandLivre.liquidites();
        MontantFcfa dus = grandLivre.soldesDusBailleurs();
        long nets = liquidites.valeur() - dus.valeur();
        if (nets < 0) {
            // Ne devrait jamais arriver : chaque crédit bailleur a son encaissement. Signalé pour le rapprochement.
            LOG.error("Compte de collecte incohérent : liquidités {} < soldes dus {}", liquidites, dus);
        }
        return new CompteCollecte(liquidites, dus, MontantFcfa.de(Math.max(0, nets)), grandLivre.derniereEcriture(null));
    }

    @Transactional(readOnly = true)
    public Page<Transaction> transactions(Filtre filtre, int page, int taille) {
        return new Page<>(transactions.lister(filtre, page, taille), page, taille, transactions.compter(filtre));
    }

    @Transactional(readOnly = true)
    public Page<EntreeAudit> audit(String action, int page, int taille) {
        return new Page<>(audit.lister(action, page, taille), page, taille, audit.compter(action));
    }
}
