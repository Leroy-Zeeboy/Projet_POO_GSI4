package com.santeconnect.pharmacie_service.service;

import com.santeconnect.pharmacie_service.dto.StockResponse;
import com.santeconnect.pharmacie_service.entity.Lot;
import com.santeconnect.pharmacie_service.entity.Medicament;
import com.santeconnect.pharmacie_service.exception.LotIncoherentException;
import com.santeconnect.pharmacie_service.exception.LotPerimeException;
import com.santeconnect.pharmacie_service.exception.MedicamentDejaExistantException;
import com.santeconnect.pharmacie_service.exception.MedicamentInconnuException;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 1);

    @Mock private MedicamentRepository medicamentRepository;
    @Mock private LotRepository lotRepository;

    private StockService service;

    @BeforeEach
    void preparer() {
        Clock horloge = Clock.fixed(Instant.parse("2026-12-01T00:00:00Z"), ZoneOffset.UTC);
        service = new StockService(medicamentRepository, lotRepository, horloge);
    }

    private Medicament paracetamol() {
        Medicament m = new Medicament("PARA500", "Paracétamol 500 mg", 20);
        ReflectionTestUtils.setField(m, "id", 1L);
        return m;
    }

    @Test
    void cree_un_medicament() {
        when(medicamentRepository.existsByCode("PARA500")).thenReturn(false);
        when(medicamentRepository.save(any(Medicament.class))).thenAnswer(i -> i.getArgument(0));

        Medicament cree = service.creerMedicament("PARA500", "Paracétamol 500 mg", 20);

        assertEquals("PARA500", cree.getCode());
        assertEquals(20, cree.getSeuilMinimal());
    }

    @Test
    void refuse_un_medicament_deja_existant() {
        when(medicamentRepository.existsByCode("PARA500")).thenReturn(true);

        assertThrows(MedicamentDejaExistantException.class,
                () -> service.creerMedicament("PARA500", "Paracétamol 500 mg", 20));

        verify(medicamentRepository, never()).save(any());
    }

    @Test
    void receptionne_un_nouveau_lot_avec_la_date_du_jour() {
        when(medicamentRepository.findByCode("PARA500")).thenReturn(Optional.of(paracetamol()));
        when(lotRepository.findByMedicamentIdAndNumeroLot(1L, "L1")).thenReturn(Optional.empty());
        when(lotRepository.save(any(Lot.class))).thenAnswer(i -> i.getArgument(0));

        Lot lot = service.receptionnerLot("PARA500", "L1", 40, LocalDate.of(2027, 5, 31));

        assertEquals("L1", lot.getNumeroLot());
        assertEquals(40, lot.getQuantiteRestante());
        assertEquals(AUJOURDHUI, lot.getDateReception());
    }

    @Test
    void refuse_un_lot_deja_perime() {
        when(medicamentRepository.findByCode("PARA500")).thenReturn(Optional.of(paracetamol()));

        assertThrows(LotPerimeException.class,
                () -> service.receptionnerLot("PARA500", "L0", 10, LocalDate.of(2026, 11, 30)));

        verify(lotRepository, never()).save(any());
    }

    @Test
    void accepte_un_lot_qui_expire_aujourd_hui() {
        when(medicamentRepository.findByCode("PARA500")).thenReturn(Optional.of(paracetamol()));
        when(lotRepository.findByMedicamentIdAndNumeroLot(1L, "L9")).thenReturn(Optional.empty());
        when(lotRepository.save(any(Lot.class))).thenAnswer(i -> i.getArgument(0));

        Lot lot = service.receptionnerLot("PARA500", "L9", 10, AUJOURDHUI);

        assertEquals(AUJOURDHUI, lot.getDatePeremption());
    }

    @Test
    void additionne_la_quantite_d_un_lot_deja_connu() {
        Medicament m = paracetamol();
        Lot existant = new Lot(m, "L1", 10, LocalDate.of(2027, 5, 31), LocalDate.of(2026, 11, 1));
        when(medicamentRepository.findByCode("PARA500")).thenReturn(Optional.of(m));
        when(lotRepository.findByMedicamentIdAndNumeroLot(1L, "L1")).thenReturn(Optional.of(existant));
        when(lotRepository.save(any(Lot.class))).thenAnswer(i -> i.getArgument(0));

        Lot resultat = service.receptionnerLot("PARA500", "L1", 5, LocalDate.of(2027, 5, 31));

        assertEquals(15, resultat.getQuantiteRestante());
    }

    @Test
    void refuse_un_lot_connu_avec_une_autre_date_de_peremption() {
        Medicament m = paracetamol();
        Lot existant = new Lot(m, "L1", 10, LocalDate.of(2027, 5, 31), LocalDate.of(2026, 11, 1));
        when(medicamentRepository.findByCode("PARA500")).thenReturn(Optional.of(m));
        when(lotRepository.findByMedicamentIdAndNumeroLot(1L, "L1")).thenReturn(Optional.of(existant));

        assertThrows(LotIncoherentException.class,
                () -> service.receptionnerLot("PARA500", "L1", 5, LocalDate.of(2027, 6, 30)));

        assertEquals(10, existant.getQuantiteRestante());
    }

    @Test
    void refuse_un_medicament_inconnu_a_la_reception() {
        when(medicamentRepository.findByCode("XXX")).thenReturn(Optional.empty());

        assertThrows(MedicamentInconnuException.class,
                () -> service.receptionnerLot("XXX", "L1", 5, LocalDate.of(2027, 6, 30)));
    }

    @Test
    void consulte_le_stock_d_un_medicament() {
        Medicament m = paracetamol();
        Lot tot = new Lot(m, "L1", 10, LocalDate.of(2027, 1, 15), LocalDate.of(2026, 11, 1));
        Lot tard = new Lot(m, "L2", 20, LocalDate.of(2027, 3, 10), LocalDate.of(2026, 11, 1));
        when(medicamentRepository.findByCode("PARA500")).thenReturn(Optional.of(m));
        when(lotRepository.stockDisponible(1L, AUJOURDHUI)).thenReturn(30L);
        when(lotRepository.findLotsDisponiblesFefo(1L, AUJOURDHUI)).thenReturn(List.of(tot, tard));

        StockResponse stock = service.consulterStock("PARA500");

        assertEquals("PARA500", stock.codeMedicament());
        assertEquals(30, stock.stockDisponible());
        assertEquals(20, stock.seuilMinimal());
        assertEquals(2, stock.lots().size());
        assertEquals("L1", stock.lots().get(0).numeroLot());
    }

    @Test
    void refuse_la_consultation_d_un_medicament_inconnu() {
        when(medicamentRepository.findByCode("XXX")).thenReturn(Optional.empty());

        assertThrows(MedicamentInconnuException.class, () -> service.consulterStock("XXX"));
    }
}