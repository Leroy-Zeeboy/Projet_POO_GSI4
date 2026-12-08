package cm.concourscam.paiement;

import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Applique le résultat d'un opérateur à un paiement, une seule fois. */
@Service
public class TraitementPaiement {

    private final PaiementRepository paiements;
    private final EvenementsPaiement evenements;

    public TraitementPaiement(PaiementRepository paiements, EvenementsPaiement evenements) {
        this.paiements = paiements;
        this.evenements = evenements;
    }

    @Transactional
    public Paiement appliquer(UUID paiementId, ResultatOperateur resultat, String reference, String motif) {
        Paiement p = paiements.verrouiller(paiementId)
                .orElseThrow(() -> ApiException.introuvable("Paiement introuvable."));
        if (p.getStatut().estDefinitif()) {
            return p; // déjà traité : on ne change rien, on ne republie rien
        }
        switch (resultat) {
            case SUCCES -> {
                p.confirmer(reference, OffsetDateTime.now());
                paiements.save(p);
                evenements.publierPaiementConfirme(p);
            }
            case ECHEC -> {
                p.echouer(motif != null ? motif : "REFUSE_PAR_LE_CLIENT");
                paiements.save(p);
            }
            case EN_ATTENTE -> { }
        }
        return p;
    }
}
