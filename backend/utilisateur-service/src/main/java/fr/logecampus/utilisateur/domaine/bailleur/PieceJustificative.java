package fr.logecampus.utilisateur.domaine.bailleur;

import java.time.Instant;
import java.util.UUID;

/** Pièce déposée dans le bucket MinIO privé « pieces », lisible par l'administrateur seul (EF-56). */
public record PieceJustificative(
        UUID id, UUID bailleurId, NaturePiece nature, String cleObjet, String typeMime, long tailleOctets, Instant deposeeLe) {
}
