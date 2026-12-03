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
| `etudiant.inscrit` | utilisateur | notification | `etudiantId`, `recuNumero` | Statut « Étudiant inscrit » et rôle Keycloak attribué |
| `paiement.confirme` | paiement | utilisateur, bail, notification | `paiementId`, `type` (INSCRIPTION, CAUTION, LOYER), `montantFcfa`, `referenceOperateur`, `etudiantId`, `bailleurId?`, `logementId?`, `bailId?` | Selon le type : inscription, caution ou loyer |
| `paiement.echoue` | paiement | bail, notification | `paiementId`, `type`, `motif` | Aucune réservation, aucun déblocage |
| `annonce.publiee` | logement | recherche | `logementId`, `bailleurId`, `titre`, `type`, `campus` (code : `YAOUNDE_1`, `DOUALA`, `DSCHANG`, `BUEA`, `SOA`), `distanceMinutes`, `loyerMensuelFcfa`, `verifie`, `placesRestantes` ; facultatifs : `visiteDisponible`, `equipements`, `latitude`, `longitude` | Indexation dans Elasticsearch ; équipements et position servis aux seuls inscrits (EF-22, EF-23) |
| `annonce.modifiee` | logement | recherche | mêmes champs que `annonce.publiee` | Mise à jour de l'index |
| `annonce.statut-change` | logement | recherche | `logementId`, `statut` (PUBLIEE, RESERVEE, LOUEE, ARCHIVEE, SUSPENDUE) | Mise à jour de l'index |
| `visite.demandee` | bail | notification | `visiteId`, `logementId`, `date`, `creneau` | Bailleur averti |
| `visite.decidee` | bail | notification | `visiteId`, `decision` (CONFIRMEE, REPORTEE, REFUSEE) | Étudiant averti, rappels |
| `dossier.depose` | bail | notification | `dossierId`, `logementId`, `etudiantId` | Bailleur averti |
| `dossier.decide` | bail | notification | `dossierId`, `decision` (ACCEPTE, REFUSE) | Étudiant informé |
| `chambre.reservee` | bail | logement, notification | `reservationId`, `logementId`, `etudiantId` | Annonce « réservée », places restantes mises à jour |
| `bail.signe` | bail | logement, paiement, notification | `bailId`, `logementId`, `etudiantId`, `bailleurId`, `loyerMensuelFcfa`, `cautionFcfa`, `dateDebut`, `dureeMois` | Annonce « louée » ; échéancier des loyers créé |
| `bail.termine` | bail | paiement, logement | `bailId`, `degradationsFcfa`, `dateSortie` | Calcul de la caution restituée (RG-12) |
| `loyer.paye` | paiement | bail, notification | `bailId`, `paiementId`, `periode`, `quittanceNumero` | Bail sorti de l'état « en retard » ; quittance envoyée |
| `retrait.effectue` | paiement | notification | `retraitId`, `bailleurId`, `montantFcfa` | SMS au bailleur (numéro masqué dans les logs) |
| `panne.signalee` | maintenance | notification | `incidentId`, `bailId`, `type` | Bailleur averti (EF-47) |
| `incident.statut-change` | maintenance | notification | `incidentId`, `statut` (RECU, PLANIFIE, RESOLU, CONFIRME, ROUVERT) | Locataire averti |
| `candidature.attribuee` | cite | notification | `candidatureId`, `etudiantId`, `chambre`, `dateLimiteAcceptation` | Délai pour accepter la chambre (EF-53) |

## Règles

- Jamais de téléphone de bailleur ni de numéro Mobile Money dans un payload (RG-02).
- Montants en FCFA entiers (`montantFcfa`, `loyerMensuelFcfa`…).
- Ajouter un champ facultatif = compatible ; retirer ou renommer un champ = nouvelle version.
- Un nouveau topic s'ajoute ici, dans `infrastructure/kafka/create-topics.sh` et dans le dossier des schémas, dans la même Pull Request.
