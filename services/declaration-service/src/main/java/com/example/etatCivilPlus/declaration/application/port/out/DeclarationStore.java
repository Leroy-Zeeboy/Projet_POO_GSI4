package com.example.etatCivilPlus.declaration.application.port.out;

import com.example.etatCivilPlus.declaration.domain.model.Declaration;

import java.util.List;
import java.util.Optional;

public interface DeclarationStore {
    List<Declaration> findAll();
    Optional<Declaration> findById(Long id);
    List<Declaration> findByCitoyenId(String citoyenId);
    boolean existsByNumero(String numero);
    Optional<Declaration> findBySourceSynchro(String sourceSynchro);
    Declaration save(Declaration declaration);
    void delete(Declaration declaration);
}
