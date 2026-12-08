package com.santeconnect.pharmacie_service.service;

import com.santeconnect.pharmacie_service.entity.Dispensation;
import com.santeconnect.pharmacie_service.entity.Lot;
import com.santeconnect.pharmacie_service.entity.Medicament;
import com.santeconnect.pharmacie_service.evenement.PublicateurEvenementStock;
import com.santeconnect.pharmacie_service.evenement.StockSeuilAtteint;
import com.santeconnect.pharmacie_service.exception.MedicamentInconnuException;
import com.santeconnect.pharmacie_service.exception.StockInsuffisantException;
import com.santeconnect.pharmacie_service.repository.DispensationRepository;
import com.santeconnect.pharmacie_service.repository.LotRepository;
import com.santeconnect.pharmacie_service.repository.MedicamentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DispensationServiceTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 1);

    @Mock private MedicamentRepository medicamentRepository;
    @Mock private LotRepository lotRepository;
    @Mock private DispensationRepository dispensationRepository;
    @Mock private PublicateurEvenementStock publicateur;

    private DispensationService service;

    @BeforeEach
    void preparer() {
        Clock horloge = Clock.fixed(Instant.parse("2026-12-01T00:00:00Z"), ZoneOffset.UTC);
        service = new DispensationService(medicamentRepository, lotRepository,
                dispensationRepository, publicateur, horloge);
    }

    private Medicament paracetamol(int seuil) {
        Medicament m = new Medicament("PARA500", "Paracétamol 500 mg", seuil);
        ReflectionTestUtils.setField(m, "id", 1L);
        return m;
    }

    private Lot lot(Medicament m, String numero, int quantite, LocalDate peremption) {
        return new Lot(m, numero, quantite, peremption, LocalDate.of(2026, 11, 1));
    }

    private void donnerStock(Medicament m, long stockTotal, Lot... lots) {
        when(medicamentRepository.findByCode("PARA500")).thenReturn(Optional.of(m));
        when(lotRepository.stockDisponible(1L, AUJOURDHUI)).thenReturn(stockTotal);
        when(lotRepository.findLotsDisponiblesFefo(1L, AUJOURDHUI)).thenReturn(List.of(lots));
        lenient().when(dispensationRepository.save(any(Dispensation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void dispense_selon_premier_perime_premier_sorti_et_decremente_les_lots() {
        Medicament m = paracetamol(5);
        Lot tot = lot(m, "L1", 10, LocalDate.of(2027, 1, 15));
        Lot tard = lot(m, "L2", 20, LocalDate.of(2027, 3, 10));
        donnerStock(m, 30, tard, tot);

        Dispensation resultat = service.dispenser("ORD-1", List.of(new LigneDemande("PARA500", 15)));

        assertEquals("ORD-1", resultat.getReferenceOrdonnance());
        assertEquals(2, resultat.getLignes().size());
        assertEquals(0, tot.getQuantiteRestante());
        assertEquals(15, tard.getQuantiteRestante());
    }

    @Test
    void publie_un_evenement_quand_le_stock_passe_sous_le_seuil() {
        Medicament m = paracetamol(20);
        Lot l1 = lot(m, "L1", 30, LocalDate.of(2027, 1, 15));
        donnerStock(m, 30, l1);

        service.dispenser("ORD-2", List.of(new LigneDemande("PARA500", 15)));

        verify(publicateur).publier(new StockSeuilAtteint("PARA500", 15, 20));
    }

    @Test
    void ne_publie_rien_quand_le_stock_reste_au_dessus_du_seuil() {
        Medicament m = paracetamol(5);
        Lot l1 = lot(m, "L1", 30, LocalDate.of(2027, 1, 15));
        donnerStock(m, 30, l1);

        service.dispenser("ORD-3", List.of(new LigneDemande("PARA500", 15)));

        verifyNoInteractions(publicateur);
    }

    @Test
    void ne_republie_pas_quand_le_stock_etait_deja_sous_le_seuil() {
        Medicament m = paracetamol(20);
        Lot l1 = lot(m, "L1", 18, LocalDate.of(2027, 1, 15));
        donnerStock(m, 18, l1);

        service.dispenser("ORD-4", List.of(new LigneDemande("PARA500", 3)));

        verifyNoInteractions(publicateur);
    }

    @Test
    void refuse_un_medicament_inconnu() {
        when(medicamentRepository.findByCode("XXX")).thenReturn(Optional.empty());

        assertThrows(MedicamentInconnuException.class,
                () -> service.dispenser("ORD-5", List.of(new LigneDemande("XXX", 1))));

        verify(dispensationRepository, never()).save(any());
    }

    @Test
    void n_enregistre_rien_quand_le_stock_est_insuffisant() {
        Medicament m = paracetamol(5);
        Lot l1 = lot(m, "L1", 10, LocalDate.of(2027, 1, 15));
        donnerStock(m, 10, l1);

        assertThrows(StockInsuffisantException.class,
                () -> service.dispenser("ORD-6", List.of(new LigneDemande("PARA500", 50))));

        assertEquals(10, l1.getQuantiteRestante());
        verify(dispensationRepository, never()).save(any());
        verifyNoInteractions(publicateur);
    }
}