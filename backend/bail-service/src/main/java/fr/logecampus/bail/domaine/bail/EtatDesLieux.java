package fr.logecampus.bail.domaine.bail;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import fr.logecampus.commun.argent.MontantFcfa;

/** État des lieux avec photos (EF-54) ; les dégradations servent au calcul de la caution restituée (RG-12). */
public record EtatDesLieux(UUID id, UUID bailId, NatureEtatDesLieux nature, String observations,
        MontantFcfa degradations, Instant realiseLe, List<String> clesPhotos) {
}
