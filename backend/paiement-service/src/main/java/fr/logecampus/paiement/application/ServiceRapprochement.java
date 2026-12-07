package fr.logecampus.paiement.application;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.paiement.domaine.Operateur;
import fr.logecampus.paiement.domaine.OperateurMobileMoney;
import fr.logecampus.paiement.domaine.OperateurMobileMoney.OperationReleve;
import fr.logecampus.paiement.infrastructure.persistance.GrandLivreRepository;
import fr.logecampus.paiement.infrastructure.persistance.GrandLivreRepository.EcritureCollecte;

/**
 * Rapprochement du grand livre avec le relevé des opérateurs (architecture.md, section 4) :
 * toute opération confirmée chez l'opérateur doit avoir son écriture de collecte, au même montant, et inversement.
 */
@Service
public class ServiceRapprochement {

    public enum TypeEcart { ABSENTE_DU_GRAND_LIVRE, ABSENTE_CHEZ_OPERATEUR, MONTANT_DIFFERENT }

    public record Ecart(TypeEcart type, String referenceOperateur, String referenceClient, Long montantGrandLivreFcfa,
            Long montantOperateurFcfa) {
    }

    public record Rapprochement(LocalDate du, LocalDate au, int concordantes, List<Ecart> ecarts) {
    }

    private final GrandLivreRepository grandLivre;
    private final OperateurMobileMoney operateur;
    private final Journal journal;

    public ServiceRapprochement(GrandLivreRepository grandLivre, OperateurMobileMoney operateur, Journal journal) {
        this.grandLivre = grandLivre;
        this.operateur = operateur;
        this.journal = journal;
    }

    @Transactional
    public Rapprochement rapprocher(LocalDate du, LocalDate au, String acteur) {
        if (au.isBefore(du)) {
            throw new IllegalArgumentException("La date de fin précède la date de début.");
        }
        Map<String, EcritureCollecte> livre = new HashMap<>();
        grandLivre.ecrituresCollecte(du, au).forEach(e -> livre.put(e.referenceOperateur(), e));
        List<Ecart> ecarts = new ArrayList<>();
        int concordantes = 0;
        for (Operateur op : Operateur.values()) {
            for (OperationReleve o : operateur.releve(op, du, au)) {
                if (!"CONFIRME".equals(o.statut())) {
                    continue;
                }
                EcritureCollecte e = livre.remove(o.referenceOperateur());
                if (e == null) {
                    ecarts.add(new Ecart(TypeEcart.ABSENTE_DU_GRAND_LIVRE, o.referenceOperateur(), o.referenceClient(),
                            null, o.montant().valeur()));
                } else if (e.montantFcfa() != o.montant().valeur()) {
                    ecarts.add(new Ecart(TypeEcart.MONTANT_DIFFERENT, o.referenceOperateur(), o.referenceClient(),
                            e.montantFcfa(), o.montant().valeur()));
                } else {
                    concordantes++;
                }
            }
        }
        livre.values().forEach(e -> ecarts.add(new Ecart(TypeEcart.ABSENTE_CHEZ_OPERATEUR, e.referenceOperateur(),
                null, e.montantFcfa(), null)));
        journal.tracer("RAPPROCHEMENT", acteur, null, null,
                du + " au " + au + " ; " + concordantes + " concordantes ; " + ecarts.size() + " écarts");
        return new Rapprochement(du, au, concordantes, ecarts);
    }
}
