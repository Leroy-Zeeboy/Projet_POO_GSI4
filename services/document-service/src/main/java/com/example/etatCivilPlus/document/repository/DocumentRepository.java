package com.example.etatCivilPlus.document.repository;

import com.example.etatCivilPlus.document.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByCitoyenId(String citoyenId);
    List<Document> findByType(String type);
    boolean existsByNumero(String numero);
}