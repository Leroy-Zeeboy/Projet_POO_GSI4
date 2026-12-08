package com.service.elobo.Controller;

import com.service.elobo.Modele.Consultation;
import com.service.elobo.Service.ConsultationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @PostMapping
    public ResponseEntity<Consultation> creer(@Valid @RequestBody CreerConsultationRequest request) {
        Consultation creee = consultationService.planifier(
                request.patientId(),
                request.medecinId(),
                request.dateHeure(),
                request.motif()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(creee);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Consultation> obtenirParId(@PathVariable UUID id) {
        return ResponseEntity.ok(consultationService.obtenirParId(id));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> gererErreurMetier(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("erreur", ex.getMessage()));
    }
}
