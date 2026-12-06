package com.example.etatCivilPlus.citoyen.infrastructure.adapter.out.persistence;

import com.example.etatCivilPlus.citoyen.domain.model.CitoyenEtatCivilProjection;
import com.example.etatCivilPlus.citoyen.application.port.out.CitoyenProjectionStore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CitoyenEtatCivilProjectionRepository
        extends JpaRepository<CitoyenEtatCivilProjection, String>, CitoyenProjectionStore {}
