package com.example.etatCivilPlus.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;
import java.util.List;

@FeignClient(name = "document-service", path = "/api/documents", configuration = FeignClientConfiguration.class)
public interface DocumentClient {
    @GetMapping("/citoyen/{citoyenId}")
    List<DocumentView> findByCitoyenId(@PathVariable("citoyenId") String citoyenId);

    record DocumentView(Long id, String type, String numero, LocalDate date,
                        String citoyenId, String cheminFichier, String mimeType) {}
}
