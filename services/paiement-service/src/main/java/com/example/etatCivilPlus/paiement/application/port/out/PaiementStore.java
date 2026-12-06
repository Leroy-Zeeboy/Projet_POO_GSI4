package com.example.etatCivilPlus.paiement.application.port.out;

import com.example.etatCivilPlus.paiement.domain.model.DemandeCopie;

import java.util.List;
import java.util.Optional;

public interface PaiementStore {
    List<DemandeCopie> findAll();
    List<DemandeCopie> findByCitoyenId(String citoyenId);
    Optional<DemandeCopie> findByCallbackId(String callbackId);
    Optional<DemandeCopie> findById(Long id);
    DemandeCopie save(DemandeCopie demande);
}
