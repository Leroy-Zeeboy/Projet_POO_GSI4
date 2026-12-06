package com.example.etatCivilPlus.paiement.infrastructure.adapter.out.persistence;

import com.example.etatCivilPlus.paiement.domain.model.DemandeCopie;
import com.example.etatCivilPlus.paiement.application.port.out.PaiementStore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DemandeCopieRepository extends JpaRepository<DemandeCopie, Long>, PaiementStore {
    List<DemandeCopie> findByCitoyenId(String citoyenId);
    Optional<DemandeCopie> findByCallbackId(String callbackId);
}
