package com.example.etatCivilPlus.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "declaration-service", path = "/api/declarations", configuration = FeignClientConfiguration.class)
public interface DeclarationClient {
    @GetMapping("/{id}")
    DeclarationView getById(@PathVariable("id") Long id);

    record DeclarationView(Long id, String statut, String citoyenId, String acteId) {}
}
