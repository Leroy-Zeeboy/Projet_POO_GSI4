package com.santeconnect.pharmacie_service.service;

import com.santeconnect.pharmacie_service.dto.LotResponse;
import com.santeconnect.pharmacie_service.dto.ReponseMapper;
import com.santeconnect.pharmacie_service.dto.StockResponse;
import com.santeconnect.pharmacie_service.entity.Lot;
import com.santeconnect.pharmacie_service.entity.Medicament;
import com.santeconnect.pharmacie_service.exception.LotIncoherentException;
import com.santeconnect.pharmacie_service.exception.LotPerimeException;
import com.santeconnect.pharmacie_service.exception.MedicamentDejaExistantException;
import com.santeconnect.pharmacie_service.exception.MedicamentInconnuException;
import com.santeconnect.pharmacie_service.repository.LotRepository;
import com.santeconnect.pharmacie_service.repository.MedicamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class StockService {

    private final MedicamentRepository medicamentRepository;
    private final LotRepository lotRepository;
    private final Clock horloge;

    public StockService(MedicamentRepository medicamentRepository,
                        LotRepository lotRepository,
                        Clock horloge) {
        this.medicamentRepository = medicamentRepository;
        this.lotRepository = lotRepository;
        this.horloge = horloge;
    }

    @Transactional
    public Medicament creerMedicament(String code, String nom, int seuilMinimal) {
        if (medicamentRepository.existsByCode(code)) {
            throw new MedicamentDejaExistantException(code);
        }
        return medicamentRepository.save(new Medicament(code, nom, seuilMinimal));
    }

    @Transactional
    public Lot receptionnerLot(String codeMedicament, String numeroLot, int quantite,
                               LocalDate datePeremption) {
        Medicament medicament = trouver(codeMedicament);
        LocalDate aujourdhui = LocalDate.now(horloge);

        if (datePeremption.isBefore(aujourdhui)) {
            throw new LotPerimeException(numeroLot, datePeremption);
        }

        Optional<Lot> connu = lotRepository.findByMedicamentIdAndNumeroLot(medicament.getId(), numeroLot);
        if (connu.isPresent()) {
            Lot lot = connu.get();
            if (!lot.getDatePeremption().equals(datePeremption)) {
                throw new LotIncoherentException(numeroLot, lot.getDatePeremption(), datePeremption);
            }
            lot.setQuantiteRestante(lot.getQuantiteRestante() + quantite);
            return lotRepository.save(lot);
        }
        return lotRepository.save(new Lot(medicament, numeroLot, quantite, datePeremption, aujourdhui));
    }

    @Transactional(readOnly = true)
    public StockResponse consulterStock(String codeMedicament) {
        Medicament medicament = trouver(codeMedicament);
        LocalDate aujourdhui = LocalDate.now(horloge);

        long total = lotRepository.stockDisponible(medicament.getId(), aujourdhui);
        List<LotResponse> lots = lotRepository
                .findLotsDisponiblesFefo(medicament.getId(), aujourdhui).stream()
                .map(ReponseMapper::lot)
                .toList();

        return new StockResponse(medicament.getCode(), medicament.getNom(), total,
                medicament.getSeuilMinimal(), lots);
    }

    private Medicament trouver(String code) {
        return medicamentRepository.findByCode(code)
                .orElseThrow(() -> new MedicamentInconnuException(code));
    }
}