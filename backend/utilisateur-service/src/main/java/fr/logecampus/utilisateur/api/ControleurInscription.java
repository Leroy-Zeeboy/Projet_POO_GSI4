package fr.logecampus.utilisateur.api;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonIgnore;

import fr.logecampus.utilisateur.application.ServiceInscription;
import fr.logecampus.utilisateur.domaine.port.AnnuaireIdentites.Profil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Création de compte depuis l'application (C01), publique : chemin déclaré dans logecampus.securite.chemins-publics
 * et limité en débit à la passerelle. La réponse ne contient ni téléphone ni mot de passe (RG-02).
 */
@RestController
@RequestMapping("/api/comptes/inscription")
class ControleurInscription {

    record DemandeInscription(
            @NotNull Profil profil,
            @NotBlank @Size(min = 3, max = 120) String nomComplet,
            @NotBlank @Email @Size(max = 200) String email,
            @NotBlank @Pattern(regexp = "^(\\+?237)?\\s?6(\\s?\\d){8}$", message = "Numéro camerounais attendu (6XXXXXXXX).") String telephoneInscription,
            @NotBlank @Size(min = 10, max = 128, message = "Le mot de passe compte au moins 10 caractères.") String motDePasse) {

        @JsonIgnore
        @AssertTrue(message = "Le mot de passe doit être différent de l'e-mail.")
        boolean isMotDePasseDifferentDeLEmail() {
            return motDePasse == null || email == null || !motDePasse.equalsIgnoreCase(email.strip());
        }

        @Override
        public String toString() {
            return "DemandeInscription[" + email + ", " + profil + "]";
        }
    }

    record CompteCree(UUID utilisateurId, Profil profil) {
    }

    private final ServiceInscription service;

    ControleurInscription(ServiceInscription service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CompteCree inscrire(@Valid @RequestBody DemandeInscription demande) {
        UUID id = service.inscrire(demande.nomComplet(), demande.email(), demande.telephoneInscription(), demande.motDePasse(),
                demande.profil());
        return new CompteCree(id, demande.profil());
    }
}
