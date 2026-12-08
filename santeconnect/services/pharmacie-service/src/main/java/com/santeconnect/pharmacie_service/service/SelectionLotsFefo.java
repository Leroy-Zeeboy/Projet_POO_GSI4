package com.santeconnect.pharmacie_service.service;

import com.santeconnect.pharmacie_service.entity.Lot;
import com.santeconnect.pharmacie_service.exception.StockInsuffisantException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SelectionLotsFefo {

    public List<Prelevement> selectionner(List<Lot> lots, int quantiteDemandee, LocalDate aujourdhui) {
        if (quantiteDemandee <= 0) {
            throw new IllegalArgumentException("La quantité demandée doit être positive");
        }

        List<Lot> disponibles = lots.stream()
                .filter(lot -> lot.getQuantiteRestante() > 0)
                .filter(lot -> !lot.getDatePeremption().isBefore(aujourdhui))
                .sorted(Comparator.comparing(Lot::getDatePeremption)
                        .thenComparing(Lot::getDateReception))
                .toList();

        List<Prelevement> prelevements = new ArrayList<>();
        int restant = quantiteDemandee;

        for (Lot lot : disponibles) {
            if (restant == 0) {
                break;
            }
            int aPrelever = Math.min(restant, lot.getQuantiteRestante());
            prelevements.add(new Prelevement(lot, aPrelever));
            restant -= aPrelever;
        }

        if (restant > 0) {
            throw new StockInsuffisantException(quantiteDemandee, quantiteDemandee - restant);
        }
        return prelevements;
    }
}