package fr.logecampus.utilisateur.application;

import java.util.UUID;

import org.springframework.stereotype.Service;

import fr.logecampus.utilisateur.domaine.port.AnnuaireIdentites;
import fr.logecampus.utilisateur.domaine.port.AnnuaireIdentites.NouveauCompte;
import fr.logecampus.utilisateur.domaine.port.AnnuaireIdentites.Profil;
import fr.logecampus.utilisateur.domaine.port.AttributionRoles;

/**
 * Création de compte en libre-service (EF-04, EF-05) : aucun administrateur n'intervient.
 * Un bailleur obtient tout de suite son rôle ; seule la publication attend la validation de ses pièces (RG-03).
 */
@Service
public class ServiceInscription {

    private final AnnuaireIdentites annuaire;
    private final AttributionRoles roles;

    public ServiceInscription(AnnuaireIdentites annuaire, AttributionRoles roles) {
        this.annuaire = annuaire;
        this.roles = roles;
    }

    public UUID inscrire(String nomComplet, String email, String telephone, String motDePasse, Profil profil) {
        UUID id = annuaire.creerCompte(new NouveauCompte(nomComplet.strip(), email.strip().toLowerCase(),
                telephoneInternational(telephone), motDePasse, profil));
        if (profil == Profil.BAILLEUR) {
            roles.devenirBailleur(id);
        }
        return id;
    }

    /** « 677123456 » ou « 237677123456 » (espaces tolérés) → « 237677123456 ». */
    static String telephoneInternational(String telephone) {
        String chiffres = telephone.replaceAll("\\D", "");
        return chiffres.startsWith("237") ? chiffres : "237" + chiffres;
    }
}
