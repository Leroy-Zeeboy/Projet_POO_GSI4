package com.example.etatCivilPlus.citoyen.application.port.out;

import com.example.etatCivilPlus.citoyen.domain.model.Citoyen;

import java.util.List;
import java.util.Optional;

public interface CitoyenStore {
    List<Citoyen> findAll();
    Optional<Citoyen> findById(Long id);
    boolean existsById(Long id);
    boolean existsByEmail(String email);
    List<Citoyen> findByNomContainingIgnoreCase(String nom);
    Citoyen save(Citoyen citoyen);
    void deleteById(Long id);
}
