package com.example.auditservice.repository;

import com.example.auditservice.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByEntiteAndIdEntite(String entite, String idEntite);
    List<AuditLog> findByAction(String action);
    List<AuditLog> findByUtilisateur(String utilisateur);
}