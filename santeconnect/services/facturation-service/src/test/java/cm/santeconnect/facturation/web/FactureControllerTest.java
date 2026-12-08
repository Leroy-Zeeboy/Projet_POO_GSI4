package cm.santeconnect.facturation.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class FactureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void creeEtConsulteUneFactureViaApiRest() throws Exception {
        String requeteJson = """
                {
                  "patientId": 10,
                  "consultationId": 42,
                  "montantTotal": 15000
                }
                """;

        mockMvc.perform(post("/api/factures")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requeteJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.patientId").value(10))
                .andExpect(jsonPath("$.montantTotal").value(15000))
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"));

        mockMvc.perform(get("/api/factures/patient/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].consultationId").value(42));
    }
}
