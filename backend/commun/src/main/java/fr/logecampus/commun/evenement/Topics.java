package fr.logecampus.commun.evenement;

/** Noms des topics Kafka. Toute modification suit documentation/evenements.md. */
public final class Topics {

    public static final String BAILLEUR_VALIDE = "bailleur.valide";
    public static final String BAILLEUR_SUSPENDU = "bailleur.suspendu";
    public static final String BAILLEUR_A_CORRIGER = "bailleur.a-corriger";
    public static final String ETUDIANT_INSCRIT = "etudiant.inscrit";
    public static final String PAIEMENT_CONFIRME = "paiement.confirme";
    public static final String PAIEMENT_ECHOUE = "paiement.echoue";
    public static final String ANNONCE_PUBLIEE = "annonce.publiee";
    public static final String ANNONCE_MODIFIEE = "annonce.modifiee";
    public static final String ANNONCE_STATUT_CHANGE = "annonce.statut-change";
    public static final String VISITE_DEMANDEE = "visite.demandee";
    public static final String VISITE_DECIDEE = "visite.decidee";
    public static final String DOSSIER_DEPOSE = "dossier.depose";
    public static final String DOSSIER_DECIDE = "dossier.decide";
    public static final String CHAMBRE_RESERVEE = "chambre.reservee";
    public static final String BAIL_SIGNE = "bail.signe";
    public static final String BAIL_TERMINE = "bail.termine";
    public static final String LOYER_PAYE = "loyer.paye";
    public static final String RETRAIT_EFFECTUE = "retrait.effectue";
    public static final String PANNE_SIGNALEE = "panne.signalee";
    public static final String INCIDENT_STATUT_CHANGE = "incident.statut-change";
    public static final String CANDIDATURE_ATTRIBUEE = "candidature.attribuee";
    public static final String RESERVATION_ANNULEE = "reservation.annulee";
    public static final String PAIEMENT_REMBOURSE = "paiement.rembourse";
    public static final String LOYER_RELANCE = "loyer.relance";
    public static final String LOYER_EN_RETARD = "loyer.en-retard";
    public static final String CAUTION_RESTITUEE = "caution.restituee";
    public static final String CITE_CAUTION_RESTITUEE = "cite.caution-restituee";

    private Topics() {
    }
}
