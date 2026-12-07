package fr.logecampus.paiement.application;

import java.time.ZoneId;

import org.springframework.boot.context.properties.ConfigurationProperties;

import fr.logecampus.commun.argent.MontantFcfa;

/**
 * Valeurs paramétrables de paiement-service (AGENTS.md : jamais de constante en dur).
 *
 * @param montantInscriptionFcfa     montant de l'inscription étudiante (EF-02)
 * @param delaiGraceJours            délai avant pénalité de retard (RG-11)
 * @param delaiRestitutionJours      délai de versement de la caution après la sortie (RG-12)
 * @param fuseau                     fuseau des dates d'échéance et des relances
 */
@ConfigurationProperties(prefix = "logecampus.paiement")
public record ProprietesPaiement(long montantInscriptionFcfa, int delaiGraceJours, int delaiRestitutionJours,
        ZoneId fuseau) {

    public MontantFcfa montantInscription() {
        return MontantFcfa.de(montantInscriptionFcfa);
    }
}
