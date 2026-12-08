package fr.logecampus.paiement.application;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.paiement.domaine.TypePaiement;
import fr.logecampus.paiement.infrastructure.persistance.QuittanceRepository;
import fr.logecampus.paiement.infrastructure.persistance.QuittanceRepository.Quittance;

/** Quittances et reçus numérotés (EF-03, EF-37). */
@Service
public class ServiceQuittances {

    private final QuittanceRepository quittances;

    public ServiceQuittances(QuittanceRepository quittances) {
        this.quittances = quittances;
    }

    @Transactional(readOnly = true)
    public Page<Quittance> lister(UUID etudiantId, TypePaiement type, int page, int taille) {
        return new Page<>(quittances.lister(etudiantId, type, page, taille), page, taille,
                quittances.compter(etudiantId, type));
    }

    @Transactional(readOnly = true)
    public Quittance lire(UUID etudiantId, String numero) {
        Quittance q = quittances.lire(numero).orElseThrow(() -> new IntrouvableException("Quittance introuvable."));
        if (!q.etudiantId().equals(etudiantId)) {
            throw new AccesInterditException("Cette quittance n'est pas la vôtre.");
        }
        return q;
    }
}
