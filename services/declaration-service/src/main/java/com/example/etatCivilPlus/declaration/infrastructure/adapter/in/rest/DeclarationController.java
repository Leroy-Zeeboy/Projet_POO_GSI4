package com.example.etatCivilPlus.declaration.infrastructure.adapter.in.rest;

import com.example.etatCivilPlus.declaration.dto.DeclarationDTO;
import com.example.etatCivilPlus.declaration.dto.DeclarationRequest;
import com.example.etatCivilPlus.declaration.dto.DeclarationSyncResult;
import com.example.etatCivilPlus.declaration.application.port.in.DeclarationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/declarations")
public class DeclarationController {
    private final DeclarationService declarationService;

    public DeclarationController(DeclarationService declarationService) {
        this.declarationService = declarationService;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("declaration-service - Gestion des déclarations d'état civil");
    }

    @GetMapping
    public ResponseEntity<List<DeclarationDTO>> findAll() {
        return ResponseEntity.ok(declarationService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeclarationDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(declarationService.findById(id));
    }

    @GetMapping("/citoyen/{citoyenId}")
    public ResponseEntity<List<DeclarationDTO>> findByCitoyenId(@PathVariable String citoyenId) {
        return ResponseEntity.ok(declarationService.findByCitoyenId(citoyenId));
    }

    @PostMapping
    public ResponseEntity<DeclarationDTO> create(@Valid @RequestBody DeclarationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(declarationService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeclarationDTO> update(@PathVariable Long id,
                                                  @Valid @RequestBody DeclarationRequest request) {
        return ResponseEntity.ok(declarationService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        declarationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/instruction")
    public ResponseEntity<DeclarationDTO> instruire(@PathVariable Long id) {
        return ResponseEntity.ok(declarationService.instruire(id));
    }

    @PostMapping("/{id}/complement")
    public ResponseEntity<DeclarationDTO> demanderComplement(@PathVariable Long id,
                                                              @RequestBody(required = false) Map<String, String> body) {
        return ResponseEntity.ok(declarationService.demanderComplement(id, body == null ? null : body.get("motif")));
    }

    @PostMapping("/{id}/validation")
    public ResponseEntity<DeclarationDTO> valider(@PathVariable Long id) {
        return ResponseEntity.ok(declarationService.valider(id));
    }

    @PostMapping("/{id}/rejet")
    public ResponseEntity<DeclarationDTO> rejeter(@PathVariable Long id,
                                                   @RequestBody(required = false) Map<String, String> body) {
        return ResponseEntity.ok(declarationService.rejeter(id, body == null ? null : body.get("motif")));
    }

    @PostMapping("/sync")
    public ResponseEntity<DeclarationDTO> synchroniser(@Valid @RequestBody DeclarationRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String key) {
        DeclarationSyncResult result = declarationService.synchroniser(request, key);
        return result.created()
                ? ResponseEntity.status(HttpStatus.CREATED).body(result.declaration())
                : ResponseEntity.ok(result.declaration());
    }
}
