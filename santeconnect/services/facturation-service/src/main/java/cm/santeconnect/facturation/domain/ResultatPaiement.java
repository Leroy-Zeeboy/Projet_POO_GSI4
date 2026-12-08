package cm.santeconnect.facturation.domain;

public record ResultatPaiement(StatutPaiement statut, String reference, String message) {}
