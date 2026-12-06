package com.example.etatCivilPlus.acte.application.port.out;

import com.example.etatCivilPlus.acte.domain.model.Acte;

import java.util.List;
import java.util.Optional;

public interface ActeStore {
    List<Acte> findAll();
    Optional<Acte> findById(Long id);
    List<Acte> findByCitoyenId(String citoyenId);
    boolean existsByNumero(String numero);
    boolean existsByNumeroNational(String numeroNational);
    Acte save(Acte acte);
    Acte saveAndFlush(Acte acte);
    void delete(Acte acte);
}
