package com.example.etatCivilPlus.document.application.port.out;

import com.example.etatCivilPlus.document.domain.model.Document;

import java.util.List;
import java.util.Optional;

public interface DocumentStore {
    List<Document> findAll();
    Optional<Document> findById(Long id);
    List<Document> findByCitoyenId(String citoyenId);
    Document save(Document document);
    boolean existsByNumero(String numero);
    boolean existsById(Long id);
    void deleteById(Long id);
}
