package fr.logecampus.utilisateur.domaine.port;

import java.util.UUID;

/**
 * Annuaire des identités (Keycloak) : création d'un compte en libre-service depuis l'application.
 * Le téléphone est rangé dans l'annuaire, jamais renvoyé par l'API (RG-02).
 */
public interface AnnuaireIdentites {

    enum Profil { ETUDIANT, BAILLEUR }

    /** Téléphone au format international camerounais (237 suivi de 9 chiffres). */
    record NouveauCompte(String nomComplet, String email, String telephone, String motDePasse, Profil profil) {

        @Override
        public String toString() {
            // Ni mot de passe ni téléphone dans les journaux.
            return "NouveauCompte[" + email + ", " + profil + "]";
        }
    }

    /**
     * Crée le compte et renvoie son identifiant (sujet des jetons).
     * Lève ConflitException si l'e-mail est déjà utilisé, ServiceIndisponibleException si l'annuaire ne répond pas.
     */
    UUID creerCompte(NouveauCompte compte);
}
