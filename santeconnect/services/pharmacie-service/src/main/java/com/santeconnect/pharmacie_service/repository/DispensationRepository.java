package com.santeconnect.pharmacie_service.repository;

import com.santeconnect.pharmacie_service.entity.Dispensation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DispensationRepository extends JpaRepository<Dispensation, Long> {
}