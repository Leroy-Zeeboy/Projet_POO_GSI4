package com.example.etatCivilPlus.declaration.repository;

import com.example.etatCivilPlus.declaration.model.Declaration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeclarationRepository extends JpaRepository<Declaration, Long> {
    List<Declaration> findByCitoyenId(String citoyenId);
    List<Declaration> findByStatut(String statut);
    boolean existsByNumero(String numero);
    Optional<Declaration> findBySourceSynchro(String sourceSynchro);
}