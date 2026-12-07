package fr.logecampus.paiement.infrastructure.operateur;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.paiement.domaine.Operateur;
import fr.logecampus.paiement.domaine.OperateurIndisponibleException;
import fr.logecampus.paiement.domaine.OperateurMobileMoney;

/** Appel HTTP des opérateurs, au format du simulateur (infrastructure/momo-simulateur). */
@Component
public class OperateurMobileMoneyHttp implements OperateurMobileMoney {

    private final RestClient client;
    private final ProprietesMomo proprietes;

    public OperateurMobileMoneyHttp(RestClient.Builder builder, ProprietesMomo proprietes) {
        this.client = builder.baseUrl(proprietes.url()).build();
        this.proprietes = proprietes;
    }

    @Override
    public void collecter(Operateur operateur, String referenceClient, MontantFcfa montant, String numero) {
        envoyer(operateur, "collectes", referenceClient, montant, numero);
    }

    @Override
    public void decaisser(Operateur operateur, String referenceClient, MontantFcfa montant, String numero) {
        envoyer(operateur, "decaissements", referenceClient, montant, numero);
    }

    private void envoyer(Operateur operateur, String operation, String referenceClient, MontantFcfa montant,
            String numero) {
        try {
            client.post()
                    .uri("/{operateur}/{operation}", operateur.chemin(), operation)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "referenceClient", referenceClient,
                            "montantFcfa", montant.valeur(),
                            "numero", numero,
                            "urlRappel", proprietes.urlRappel() + "/" + operateur.chemin()))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            // Le numéro n'apparaît jamais dans le message (RG-02).
            throw new OperateurIndisponibleException("L'opérateur " + operateur + " n'a pas accepté la demande.", e);
        }
    }

    @Override
    public List<OperationReleve> releve(Operateur operateur, LocalDate du, LocalDate au) {
        try {
            List<OperationDto> operations = client.get()
                    .uri(u -> u.path("/{operateur}/operations").queryParam("du", du).queryParam("au", au)
                            .build(operateur.chemin()))
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<OperationDto>>() { });
            return operations == null ? List.of() : operations.stream()
                    .map(o -> new OperationReleve(o.referenceOperateur(), o.referenceClient(), o.nature(),
                            MontantFcfa.de(o.montantFcfa()), o.statut(), o.le()))
                    .toList();
        } catch (RestClientException e) {
            throw new OperateurIndisponibleException("Relevé de l'opérateur " + operateur + " indisponible.", e);
        }
    }

    record OperationDto(String referenceOperateur, String referenceClient, String nature, long montantFcfa,
            String statut, Instant le) {
    }
}
