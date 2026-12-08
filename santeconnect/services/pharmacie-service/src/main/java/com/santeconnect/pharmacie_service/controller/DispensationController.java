package com.santeconnect.pharmacie_service.controller;

import com.santeconnect.pharmacie_service.dto.DispensationRequest;
import com.santeconnect.pharmacie_service.dto.DispensationResponse;
import com.santeconnect.pharmacie_service.dto.ReponseMapper;
import com.santeconnect.pharmacie_service.service.DispensationService;
import com.santeconnect.pharmacie_service.service.LigneDemande;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dispensations")
public class DispensationController {

    private final DispensationService dispensationService;

    public DispensationController(DispensationService dispensationService) {
        this.dispensationService = dispensationService;
    }

    @PostMapping
    public ResponseEntity<DispensationResponse> dispenser(@Valid @RequestBody DispensationRequest requete) {
        List<LigneDemande> demandes = requete.lignes().stream()
                .map(l -> new LigneDemande(l.codeMedicament(), l.quantite()))
                .toList();
        var dispensation = dispensationService.dispenser(requete.referenceOrdonnance(), demandes);
        return ResponseEntity.status(HttpStatus.CREATED).body(ReponseMapper.dispensation(dispensation));
    }
}