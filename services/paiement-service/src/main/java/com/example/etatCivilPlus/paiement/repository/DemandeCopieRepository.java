package com.example.etatCivilPlus.paiement.repository;

import com.example.etatCivilPlus.paiement.model.DemandeCopie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DemandeCopieRepository extends JpaRepository<DemandeCopie, Long> {
    List<DemandeCopie> findByCitoyenId(String citoyenId);
    Optional<DemandeCopie> findByCallbackId(String callbackId);
}
