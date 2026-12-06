package com.example.etatCivilPlus.acte.infrastructure.adapter.out.persistence;

import com.example.etatCivilPlus.acte.domain.model.Acte;
import com.example.etatCivilPlus.acte.application.port.out.ActeStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActeRepository extends JpaRepository<Acte, Long>, ActeStore {
    List<Acte> findByCitoyenId(String citoyenId);
    List<Acte> findByType(String type);
}