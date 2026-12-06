package com.example.etatCivilPlus.paiement.services.interfaces;

import com.example.etatCivilPlus.paiement.dto.DemandeCopieDTO;
import com.example.etatCivilPlus.paiement.dto.DemandeCopieRequest;

import java.util.List;
import java.util.Map;

public interface PaiementService {
    List<DemandeCopieDTO> demandes();
    List<DemandeCopieDTO> demandesCitoyen(String citoyenId);
    DemandeCopieDTO creer(DemandeCopieRequest request);
    DemandeCopieDTO callback(String callbackId, Map<String, String> body);
    void marquerDocumentGenere(Long demandeId);
}
