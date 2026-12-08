package fr.logecampus.paiement.application;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.paiement.infrastructure.persistance.AuditRepository;

/** Journal d'audit des actions sensibles sur l'argent (EF-60). Jamais de numéro complet. */
@Component
public class Journal {

    public static final String SYSTEME = "systeme";

    private final AuditRepository audit;

    public Journal(AuditRepository audit) {
        this.audit = audit;
    }

    public void tracer(String action, String acteur, UUID cible, MontantFcfa montant, String details) {
        audit.tracer(action, acteur, cible, montant == null ? null : montant.valeur(), details);
    }

    /** Trace conservée même si la transaction appelante est annulée (refus, incohérence). */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void tracerToujours(String action, String acteur, UUID cible, MontantFcfa montant, String details) {
        tracer(action, acteur, cible, montant, details);
    }
}
