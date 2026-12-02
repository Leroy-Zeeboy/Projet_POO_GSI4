package com.example.acteservice.repository;

import com.example.acteservice.model.Acte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActeRepository extends JpaRepository<Acte, Long> {
    List<Acte> findByCitoyenId(String citoyenId);
    List<Acte> findByType(String type);
    boolean existsByNumero(String numero);
}