package com.example.etatCivilPlus.acte.infrastructure.adapter.out.feign;

import com.example.etatCivilPlus.acte.application.port.out.ActTypeCatalog;
import com.example.etatCivilPlus.acte.application.port.out.CitoyenDirectory;
import com.example.etatCivilPlus.acte.application.port.out.DeclarationLookup;
import com.example.etatCivilPlus.clients.CitoyenClient;
import com.example.etatCivilPlus.clients.DeclarationClient;
import com.example.etatCivilPlus.clients.InterserviceCalls;
import com.example.etatCivilPlus.clients.ReferentielClient;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ActeServiceIntegrations implements CitoyenDirectory, DeclarationLookup, ActTypeCatalog {
    private final CitoyenClient citoyenClient;
    private final DeclarationClient declarationClient;
    private final ReferentielClient referentielClient;

    public ActeServiceIntegrations(CitoyenClient citoyenClient, DeclarationClient declarationClient,
                                  ReferentielClient referentielClient) {
        this.citoyenClient = citoyenClient;
        this.declarationClient = declarationClient;
        this.referentielClient = referentielClient;
    }

    @Override
    public Contact findById(String citoyenId) {
        CitoyenClient.CitoyenView view = InterserviceCalls.call(
                "citoyen-service", () -> citoyenClient.getById(citoyenId));
        return new Contact(view.id(), view.nom(), view.prenoms(), view.email(), view.telephone());
    }

    @Override
    public Declaration findById(Long declarationId) {
        DeclarationClient.DeclarationView view = InterserviceCalls.call(
                "declaration-service", () -> declarationClient.getById(declarationId));
        return new Declaration(view.statut(), view.citoyenId());
    }

    @Override
    public List<ActType> findByCategory(String category) {
        return InterserviceCalls.call("referentiel-service",
                        () -> referentielClient.findByCategorie(category)).stream()
                .map(view -> new ActType(view.code(), Boolean.TRUE.equals(view.actif())))
                .toList();
    }
}
