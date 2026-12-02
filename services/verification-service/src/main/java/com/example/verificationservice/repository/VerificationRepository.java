package com.example.verificationservice.repository;

import com.example.verificationservice.model.Verification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VerificationRepository extends JpaRepository<Verification, Long> {
    List<Verification> findByTypeObjetAndIdObjet(String typeObjet, String idObjet);
    List<Verification> findByResultat(String resultat);
}