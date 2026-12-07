package fr.logecampus.paiement.infrastructure.operateur;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Accès aux opérateurs (simulateur en DEV et TEST).
 *
 * @param url        adresse de l'opérateur ou du simulateur
 * @param secret     secret partagé des signatures HMAC (variable d'environnement MOMO_SECRET)
 * @param urlRappel  adresse de base des rappels, complétée par /{operateur}
 */
@ConfigurationProperties(prefix = "logecampus.momo")
public record ProprietesMomo(String url, String secret, String urlRappel) {

    @Override
    public String toString() {
        return "ProprietesMomo[url=" + url + ", urlRappel=" + urlRappel + "]";
    }
}
