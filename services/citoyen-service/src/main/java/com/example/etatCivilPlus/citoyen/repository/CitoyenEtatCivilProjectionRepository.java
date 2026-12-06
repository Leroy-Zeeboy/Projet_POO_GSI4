package com.example.etatCivilPlus.citoyen.repository;

import com.example.etatCivilPlus.citoyen.model.CitoyenEtatCivilProjection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CitoyenEtatCivilProjectionRepository
        extends JpaRepository<CitoyenEtatCivilProjection, String> {
    List<CitoyenEtatCivilProjection> findByCitoyenIdOrderByOccurredAtDesc(String citoyenId);
}
