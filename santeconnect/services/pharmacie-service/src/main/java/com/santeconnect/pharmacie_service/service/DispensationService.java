package com.santeconnect.pharmacie_service.service;

import com.santeconnect.pharmacie_service.entity.Dispensation;
import com.santeconnect.pharmacie_service.entity.Lot;
import com.santeconnect.pharmacie_service.entity.LigneDispensation;
import com.santeconnect.pharmacie_service.entity.Medicament;
import com.santeconnect.pharmacie_service.evenement.PublicateurEvenementStock;
import com.santeconnect.pharmacie_service.evenement.StockSeuilAtteint;
import com.santeconnect.pharmacie_service.exception.MedicamentInconnuException;
import com.santeconnect.pharmacie_service.repository.DispensationRepository;
import com.santeconnect.pharmacie_service.repository.LotRepository;
import com.santeconnect.pharmacie_service.repository.MedicamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DispensationService {

    private final MedicamentRepository medicamentRepository;
    private final LotRepository lotRepository;
    private final DispensationRepository dispensationRepository;
    private final PublicateurEvenementStock publicateur;
    private final Clock horloge;
    private final SelectionLotsFefo selection = new SelectionLotsFefo();

    public DispensationService(MedicamentRepository medicamentRepository,
                               LotRepository lotRepository,
                               DispensationRepository dispensationRepository,
                               PublicateurEvenementStock publicateur,
                               Clock horloge) {
        this.medicamentRepository = medicamentRepository;
        this.lotRepository = lotRepository;
        this.dispensationRepository = dispensationRepository;
        this.publicateur = publicateur;
        this.horloge = horloge;
    }

    @Transactional
    public Dispensation dispenser(String referenceOrdonnance, List<LigneDemande> demandes) {
        if (referenceOrdonnance == null || referenceOrdonnance.isBlank()) {
            throw new IllegalArgumentException("La référence de l'ordonnance est obligatoire");
        }
        if (demandes == null || demandes.isEmpty()) {
            throw new IllegalArgumentException("Au moins une ligne est nécessaire");
        }

        LocalDate aujourdhui = LocalDate.now(horloge);
        Dispensation dispensation = new Dispensation(referenceOrdonnance, LocalDateTime.now(horloge));
        List<StockSeuilAtteint> evenements = new ArrayList<>();

        for (LigneDemande demande : demandes) {
            Medicament medicament = medicamentRepository.findByCode(demande.codeMedicament())
                    .orElseThrow(() -> new MedicamentInconnuException(demande.codeMedicament()));

            long stockAvant = lotRepository.stockDisponible(medicament.getId(), aujourdhui);
            List<Lot> lots = lotRepository.findLotsDisponiblesFefo(medicament.getId(), aujourdhui);

            List<Prelevement> prelevements =
                    selection.selectionner(lots, demande.quantite(), aujourdhui);

            for (Prelevement prelevement : prelevements) {
                Lot lot = prelevement.lot();
                lot.setQuantiteRestante(lot.getQuantiteRestante() - prelevement.quantite());
                dispensation.ajouterLigne(new LigneDispensation(lot, prelevement.quantite()));
            }

            long stockApres = stockAvant - demande.quantite();
            int seuil = medicament.getSeuilMinimal();
            if (stockAvant > seuil && stockApres <= seuil) {
                evenements.add(new StockSeuilAtteint(medicament.getCode(), stockApres, seuil));
            }
        }

        Dispensation enregistree = dispensationRepository.save(dispensation);
        evenements.forEach(publicateur::publier);
        return enregistree;
    }
}