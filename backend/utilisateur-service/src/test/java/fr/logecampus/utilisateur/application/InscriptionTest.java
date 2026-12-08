package fr.logecampus.utilisateur.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import fr.logecampus.utilisateur.domaine.commun.ConflitException;
import fr.logecampus.utilisateur.domaine.commun.ServiceIndisponibleException;
import fr.logecampus.utilisateur.domaine.port.AnnuaireIdentites.NouveauCompte;
import fr.logecampus.utilisateur.domaine.port.AnnuaireIdentites.Profil;

/** Création de compte en libre-service depuis l'application (EF-04, EF-05), sans intervention de l'administrateur. */
class InscriptionTest extends TestIntegration {

    @Autowired
    MockMvc mvc;

    private ResultActions inscrire(String corps) throws Exception {
        // Aucun jeton : la page d'inscription est publique.
        return mvc.perform(post("/api/comptes/inscription").contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private static String corps(String profil, String email, String telephone, String motDePasse) {
        return """
                {"profil":"%s","nomComplet":"Aïcha Ndongo","email":"%s","telephoneInscription":"%s","motDePasse":"%s"}"""
                .formatted(profil, email, telephone, motDePasse);
    }

    @Test
    void un_etudiant_cree_son_compte_sans_administrateur() throws Exception {
        UUID id = UUID.randomUUID();
        when(annuaire.creerCompte(any())).thenReturn(id);

        String reponse = inscrire(corps("ETUDIANT", "aicha@exemple.cm", "677123456", "motdepasse-solide"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.utilisateurId").value(id.toString()))
                .andExpect(jsonPath("$.profil").value("ETUDIANT"))
                .andReturn().getResponse().getContentAsString();

        ArgumentCaptor<NouveauCompte> compte = ArgumentCaptor.forClass(NouveauCompte.class);
        verify(annuaire).creerCompte(compte.capture());
        assertThat(compte.getValue().profil()).isEqualTo(Profil.ETUDIANT);
        assertThat(compte.getValue().email()).isEqualTo("aicha@exemple.cm");
        assertThat(compte.getValue().telephone()).isEqualTo("237677123456");
        verify(roles, never()).devenirBailleur(any());
        // RG-02 : ni téléphone ni mot de passe dans la réponse.
        assertThat(reponse).doesNotContain("677123456").doesNotContain("motdepasse").doesNotContain("telephone");
    }

    @Test
    void un_bailleur_cree_son_compte_puis_depose_son_dossier() throws Exception {
        UUID id = UUID.randomUUID();
        when(annuaire.creerCompte(any())).thenReturn(id);

        inscrire(corps("BAILLEUR", "jean@exemple.cm", "237699887766", "motdepasse-solide"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.profil").value("BAILLEUR"));

        // Le compte est créé tout de suite ; seule la publication attend la validation des pièces (RG-03).
        verify(roles).devenirBailleur(id);
    }

    @Test
    void donnees_invalides_400() throws Exception {
        inscrire(corps("ETUDIANT", "pas-un-email", "677123456", "motdepasse-solide")).andExpect(status().isBadRequest());
        inscrire(corps("ETUDIANT", "a@exemple.cm", "12345", "motdepasse-solide")).andExpect(status().isBadRequest());
        inscrire(corps("ETUDIANT", "a@exemple.cm", "677123456", "court")).andExpect(status().isBadRequest());
        inscrire(corps("ADMIN", "a@exemple.cm", "677123456", "motdepasse-solide")).andExpect(status().isBadRequest());
        inscrire(corps("ETUDIANT", "a@exemple.cm", "677123456", "a@exemple.cm")).andExpect(status().isBadRequest());
        verify(annuaire, never()).creerCompte(any());
    }

    @Test
    void email_deja_utilise_409() throws Exception {
        when(annuaire.creerCompte(any())).thenThrow(new ConflitException("Un compte existe déjà avec cet e-mail."));

        inscrire(corps("ETUDIANT", "aicha@exemple.cm", "677123456", "motdepasse-solide"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Un compte existe déjà avec cet e-mail."));
    }

    @Test
    void annuaire_indisponible_503() throws Exception {
        when(annuaire.creerCompte(any())).thenThrow(new ServiceIndisponibleException("La création de compte est momentanément indisponible."));

        inscrire(corps("ETUDIANT", "aicha@exemple.cm", "677123456", "motdepasse-solide"))
                .andExpect(status().isServiceUnavailable());
    }
}
