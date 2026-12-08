package com.santeconnect.pharmacie_service.dto;

import com.santeconnect.pharmacie_service.entity.Dispensation;
import com.santeconnect.pharmacie_service.entity.Lot;
import com.santeconnect.pharmacie_service.entity.Medicament;

import java.util.List;

public final class ReponseMapper {

    private ReponseMapper() { }

    public static MedicamentResponse medicament(Medicament m) {
        return new MedicamentResponse(m.getId(), m.getCode(), m.getNom(), m.getSeuilMinimal());
    }

    public static LotResponse lot(Lot l) {
        return new LotResponse(l.getId(), l.getNumeroLot(), l.getQuantiteRestante(),
                l.getDatePeremption(), l.getDateReception());
    }

    public static DispensationResponse dispensation(Dispensation d) {
        List<LigneDispensationResponse> lignes = d.getLignes().stream()
                .map(l -> new LigneDispensationResponse(
                        l.getLot().getMedicament().getCode(),
                        l.getLot().getNumeroLot(),
                        l.getQuantite()))
                .toList();
        return new DispensationResponse(d.getId(), d.getReferenceOrdonnance(),
                d.getDateDispensation(), lignes);
    }
}