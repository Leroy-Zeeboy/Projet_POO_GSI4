package cm.voyagecam.agence.infrastructure.web;

import cm.voyagecam.agence.application.AgenceApplicationService;
import cm.voyagecam.agence.domain.model.*;
import cm.voyagecam.common.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AgenceController.class)
class AgenceControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private AgenceApplicationService service;

    @Test
    void endpoints_agences_lignes_et_tarifs_repondent_au_format_charte() throws Exception {
        UUID aId = UUID.randomUUID();
        UUID lId = UUID.randomUUID();
        when(service.creerAgence("Buca", "Douala", "699")).thenReturn(new Agence(aId, "Buca", "Douala", "699"));
        when(service.listerAgences()).thenReturn(List.of(new Agence(aId, "Buca", "Douala", "699")));
        when(service.creerLigne(any(), any(), any(), anyInt(), anyInt(), anyInt()))
                .thenReturn(new Ligne(lId, aId, "Douala", "Yaoundé", new TarifLigne(MontantFCFA.de(5000), MontantFCFA.de(8000), 50)));
        when(service.calculerTarif(lId, ClasseBus.VIP, CategoriePassager.ADULTE)).thenReturn(MontantFCFA.de(8000));

        mockMvc.perform(post("/api/v1/agences").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Buca\",\"ville\":\"Douala\",\"telephone\":\"699\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/agences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Buca"));

        mockMvc.perform(post("/api/v1/lignes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"agenceId\":\"" + aId + "\",\"villeDepart\":\"Douala\",\"villeArrivee\":\"Yaoundé\",\"prixClassique\":5000,\"prixVip\":8000,\"reductionEnfantPourcent\":50}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/lignes/" + lId + "/tarifs?classe=VIP&categorie=ADULTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montant").value(8000));
    }

    @Test
    void retourne_apiError_en_cas_derreur_metier_ou_validation() throws Exception {
        when(service.calculerTarif(any(), any(), any()))
                .thenThrow(new BusinessException(404, "LIGNE_INTROUVABLE", "Ligne inconnue"));

        mockMvc.perform(get("/api/v1/lignes/" + UUID.randomUUID() + "/tarifs?classe=CLASSIQUE&categorie=ADULTE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("LIGNE_INTROUVABLE"));

        mockMvc.perform(post("/api/v1/agences").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\",\"ville\":\"Douala\",\"telephone\":\"699\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_INVALIDE"));
    }
}
