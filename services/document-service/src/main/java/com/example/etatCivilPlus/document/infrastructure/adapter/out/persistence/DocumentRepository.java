package com.example.etatCivilPlus.document.infrastructure.adapter.out.persistence;

import com.example.etatCivilPlus.document.domain.model.*;
import com.example.etatCivilPlus.document.application.port.out.DocumentStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long>, DocumentStore {
    List<Document> findByCitoyenId(String citoyenId);
    List<Document> findByType(String type);
    boolean existsByNumero(String numero);
}