package fr.logecampus.utilisateur.application;

import java.util.UUID;

/** Payloads publiés par utilisateur-service (documentation/evenements.md). Aucun téléphone (RG-02). */
public final class Evenements {

    private Evenements() {
    }

    public record BailleurValide(UUID bailleurId) {
    }

    public record BailleurSuspendu(UUID bailleurId, String motif) {
    }

    public record BailleurACorriger(UUID bailleurId, String motif) {
    }

    public record EtudiantInscrit(UUID etudiantId, String recuNumero) {
    }
}
