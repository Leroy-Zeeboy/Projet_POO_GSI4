package com.example.paiementservice.repository;

import com.example.paiementservice.model.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    List<Paiement> findByCitoyenId(String citoyenId);
    List<Paiement> findByStatut(String statut);
    boolean existsByReference(String reference);
}