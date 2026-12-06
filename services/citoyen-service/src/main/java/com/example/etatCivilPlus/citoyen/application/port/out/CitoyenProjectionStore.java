package com.example.etatCivilPlus.citoyen.application.port.out;

import com.example.etatCivilPlus.citoyen.domain.model.CitoyenEtatCivilProjection;

import java.util.List;
import java.util.Optional;

public interface CitoyenProjectionStore {
    Optional<CitoyenEtatCivilProjection> findById(String projectionKey);
    List<CitoyenEtatCivilProjection> findByCitoyenIdOrderByOccurredAtDesc(String citoyenId);
    CitoyenEtatCivilProjection save(CitoyenEtatCivilProjection projection);
}
