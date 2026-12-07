package fr.logecampus.cite.application;

import java.util.UUID;

import fr.logecampus.commun.argent.MontantFcfa;

/** Fait publié après signature de l'état des lieux de sortie (EF-54) ; diffusé en cite.caution-restituee. */
public record CautionCiteRestituee(UUID etatDesLieuxId, UUID candidatureId, String etudiantId, String chambre,
        MontantFcfa caution, MontantFcfa restituee) {
}
