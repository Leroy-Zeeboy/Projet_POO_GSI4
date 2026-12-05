package com.example.etatCivilPlus.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;

@FeignClient(name = "citoyen-service", path = "/api/citoyens", configuration = FeignClientConfiguration.class)
public interface CitoyenClient {
    @GetMapping("/{id}")
    CitoyenView getById(@PathVariable("id") String id);

    record CitoyenView(Long id, String nom, String prenoms, LocalDate dateNaissance,
                       String lieuNaissance, String email, String telephone) {}
}
