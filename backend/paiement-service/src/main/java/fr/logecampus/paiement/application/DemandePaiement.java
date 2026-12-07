package fr.logecampus.paiement.application;

import java.util.UUID;

import fr.logecampus.paiement.domaine.Operateur;
import fr.logecampus.paiement.domaine.PeriodeLoyer;
import fr.logecampus.paiement.domaine.TypePaiement;

/** Demande de paiement validée par l'API ; aucun montant : le serveur le calcule. */
public record DemandePaiement(TypePaiement type, Operateur operateur, String numeroPayeur, String nomComplet,
        UUID logementId, UUID bailId, PeriodeLoyer periode) {
}
