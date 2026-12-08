package com.santeconnect.pharmacie_service.service;

import com.santeconnect.pharmacie_service.entity.Lot;
import com.santeconnect.pharmacie_service.entity.Medicament;
import com.santeconnect.pharmacie_service.exception.StockInsuffisantException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SelectionLotsFefoTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 1);

    private final Medicament paracetamol = new Medicament("PARA500", "Paracétamol 500 mg", 20);
    private final SelectionLotsFefo selection = new SelectionLotsFefo();

    private Lot lot(String numero, int quantite, LocalDate peremption) {
        return new Lot(paracetamol, numero, quantite, peremption, LocalDate.of(2026, 11, 1));
    }

    @Test
    void preleve_dans_un_lot_valide() {
        Lot l1 = lot("L1", 10, LocalDate.of(2027, 1, 15));

        List<Prelevement> resultat = selection.selectionner(List.of(l1), 5, AUJOURDHUI);

        assertEquals(1, resultat.size());
        assertSame(l1, resultat.get(0).lot());
        assertEquals(5, resultat.get(0).quantite());
    }

    @Test
    void ignore_un_lot_perime() {
        Lot perime = lot("L0", 8, LocalDate.of(2026, 11, 30));
        Lot valide = lot("L1", 10, LocalDate.of(2027, 1, 15));

        List<Prelevement> resultat = selection.selectionner(List.of(perime, valide), 5, AUJOURDHUI);

        assertEquals(1, resultat.size());
        assertSame(valide, resultat.get(0).lot());
    }

    @Test
    void preleve_d_abord_le_lot_qui_expire_le_plus_tot() {
        Lot tard = lot("L2", 20, LocalDate.of(2027, 3, 10));
        Lot tot = lot("L1", 10, LocalDate.of(2027, 1, 15));

        List<Prelevement> resultat = selection.selectionner(List.of(tard, tot), 5, AUJOURDHUI);

        assertEquals(1, resultat.size());
        assertSame(tot, resultat.get(0).lot());
    }

    @Test
    void complete_avec_le_lot_suivant_quand_le_premier_ne_suffit_pas() {
        Lot tot = lot("L1", 10, LocalDate.of(2027, 1, 15));
        Lot tard = lot("L2", 20, LocalDate.of(2027, 3, 10));

        List<Prelevement> resultat = selection.selectionner(List.of(tard, tot), 15, AUJOURDHUI);

        assertEquals(2, resultat.size());
        assertSame(tot, resultat.get(0).lot());
        assertEquals(10, resultat.get(0).quantite());
        assertSame(tard, resultat.get(1).lot());
        assertEquals(5, resultat.get(1).quantite());
    }

    @Test
    void refuse_quand_le_stock_valide_est_insuffisant() {
        Lot l1 = lot("L1", 10, LocalDate.of(2027, 1, 15));

        assertThrows(StockInsuffisantException.class,
                () -> selection.selectionner(List.of(l1), 11, AUJOURDHUI));
    }

    @Test
    void n_utilise_jamais_un_lot_perime_meme_s_il_est_seul() {
        Lot perime = lot("L0", 100, LocalDate.of(2026, 11, 30));

        assertThrows(StockInsuffisantException.class,
                () -> selection.selectionner(List.of(perime), 1, AUJOURDHUI));
    }

    @Test
    void refuse_une_quantite_nulle() {
        Lot l1 = lot("L1", 10, LocalDate.of(2027, 1, 15));

        assertThrows(IllegalArgumentException.class,
                () -> selection.selectionner(List.of(l1), 0, AUJOURDHUI));
    }
}