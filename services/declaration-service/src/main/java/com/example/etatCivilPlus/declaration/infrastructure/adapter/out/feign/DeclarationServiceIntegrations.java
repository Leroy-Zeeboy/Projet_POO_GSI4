package com.example.etatCivilPlus.declaration.infrastructure.adapter.out.feign;

import com.example.etatCivilPlus.clients.CitoyenClient;
import com.example.etatCivilPlus.clients.InterserviceCalls;
import com.example.etatCivilPlus.clients.ReferentielClient;
import com.example.etatCivilPlus.declaration.application.port.out.ActTypeCatalog;
import com.example.etatCivilPlus.declaration.application.port.out.CitoyenDirectory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeclarationServiceIntegrations implements CitoyenDirectory, ActTypeCatalog {
    private final CitoyenClient citoyenClient;
    private final ReferentielClient referentielClient;

    public DeclarationServiceIntegrations(CitoyenClient citoyenClient, ReferentielClient referentielClient) {
        this.citoyenClient = citoyenClient;
        this.referentielClient = referentielClient;
    }

    @Override
    public Contact findById(String citoyenId) {
        CitoyenClient.CitoyenView view = InterserviceCalls.call(
                "citoyen-service", () -> citoyenClient.getById(citoyenId));
        return new Contact(view.id(), view.nom(), view.prenoms(), view.email(), view.telephone(),
                view.dateNaissance() == null ? null : view.dateNaissance().toString(), view.lieuNaissance());
    }

    @Override
    public List<ActType> findByCategory(String category) {
        return InterserviceCalls.call("referentiel-service",
                        () -> referentielClient.findByCategorie(category)).stream()
                .map(view -> new ActType(view.code(), Boolean.TRUE.equals(view.actif())))
                .toList();
    }
}
