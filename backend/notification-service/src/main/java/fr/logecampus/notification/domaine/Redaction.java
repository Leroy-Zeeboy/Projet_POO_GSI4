package fr.logecampus.notification.domaine;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Traduit un événement métier (documentation/evenements.md) en notifications rédigées (EF-47, EF-62).
 * Le destinataire est lu dans le payload (etudiantId, bailleurId) ; si le payload ne le porte pas,
 * aucune notification n'est rédigée plutôt que d'en deviner un.
 * Textes courts, en français, sans aucune coordonnée (RG-02).
 */
public final class Redaction {

    private static final ZoneId DOUALA = ZoneId.of("Africa/Douala");
    private static final DateTimeFormatter FORMAT_JOUR = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH);
    private static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("d MMMM yyyy 'à' HH'h'mm", Locale.FRENCH).withZone(DOUALA);

    private Redaction() {
    }

    public static List<NotificationARediger> rediger(String topic, Map<String, Object> payload) {
        Champs p = new Champs(payload == null ? Map.of() : payload);
        List<NotificationARediger> sortie = new ArrayList<>();
        switch (topic) {
            case "bailleur.valide" -> p.bailleur(sortie, TypeNotification.COMPTE, "Compte validé",
                    "Votre compte bailleur est validé. Vous pouvez publier vos logements.");
            case "bailleur.suspendu" -> p.bailleur(sortie, TypeNotification.COMPTE, "Compte suspendu",
                    "Votre compte bailleur est suspendu" + p.suffixe("motif", ". Motif : ") + ".");
            case "bailleur.a-corriger" -> p.bailleur(sortie, TypeNotification.COMPTE, "Compte à corriger",
                    "Votre dossier bailleur est à corriger" + p.suffixe("motif", ". Motif : ")
                            + ". Corrigez-le puis soumettez-le à nouveau.");
            case "etudiant.inscrit" -> p.etudiant(sortie, TypeNotification.INSCRIPTION, "Inscription confirmée",
                    "Votre inscription est confirmée" + p.suffixe("recuNumero", ". Reçu n° ")
                            + ". Les fiches complètes des logements sont débloquées.");
            case "paiement.confirme" -> p.etudiant(sortie, TypeNotification.PAIEMENT, "Paiement confirmé",
                    "Votre paiement" + libellePaiement(p.texte("type")) + p.montant(" de ") + " est confirmé.");
            case "paiement.echoue" -> p.etudiant(sortie, TypeNotification.PAIEMENT, "Paiement en échec",
                    "Votre paiement" + libellePaiement(p.texte("type")) + " a échoué. Aucun montant n'a été débité."
                            + " Vous pouvez réessayer.");
            case "visite.demandee" -> p.bailleur(sortie, TypeNotification.VISITE, "Nouvelle demande de visite",
                    "Une visite est demandée" + p.suffixe("date", " pour le ") + ". Répondez depuis vos visites.");
            case "visite.decidee" -> p.etudiant(sortie, TypeNotification.VISITE, "Visite " + decisionVisite(p),
                    "Votre demande de visite est " + decisionVisite(p) + ".");
            case "dossier.depose" -> p.bailleur(sortie, TypeNotification.DOSSIER, "Nouveau dossier reçu",
                    "Un étudiant a déposé un dossier de location. Consultez vos dossiers reçus.");
            case "dossier.decide" -> p.etudiant(sortie, TypeNotification.DOSSIER, "Décision sur votre dossier",
                    "ACCEPTE".equals(p.texte("decision"))
                            ? "Votre dossier est accepté. Vous pouvez réserver en payant la caution."
                            : "Votre dossier n'a pas été retenu.");
            case "chambre.reservee" -> p.etudiant(sortie, TypeNotification.RESERVATION, "Chambre réservée",
                    "Votre réservation est confirmée. Le bail vous sera envoyé pour signature.");
            case "bail.signe" -> {
                p.etudiant(sortie, TypeNotification.BAIL, "Bail signé", "Votre bail est signé et actif.");
                p.bailleur(sortie, TypeNotification.BAIL, "Bail signé", "Le bail de votre logement est signé.");
            }
            case "loyer.paye" -> p.etudiant(sortie, TypeNotification.LOYER, "Loyer payé",
                    "Votre loyer" + p.suffixe("periode", " de ") + " est payé"
                            + p.suffixe("quittanceNumero", ". Quittance n° ") + ".");
            case "reservation.annulee" -> p.etudiant(sortie, TypeNotification.RESERVATION, "Réservation annulée",
                    annulationReservation(p.texte("motif")));
            case "paiement.rembourse" -> p.etudiant(sortie, TypeNotification.PAIEMENT, "Caution remboursée",
                    "Votre caution" + p.montant(" de ") + " est remboursée sur votre numéro Mobile Money.");
            case "loyer.relance" -> p.etudiant(sortie, TypeNotification.LOYER, "Rappel de loyer",
                    "Votre loyer" + p.suffixe("mois", " de ") + " est à payer"
                            + jourLimite(p.texte("dateEcheance")) + p.montant(" : ") + ".");
            case "loyer.en-retard" -> p.etudiant(sortie, TypeNotification.LOYER, "Loyer en retard",
                    "Votre loyer" + p.suffixe("mois", " de ") + " est en retard. Payez-le depuis vos paiements.");
            case "caution.restituee" -> {
                String texte = "Le décompte de la caution est établi : "
                        + p.montantDe("montantRestitueFcfa") + " restitués au locataire.";
                p.etudiant(sortie, TypeNotification.BAIL, "Caution restituée", texte);
                p.bailleur(sortie, TypeNotification.BAIL, "Caution restituée", texte);
            }
            case "cite.caution-restituee" -> p.etudiant(sortie, TypeNotification.CITE, "Caution de cité restituée",
                    "Votre caution de cité est restituée : " + p.montantDe("montantRestitueFcfa") + ".");
            case "retrait.effectue" -> p.bailleur(sortie, TypeNotification.RETRAIT, "Retrait effectué",
                    "Votre retrait" + p.montant(" de ") + " a été envoyé sur votre numéro Mobile Money enregistré.");
            case "panne.signalee" -> p.bailleur(sortie, TypeNotification.INCIDENT, "Nouvel incident",
                    "Un locataire a signalé un incident" + libelleIncident(p.texte("type")) + ".");
            case "incident.statut-change" -> incident(p, sortie);
            case "candidature.attribuee" -> p.etudiant(sortie, TypeNotification.CITE, "Chambre attribuée",
                    "Une chambre vous est attribuée" + p.suffixe("chambre", " : ")
                            + dateLimite(p.texte("dateLimiteAcceptation")) + ".");
            default -> {
                // Topic sans notification prévue : rien à envoyer.
            }
        }
        return sortie;
    }

    /** EF-24 : nouvelle annonce correspondant à une alerte de l'étudiant (aucune coordonnée, RG-02). */
    public static NotificationARediger alerte(String etudiantId, Map<String, Object> annonce) {
        Champs p = new Champs(annonce);
        return new NotificationARediger(etudiantId, TypeNotification.ALERTE, "Nouvelle annonce",
                "Nouvelle annonce" + p.suffixe("titre", " : ") + p.montant(", ", "loyerMensuelFcfa", " / mois")
                        + ". Consultez-la dans le catalogue.");
    }

    private static void incident(Champs p, List<NotificationARediger> sortie) {
        String statut = p.texte("statut");
        String texte = switch (statut == null ? "" : statut) {
            case "RECU" -> "Votre incident est reçu.";
            case "PLANIFIE" -> "Une intervention est planifiée pour votre incident.";
            case "RESOLU" -> "Votre incident est marqué résolu. Confirmez la résolution ou rouvrez l'incident.";
            case "CONFIRME" -> "Vous avez confirmé la résolution de l'incident. Il est clos.";
            case "ROUVERT" -> "Votre incident est rouvert.";
            default -> "Le statut de votre incident a changé.";
        };
        p.etudiant(sortie, TypeNotification.INCIDENT, "Suivi de votre incident", texte);
        if ("ROUVERT".equals(statut)) {
            // Le bailleur doit replanifier : il est averti comme lors d'un nouveau signalement (EF-47).
            p.bailleur(sortie, TypeNotification.INCIDENT, "Incident rouvert",
                    "Un locataire a rouvert un incident non résolu.");
        }
    }

    private static String annulationReservation(String motif) {
        return switch (String.valueOf(motif)) {
            case "EXPIREE" -> "Votre réservation a expiré.";
            case "REFUS_BAILLEUR" -> "Votre réservation est annulée : le bailleur n'a pas retenu votre dossier."
                    + " La caution vous sera remboursée.";
            case "ANNULATION_BAILLEUR" -> "Votre réservation est annulée par le bailleur. La caution vous sera remboursée.";
            case "ANNULATION_ETUDIANT" -> "Votre réservation est annulée à votre demande.";
            default -> "Votre réservation est annulée.";
        };
    }

    private static String decisionVisite(Champs p) {
        return switch (String.valueOf(p.texte("decision"))) {
            case "CONFIRMEE" -> "confirmée";
            case "REPORTEE" -> "reportée";
            case "REFUSEE" -> "refusée";
            default -> "mise à jour";
        };
    }

    private static String libellePaiement(String type) {
        return switch (String.valueOf(type)) {
            case "INSCRIPTION" -> " d'inscription";
            case "CAUTION" -> " de caution";
            case "LOYER" -> " de loyer";
            default -> "";
        };
    }

    private static String libelleIncident(String type) {
        return switch (String.valueOf(type)) {
            case "PLOMBERIE" -> " (plomberie ou fuite)";
            case "ELECTRICITE" -> " (électricité)";
            case "SECURITE" -> " (sécurité)";
            case "AUTRE" -> " (autre)";
            default -> "";
        };
    }

    private static String jourLimite(String isoDate) {
        if (isoDate == null) {
            return "";
        }
        try {
            return " avant le " + FORMAT_JOUR.format(LocalDate.parse(isoDate));
        } catch (DateTimeParseException e) {
            return " avant le " + isoDate;
        }
    }

    private static String dateLimite(String iso) {
        if (iso == null) {
            return "";
        }
        try {
            return ". Acceptez-la avant le " + FORMAT_DATE.format(Instant.parse(iso));
        } catch (DateTimeParseException e) {
            return ". Acceptez-la avant le " + iso;
        }
    }

    /** Montant en FCFA entiers, groupé par milliers : « 12 500 FCFA ». */
    static String formaterFcfa(long montant) {
        String chiffres = Long.toString(Math.abs(montant));
        StringBuilder groupe = new StringBuilder();
        for (int i = 0; i < chiffres.length(); i++) {
            if (i > 0 && (chiffres.length() - i) % 3 == 0) {
                groupe.append(' ');
            }
            groupe.append(chiffres.charAt(i));
        }
        return (montant < 0 ? "-" : "") + groupe + " FCFA";
    }

    private record Champs(Map<String, Object> payload) {

        String texte(String champ) {
            Object valeur = payload.get(champ);
            return valeur == null || String.valueOf(valeur).isBlank() ? null : String.valueOf(valeur);
        }

        String suffixe(String champ, String prefixe) {
            String valeur = texte(champ);
            return valeur == null ? "" : prefixe + valeur;
        }

        String montant(String prefixe, String champ, String suffixe) {
            return payload.get(champ) instanceof Number n ? prefixe + formaterFcfa(n.longValue()) + suffixe : "";
        }

        String montantDe(String champ) {
            return payload.get(champ) instanceof Number n ? formaterFcfa(n.longValue()) : "le montant prévu";
        }

        String montant(String prefixe) {
            Object valeur = payload.get("montantFcfa");
            if (valeur instanceof Number n) {
                return prefixe + formaterFcfa(n.longValue());
            }
            return "";
        }

        void etudiant(List<NotificationARediger> sortie, TypeNotification type, String titre, String message) {
            ajouter(sortie, texte("etudiantId"), type, titre, message);
        }

        void bailleur(List<NotificationARediger> sortie, TypeNotification type, String titre, String message) {
            ajouter(sortie, texte("bailleurId"), type, titre, message);
        }

        private static void ajouter(List<NotificationARediger> sortie, String destinataire, TypeNotification type,
                String titre, String message) {
            if (destinataire != null) {
                sortie.add(new NotificationARediger(destinataire, type, titre, message));
            }
        }
    }
}
