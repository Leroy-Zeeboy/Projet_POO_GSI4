package com.santeconnect.pharmacie_service.controller;

import com.santeconnect.pharmacie_service.entity.Dispensation;
import com.santeconnect.pharmacie_service.entity.LigneDispensation;
import com.santeconnect.pharmacie_service.entity.Lot;
import com.santeconnect.pharmacie_service.entity.Medicament;
import com.santeconnect.pharmacie_service.dto.StockResponse;
import com.santeconnect.pharmacie_service.exception.GestionnaireErreurs;
import com.santeconnect.pharmacie_service.exception.LotPerimeException;
import com.santeconnect.pharmacie_service.exception.MedicamentInconnuException;
import com.santeconnect.pharmacie_service.exception.StockInsuffisantException;
import com.santeconnect.pharmacie_service.service.DispensationService;
import com.santeconnect.pharmacie_service.service.StockService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ApiRestTest {

    @Mock private StockService stockService;
    @Mock private DispensationService dispensationService;

    private MockMvc mvc;

    @BeforeEach
    void preparer() {
        mvc = MockMvcBuilders
                .standaloneSetup(new MedicamentController(stockService),
                        new DispensationController(dispensationService))
                .setControllerAdvice(new GestionnaireErreurs())
                .build();
    }

    private Medicament paracetamol() {
        return new Medicament("PARA500", "Paracetamol 500 mg", 20);
    }

    @Test
    void cree_un_medicament() throws Exception {
        when(stockService.creerMedicament("PARA500", "Paracetamol 500 mg", 20)).thenReturn(paracetamol());

        mvc.perform(post("/api/medicaments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"PARA500\",\"nom\":\"Paracetamol 500 mg\",\"seuilMinimal\":20}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("PARA500"));
    }

    @Test
    void refuse_un_medicament_sans_code() throws Exception {
        mvc.perform(post("/api/medicaments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"\",\"nom\":\"Paracetamol\",\"seuilMinimal\":20}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(stockService);
    }

    @Test
    void receptionne_un_lot() throws Exception {
        Lot lot = new Lot(paracetamol(), "L1", 40, LocalDate.of(2027, 5, 31), LocalDate.of(2026, 12, 1));
        when(stockService.receptionnerLot("PARA500", "L1", 40, LocalDate.of(2027, 5, 31))).thenReturn(lot);

        mvc.perform(post("/api/medicaments/PARA500/lots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroLot\":\"L1\",\"quantite\":40,\"datePeremption\":\"2027-05-31\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroLot").value("L1"));
    }

    @Test
    void refuse_un_lot_sans_date_de_peremption() throws Exception {
        mvc.perform(post("/api/medicaments/PARA500/lots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroLot\":\"L1\",\"quantite\":40}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(stockService);
    }

    @Test
    void consulte_le_stock() throws Exception {
        when(stockService.consulterStock("PARA500"))
                .thenReturn(new StockResponse("PARA500", "Paracetamol 500 mg", 30, 20, List.of()));

        mvc.perform(get("/api/medicaments/PARA500/stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockDisponible").value(30));
    }

    @Test
    void dispense_une_ordonnance() throws Exception {
        Lot lot = new Lot(paracetamol(), "L1", 10, LocalDate.of(2027, 1, 15), LocalDate.of(2026, 11, 1));
        Dispensation dispensation = new Dispensation("ORD-1", LocalDateTime.of(2026, 12, 1, 10, 0));
        dispensation.ajouterLigne(new LigneDispensation(lot, 5));
        when(dispensationService.dispenser(eq("ORD-1"), anyList())).thenReturn(dispensation);

        mvc.perform(post("/api/dispensations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"referenceOrdonnance\":\"ORD-1\",\"lignes\":[{\"codeMedicament\":\"PARA500\",\"quantite\":5}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.referenceOrdonnance").value("ORD-1"))
                .andExpect(jsonPath("$.lignes[0].numeroLot").value("L1"));
    }

    @Test
    void refuse_une_dispensation_sans_ligne() throws Exception {
        mvc.perform(post("/api/dispensations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"referenceOrdonnance\":\"ORD-1\",\"lignes\":[]}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(dispensationService);
    }

    @Test
    void repond_409_quand_le_stock_est_insuffisant() throws Exception {
        when(dispensationService.dispenser(anyString(), anyList()))
                .thenThrow(new StockInsuffisantException(50, 10));

        mvc.perform(post("/api/dispensations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"referenceOrdonnance\":\"ORD-1\",\"lignes\":[{\"codeMedicament\":\"PARA500\",\"quantite\":50}]}"))
                .andExpect(status().isConflict());
    }

    @Test
    void repond_404_quand_le_medicament_est_inconnu() throws Exception {
        when(dispensationService.dispenser(anyString(), anyList()))
                .thenThrow(new MedicamentInconnuException("XXX"));

        mvc.perform(post("/api/dispensations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"referenceOrdonnance\":\"ORD-1\",\"lignes\":[{\"codeMedicament\":\"XXX\",\"quantite\":1}]}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void repond_422_quand_le_lot_est_deja_perime() throws Exception {
        when(stockService.receptionnerLot(anyString(), anyString(), anyInt(), any(LocalDate.class)))
                .thenThrow(new LotPerimeException("L0", LocalDate.of(2026, 11, 30)));

        mvc.perform(post("/api/medicaments/PARA500/lots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroLot\":\"L0\",\"quantite\":10,\"datePeremption\":\"2026-11-30\"}"))
                .andExpect(status().isUnprocessableEntity());
    }
}