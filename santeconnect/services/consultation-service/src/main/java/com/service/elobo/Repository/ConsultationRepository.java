package com.service.elobo.Repository;

import com.service.elobo.Modele.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ConsultationRepository extends JpaRepository<Consultation, UUID> {
    // JpaRepository fournit automatiquement : save(), findById(), findAll(), deleteById()...
}
