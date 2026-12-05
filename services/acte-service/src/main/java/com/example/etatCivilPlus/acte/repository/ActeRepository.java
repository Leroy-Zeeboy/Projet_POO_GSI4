package com.example.etatCivilPlus.acte.repository;

import com.example.etatCivilPlus.acte.model.Acte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActeRepository extends JpaRepository<Acte, Long> {
    List<Acte> findByCitoyenId(String citoyenId);
    List<Acte> findByType(String type);
    boolean existsByNumero(String numero);
    boolean existsByNumeroNational(String numeroNational);
}