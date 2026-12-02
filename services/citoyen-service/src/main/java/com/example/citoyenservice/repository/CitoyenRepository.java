package com.example.citoyenservice.repository;

import com.example.citoyenservice.model.Citoyen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CitoyenRepository extends JpaRepository<Citoyen, Long> {
    List<Citoyen> findByNomContainingIgnoreCase(String nom);
    List<Citoyen> findByNationalite(String nationalite);
    boolean existsByEmail(String email);
}