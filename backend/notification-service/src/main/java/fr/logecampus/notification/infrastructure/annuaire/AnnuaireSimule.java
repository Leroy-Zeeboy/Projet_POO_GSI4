package fr.logecampus.notification.infrastructure.annuaire;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import fr.logecampus.notification.domaine.AnnuaireContacts;
import fr.logecampus.notification.domaine.Coordonnees;

/**
 * Annuaire simulé (DEV, TEST) : e-mail fictif dérivé de l'identifiant, reçu par Mailpit,
 * et numéro fictif de configuration pour le SMS simulé.
 */
@Component
@ConditionalOnProperty(name = "logecampus.notification.annuaire", havingValue = "simule", matchIfMissing = true)
class AnnuaireSimule implements AnnuaireContacts {

    private final String domaine;
    private final String numeroFictif;

    AnnuaireSimule(@Value("${logecampus.notification.simule.domaine-email}") String domaine,
            @Value("${logecampus.notification.simule.numero}") String numeroFictif) {
        this.domaine = domaine;
        this.numeroFictif = numeroFictif;
    }

    @Override
    public Optional<Coordonnees> coordonnees(String utilisateurId) {
        return Optional.of(new Coordonnees(numeroFictif, utilisateurId + "@" + domaine));
    }
}
