package com.example.etatCivilPlus.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;

@FeignClient(name = "acte-service", path = "/api/actes", configuration = FeignClientConfiguration.class)
public interface ActeClient {
    @GetMapping("/{id}")
    ActeView getById(@PathVariable("id") String id);

    record ActeView(Long id, String type, String numero, LocalDate date, String citoyenId,
                    String declarationId, String numeroNational, boolean immuable,
                    String statutValidite) {}
}
