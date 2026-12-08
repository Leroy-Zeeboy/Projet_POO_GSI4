package com.santeconnect.pharmacie_service.controller;

import com.santeconnect.pharmacie_service.dto.LotRequest;
import com.santeconnect.pharmacie_service.dto.LotResponse;
import com.santeconnect.pharmacie_service.dto.MedicamentRequest;
import com.santeconnect.pharmacie_service.dto.MedicamentResponse;
import com.santeconnect.pharmacie_service.dto.ReponseMapper;
import com.santeconnect.pharmacie_service.dto.StockResponse;
import com.santeconnect.pharmacie_service.service.StockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/medicaments")
public class MedicamentController {

    private final StockService stockService;

    public MedicamentController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping
    public ResponseEntity<MedicamentResponse> creer(@Valid @RequestBody MedicamentRequest requete) {
        var medicament = stockService.creerMedicament(requete.code(), requete.nom(), requete.seuilMinimal());
        return ResponseEntity.status(HttpStatus.CREATED).body(ReponseMapper.medicament(medicament));
    }

    @PostMapping("/{code}/lots")
    public ResponseEntity<LotResponse> receptionner(@PathVariable String code,
                                                    @Valid @RequestBody LotRequest requete) {
        var lot = stockService.receptionnerLot(code, requete.numeroLot(), requete.quantite(),
                requete.datePeremption());
        return ResponseEntity.status(HttpStatus.CREATED).body(ReponseMapper.lot(lot));
    }

    @GetMapping("/{code}/stock")
    public StockResponse stock(@PathVariable String code) {
        return stockService.consulterStock(code);
    }
}