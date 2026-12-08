# Catalogue des événements — LogeCampus

> Contrat entre services. Toute modification passe par une Pull Request relue par Gildas.
> Les schémas JSON sont dans `backend/commun/src/main/resources/schemas/` et publiés dans Apicurio Registry (groupe `logecampus`).

## Enveloppe commune

Tous les messages Kafka utilisent la même enveloppe (classe `fr.logecampus.commun.evenement.Evenement`) :

```json
{
  "eventId": "7b1d6c1e-2f4a-4b8e-9a51-0c3f2d7e9a10",
  "type": "paiement.confirme",
  "version": 1,
  "occurredAt": "2026-12-02T09:15:00Z",
  "payload": { }
}
```

| Champ | Type | Règle |
| --- | --- | --- |
| `eventId` | UUID | Unique ; un consommateur ignore un `eventId` déjà traité (table `evenement_traite` dans chaque service consommateur) |
| `type` | texte | Nom du topic |
| `version` | entier | Version du schéma ; une rupture de compatibilité impose `version + 1` |
| `occurredAt` | horodatage ISO 8601 UTC | Moment du fait métier |
| `payload` | objet | Données propres à l'événement, décrites ci-dessous |

Clé Kafka : identifiant de l'agrégat concerné (`logementId`, `bailId`, `paiementId`…), pour garder l'ordre par agrégat.

## Topics

| Topic | Producteur | Consommateurs | Payload (v1) | Effet attendu |
| --- | --- | --- | --- | --- |
| `bailleur.valide` | utilisateur | logement, notification | `bailleurId` | Le bailleur peut publier ; SMS « compte validé » |
| `bailleur.suspendu` | utilisateur | logement, recherche, notification | `bailleurId`, `motif` | Annonces retirées du catalogue (RG-16) |
| `bailleur.a-corriger` | utilisateur | notification | `bailleurId`, `motif` | Bailleur averti que son dossier est à corriger (EF-62) |
| `etudiant.inscrit` | utilisateur | notification | `etudiantId`, `recuNumero` | Statut « Étudiant inscrit » et rôle Keycloak attribué |
| `paiement.confirme` | paiement | utilisateur, bail, notification | `paiementId`, `type` (INSCRIPTION, CAUTION, LOYER), `montantFcfa`, `referenceOperateur`, `etudiantId`, `bailleurId?`, `logementId?`, `bailId?`, `quittanceNumero` (numéro du reçu ou de la quittance) | Selon le type : inscription, caution ou loyer |
| `paiement.echoue` | paiement | bail, notification | `paiementId`, `type`, `motif` ; facultatif : `etudiantId` | Aucune réservation, aucun déblocage |
| `annonce.publiee` | logement | recherche, notification | `logementId`, `bailleurId`, `titre`, `type`, `campus` (code : `YAOUNDE_1`, `DOUALA`, `DSCHANG`, `BUEA`, `SOA`), `distanceMinutes`, `loyerMensuelFcfa`, `verifie`, `placesRestantes` ; facultatifs : `visiteDisponible`, `equipements`, `latitude`, `longitude` | Indexation dans Elasticsearch ; équipements et position servis aux seuls inscrits (EF-22, EF-23) ; étudiants avertis selon leurs alertes (EF-24) |
| `annonce.modifiee` | logement | recherche | mêmes champs que `annonce.publiee` | Mise à jour de l'index |
| `annonce.statut-change` | logement | recherche | `logementId`, `statut` (PUBLIEE, RESERVEE, LOUEE, ARCHIVEE, SUSPENDUE) | Mise à jour de l'index |
| `visite.demandee` | bail | notification | `visiteId`, `logementId`, `date`, `creneau` ; facultatif : `etudiantId`, `bailleurId` | Bailleur averti |
| `visite.decidee` | bail | notification | `visiteId`, `decision` (CONFIRMEE, REPORTEE, REFUSEE) ; facultatif : `logementId`, `etudiantId`, `bailleurId` | Étudiant averti, rappels |
| `dossier.depose` | bail | notification | `dossierId`, `logementId`, `etudiantId` ; facultatif : `bailleurId` | Bailleur averti |
| `dossier.decide` | bail | notification | `dossierId`, `decision` (ACCEPTE, REFUSE) ; facultatif : `logementId`, `etudiantId`, `bailleurId` | Étudiant informé |
| `chambre.reservee` | bail | logement, notification | `reservationId`, `logementId`, `etudiantId` | Annonce « réservée », places restantes mises à jour |
| `bail.signe` | bail | logement, paiement, notification | `bailId`, `logementId`, `etudiantId`, `bailleurId`, `loyerMensuelFcfa`, `cautionFcfa`, `dateDebut`, `dureeMois` ; facultatif : `penaliteRetardFcfa` (0 si absent) | Annonce « louée » ; échéancier des loyers créé |
| `bail.termine` | bail | paiement, logement | `bailId`, `degradationsFcfa`, `dateSortie` | Calcul de la caution restituée (RG-12) |
| `loyer.paye` | paiement | bail, notification | `bailId`, `paiementId`, `periode` (MOIS ou ANNEE), `quittanceNumero` ; facultatif : `moisCouverts` (AAAA-MM), `etudiantId`, `bailleurId` | Bail sorti de l'état « en retard » ; quittance envoyée |
| `retrait.effectue` | paiement | notification | `retraitId`, `bailleurId`, `montantFcfa` | SMS au bailleur (numéro masqué dans les logs) |
| `panne.signalee` | maintenance | notification | `incidentId`, `bailId`, `type` ; facultatifs : `bailleurId`, `etudiantId`, `logementId` | Bailleur averti (EF-47) |
| `incident.statut-change` | maintenance | notification | `incidentId`, `statut` (RECU, PLANIFIE, RESOLU, CONFIRME, ROUVERT) ; facultatifs : `bailleurId`, `etudiantId`, `logementId` | Locataire averti |
| `candidature.attribuee` | cite | notification | `candidatureId`, `etudiantId`, `chambre`, `dateLimiteAcceptation` | Délai pour accepter la chambre (EF-53) |
| `reservation.annulee` | bail | paiement, logement, notification | `reservationId`, `logementId`, `etudiantId`, `motif` (REFUS_BAILLEUR, ANNULATION_BAILLEUR, ANNULATION_ETUDIANT, EXPIREE) ; facultatif : `paiementId` | Annonce libérée ; caution remboursée si le bailleur refuse ou annule (EF-31, RG-06) |
| `paiement.rembourse` | paiement | bail, notification | `paiementId`, `type` (CAUTION), `montantFcfa`, `etudiantId` ; facultatifs : `logementId`, `bailleurId`, `reservationId` | Étudiant informé du remboursement (EF-31) |
| `loyer.relance` | paiement | notification | `bailId`, `etudiantId`, `mois` (AAAA-MM), `dateEcheance`, `montantFcfa`, `etape` (J_MOINS_3, J_PLUS_1, J_PLUS_7) | Relance SMS et push (EF-39, RG-11) |
| `loyer.en-retard` | paiement | bail, notification | `bailId`, `etudiantId`, `mois`, `dateEcheance` | Bail « en retard » jusqu'au `loyer.paye` suivant (EF-39) |
| `caution.restituee` | paiement | bail, notification | `bailId`, `etudiantId`, `bailleurId`, `cautionFcfa`, `degradationsFcfa`, `loyersImpayesFcfa`, `montantRestitueFcfa` | Décompte notifié aux deux parties (EF-42, RG-12) |
| `cite.caution-restituee` | cite | notification | `etudiantId`, `montantRestitueFcfa` ; facultatifs : `etatDesLieuxId`, `candidatureId`, `chambre`, `cautionFcfa`, `retenuesFcfa` | Étudiant informé de la caution de cité restituée (EF-54) |

## Règles

- Jamais de téléphone de bailleur ni de numéro Mobile Money dans un payload (RG-02).
- Montants en FCFA entiers (`montantFcfa`, `loyerMensuelFcfa`…).
- Ajouter un champ facultatif = compatible ; retirer ou renommer un champ = nouvelle version.
- Un nouveau topic s'ajoute ici, dans `infrastructure/kafka/create-topics.sh` et dans le dossier des schémas, dans la même Pull Request.
