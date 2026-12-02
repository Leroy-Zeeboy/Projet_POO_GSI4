package cm.voyagecam.agence.infrastructure.web;

import cm.voyagecam.agence.application.AgenceApplicationService;
import cm.voyagecam.agence.domain.model.*;
import cm.voyagecam.agence.infrastructure.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class AgenceController {

    private final AgenceApplicationService service;

    public AgenceController(AgenceApplicationService service) {
        this.service = service;
    }

    @PostMapping("/agences")
    public ResponseEntity<Agence> creerAgence(@Valid @RequestBody CreerAgenceRequest req) {
        Agence a = service.creerAgence(req.nom(), req.ville(), req.telephone());
        return ResponseEntity.created(URI.create("/api/v1/agences/" + a.id())).body(a);
    }

    @GetMapping("/agences")
    public List<Agence> listerAgences() {
        return service.listerAgences();
    }

    @PostMapping("/lignes")
    public ResponseEntity<Ligne> creerLigne(@Valid @RequestBody CreerLigneRequest req) {
        Ligne l = service.creerLigne(req.agenceId(), req.villeDepart(), req.villeArrivee(),
                req.prixClassique(), req.prixVip(), req.reductionEnfantPourcent());
        return ResponseEntity.created(URI.create("/api/v1/lignes/" + l.id())).body(l);
    }

    @GetMapping("/lignes/{ligneId}/tarifs")
    public TarifCalculeResponse calculerTarif(
            @PathVariable UUID ligneId,
            @RequestParam ClasseBus classe,
            @RequestParam CategoriePassager categorie) {
        MontantFCFA montant = service.calculerTarif(ligneId, classe, categorie);
        return new TarifCalculeResponse(ligneId, classe, categorie, montant.valeur());
    }
}
