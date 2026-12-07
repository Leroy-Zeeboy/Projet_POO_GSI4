package fr.logecampus.momo;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Collecte (paiement de l'étudiant) et décaissement (retrait du bailleur), pour MTN et Orange.
 * La réponse est immédiate (EN_ATTENTE) ; le résultat arrive ensuite par un rappel signé.
 */
@RestController
public class OperationController {

    private static final Logger LOG = LoggerFactory.getLogger(OperationController.class);

    private static final Set<String> OPERATEURS = Set.of("mtn", "orange");

    private final ScheduledExecutorService planificateur = Executors.newScheduledThreadPool(2);
    private final RestClient client = RestClient.create();
    private final ObjectMapper json = new ObjectMapper();
    private final String secret;
    private final long delaiMs;
    private final Journal journal;

    public OperationController(
            @Value("${momo.secret}") String secret,
            @Value("${momo.delai-rappel-ms:3000}") long delaiMs,
            Journal journal) {
        this.secret = secret;
        this.delaiMs = delaiMs;
        this.journal = journal;
    }

    public record Demande(
            @NotBlank String referenceClient,
            @Min(1) long montantFcfa,
            @NotBlank @Pattern(regexp = "\\d{9,12}") String numero,
            @NotBlank String urlRappel) {
    }

    public record Reponse(String referenceOperateur, String statut) {
    }

    @PostMapping("/{operateur}/collectes")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Reponse collecter(@PathVariable String operateur, @Valid @RequestBody Demande demande) {
        return traiter(operateur, "COLLECTE", demande);
    }

    @PostMapping("/{operateur}/decaissements")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Reponse decaisser(@PathVariable String operateur, @Valid @RequestBody Demande demande) {
        return traiter(operateur, "DECAISSEMENT", demande);
    }

    @GetMapping("/{operateur}/operations")
    public List<Journal.Operation> releve(@PathVariable String operateur,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au) {
        verifierOperateur(operateur);
        return journal.releve(operateur, du, au);
    }

    private static void verifierOperateur(String operateur) {
        if (!OPERATEURS.contains(operateur)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Opérateur inconnu : " + operateur);
        }
    }

    private Reponse traiter(String operateur, String nature, Demande demande) {
        verifierOperateur(operateur);
        String reference = operateur.toUpperCase() + "-" + UUID.randomUUID();
        Scenario scenario = Scenario.pour(demande.numero());
        if (scenario != Scenario.SANS_RAPPEL) {
            planificateur.schedule(() -> rappeler(reference, nature, demande, scenario), delaiMs, TimeUnit.MILLISECONDS);
        }
        return new Reponse(reference, "EN_ATTENTE");
    }

    private void rappeler(String reference, String nature, Demande demande, Scenario scenario) {
        String statut = scenario == Scenario.SUCCES ? "CONFIRME" : "ECHEC";
        journal.ajouter(new Journal.Operation(reference.substring(0, reference.indexOf('-')).toLowerCase(), reference,
                demande.referenceClient(), nature, demande.montantFcfa(), statut, Instant.now()));
        try {
            String corps = json.writeValueAsString(Map.of(
                    "referenceOperateur", reference,
                    "referenceClient", demande.referenceClient(),
                    "nature", nature,
                    "montantFcfa", demande.montantFcfa(),
                    "statut", statut));
            client.post()
                    .uri(demande.urlRappel())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Momo-Signature", Signature.hmacSha256(secret, corps))
                    .body(corps)
                    .retrieve()
                    .toBodilessEntity();
        } catch (JsonProcessingException e) {
            LOG.error("Rappel {} impossible à sérialiser", reference, e);
        } catch (RuntimeException e) {
            LOG.warn("Rappel {} non délivré : {}", reference, e.getMessage());
        }
    }
}
