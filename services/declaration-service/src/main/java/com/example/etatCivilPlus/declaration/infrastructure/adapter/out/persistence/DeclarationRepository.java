package com.example.etatCivilPlus.declaration.infrastructure.adapter.out.persistence;

import com.example.etatCivilPlus.declaration.domain.model.Declaration;
import com.example.etatCivilPlus.declaration.application.port.out.DeclarationStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeclarationRepository extends JpaRepository<Declaration, Long>, DeclarationStore {
    List<Declaration> findByCitoyenId(String citoyenId);
    List<Declaration> findByStatut(String statut);
    boolean existsByNumero(String numero);
    Optional<Declaration> findBySourceSynchro(String sourceSynchro);
}