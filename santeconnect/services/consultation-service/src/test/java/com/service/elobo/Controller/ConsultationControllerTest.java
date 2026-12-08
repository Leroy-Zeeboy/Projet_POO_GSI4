package com.service.elobo.Controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class ConsultationControllerTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext context;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void doit_creer_et_recuperer_une_consultation_via_api() throws Exception {
        String dateFuture = LocalDateTime.now().plusDays(5).withNano(0).toString();
        String jsonRequete = """
                {
                    "patientId": "%s",
                    "medecinId": "%s",
                    "dateHeure": "%s",
                    "motif": "Examen cardiologique"
                }
                """.formatted(UUID.randomUUID(), UUID.randomUUID(), dateFuture);

        // 1. Test POST /api/consultations -> doit retourner 201 Created
        String reponseJson = mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequete))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.motif").value("Examen cardiologique"))
                .andExpect(jsonPath("$.statut").value("PLANIFIEE"))
                .andReturn().getResponse().getContentAsString();

        // Extraction de l'ID généré
        String idCree = reponseJson.split("\"id\":\"")[1].split("\"")[0];

        // 2. Test GET /api/consultations/{id} -> doit retourner 200 OK
        mockMvc.perform(get("/api/consultations/" + idCree))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idCree))
                .andExpect(jsonPath("$.motif").value("Examen cardiologique"));
    }

    @Test
    void doit_retourner_400_si_les_donnees_sont_invalides() throws Exception {
        String datePassee = LocalDateTime.now().minusDays(1).withNano(0).toString();
        String jsonInvalide = """
                {
                    "patientId": "%s",
                    "medecinId": "%s",
                    "dateHeure": "%s",
                    "motif": "Test erreur"
                }
                """.formatted(UUID.randomUUID(), UUID.randomUUID(), datePassee);

        mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalide))
                .andExpect(status().isBadRequest());
    }
}
