package com.santeconnect.pharmacie_service.repository;

import com.santeconnect.pharmacie_service.entity.Medicament;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MedicamentRepository extends JpaRepository<Medicament, Long> {

    Optional<Medicament> findByCode(String code);

    boolean existsByCode(String code);
}