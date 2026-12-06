package com.example.etatCivilPlus.citoyen.infrastructure.adapter.out.persistence;

import com.example.etatCivilPlus.citoyen.domain.model.Citoyen;
import com.example.etatCivilPlus.citoyen.application.port.out.CitoyenStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CitoyenRepository extends JpaRepository<Citoyen, Long>, CitoyenStore {
    List<Citoyen> findByNomContainingIgnoreCase(String nom);
    List<Citoyen> findByNationalite(String nationalite);
    boolean existsByEmail(String email);
}