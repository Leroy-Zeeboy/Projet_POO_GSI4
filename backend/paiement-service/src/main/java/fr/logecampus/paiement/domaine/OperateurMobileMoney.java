package fr.logecampus.paiement.domaine;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import fr.logecampus.commun.argent.MontantFcfa;

/**
 * Accès aux opérateurs MTN MoMo et Orange Money. Implémentation simulée en DEV et TEST.
 * La réponse n'est jamais une confirmation : le résultat arrive par le rappel signé (RG-09).
 */
public interface OperateurMobileMoney {

    /** Demande de collecte ; lève {@link OperateurIndisponibleException} si l'opérateur refuse la demande. */
    void collecter(Operateur operateur, String referenceClient, MontantFcfa montant, String numero);

    /** Demande de décaissement vers un numéro. */
    void decaisser(Operateur operateur, String referenceClient, MontantFcfa montant, String numero);

    /** Relevé des opérations terminées chez l'opérateur, pour le rapprochement avec le grand livre. */
    List<OperationReleve> releve(Operateur operateur, LocalDate du, LocalDate au);

    record OperationReleve(String referenceOperateur, String referenceClient, String nature, MontantFcfa montant,
            String statut, Instant le) {
    }
}
