package fr.logecampus.momo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Collecte acceptée, opérateur inconnu refusé, relevé pour le rapprochement. */
@SpringBootTest(properties = "momo.delai-rappel-ms=10")
@AutoConfigureMockMvc
class OperationControllerTest {

    @Autowired MockMvc mvc;
    @Autowired Journal journal;

    private static String demande(String numero) {
        return "{\"referenceClient\":\"ref-1\",\"montantFcfa\":500,\"numero\":\"" + numero
                + "\",\"urlRappel\":\"http://127.0.0.1:1/rappel\"}";
    }

    @Test
    void une_collecte_repond_en_attente_puis_apparait_au_releve() throws Exception {
        mvc.perform(post("/mtn/collectes").contentType(MediaType.APPLICATION_JSON).content(demande("677000001")))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"));
        LocalDate jour = LocalDate.now(ZoneOffset.UTC);
        await().atMost(Duration.ofSeconds(5)).until(() -> !journal.releve("mtn", jour, jour).isEmpty());
        assertThat(journal.releve("mtn", jour, jour).get(0).statut()).isEqualTo("CONFIRME");
        mvc.perform(get("/mtn/operations").param("du", jour.toString()).param("au", jour.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].nature").value("COLLECTE"));
    }

    @Test
    void un_operateur_inconnu_est_refuse() throws Exception {
        mvc.perform(post("/wave/collectes").contentType(MediaType.APPLICATION_JSON).content(demande("677000001")))
                .andExpect(status().isNotFound());
    }
}
