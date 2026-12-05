package com.example.etatCivilPlus.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "referentiel-service", path = "/api/referentiels", configuration = FeignClientConfiguration.class)
public interface ReferentielClient {
    @GetMapping("/categorie/{categorie}")
    List<ReferentielView> findByCategorie(@PathVariable("categorie") String categorie);

    record ReferentielView(String code, String libelle, String categorie, Boolean actif) {}
}
