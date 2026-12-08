package cm.santeconnect.facturation.web;

import cm.santeconnect.facturation.persistence.FactureEntity;
import cm.santeconnect.facturation.persistence.FactureRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/factures")
public class FactureController {

    private final FactureRepository repository;

    public FactureController(FactureRepository repository) {
        this.repository = repository;
    }

    public record CreationFactureRequest(
            @NotNull Long patientId,
            @NotNull Long consultationId,
            @NotNull @Positive BigDecimal montantTotal
    ) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FactureEntity creer(@Valid @RequestBody CreationFactureRequest requete) {
        FactureEntity facture = new FactureEntity(
                requete.patientId(),
                requete.consultationId(),
                requete.montantTotal()
        );
        return repository.save(facture);
    }

    @GetMapping("/patient/{patientId}")
    public List<FactureEntity> listerParPatient(@PathVariable Long patientId) {
        return repository.findByPatientId(patientId);
    }
}
