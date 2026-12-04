# Diagrammes UML

Les diagrammes sont au format **draw.io** (`.drawio`, XML non compressé) :

- ils s'ouvrent dans draw.io (site diagrams.net, application de bureau ou extension VS Code « Draw.io Integration ») ;
- les assistants IA peuvent les lire ;
- une modification se relit en revue de PR.

Conventions :

- **Un fichier par diagramme**, nommé `<type>-<sujet>.drawio`.
- **Export image** : dans draw.io, *Fichier → Exporter en → PNG ou SVG*. Enregistrer l'image à côté de la source, sous le même nom (`etats-paiement.png`).
- **Couleurs** : celles de la charte (vert `#14764F`, fond `#EAF5EE`, accent `#F3C96B`). Les notes jaunes signalent une règle ou un point à trancher.
- **Cas d'utilisation** : un diagramme par cas principal, détaillé par «include» et «extend» (condition entre crochets). Acteurs humains à gauche, acteurs système («system») à droite.
- **Notation des événements** : un événement Kafka est écrit *en italique* (`paiement.confirme`) et une exigence entre parenthèses (`EF-30`, `RG-09`).
- **En cas d'écart, le texte fait foi** : `cahier-des-charges.md`, `evenements.md` et les fichiers `openapi.yaml` priment sur les diagrammes. Un diagramme se corrige dans la même PR que le contrat qu'il illustre.

| Fichier | Diagramme | Sources |
| --- | --- | --- |
| `cas-inscription-etudiant.drawio` | S'inscrire pour 500 FCFA | EF-02 à 04, RG-01, RG-09 |
| `cas-rechercher-logement.drawio` | Consulter le catalogue, voir la fiche détaillée | EF-01, EF-17 à 24 |
| `cas-visite.drawio` | Demander et décider une visite | EF-25 à 27, EF-32 |
| `cas-dossier-reservation.drawio` | Déposer un dossier, réserver par caution | EF-28 à 31, RG-05 à 07 |
| `cas-bail.drawio` | Préparer, signer et clore le bail | EF-33, 34, 42, 43, RG-08, RG-12 |
| `cas-payer-loyer.drawio` | Payer le loyer, consulter ses paiements, relances | EF-35 à 40, RG-11 |
| `cas-compte-bailleur.drawio` | Créer et faire valider un compte bailleur | EF-05, 06, 56, RG-03 |
| `cas-annonces.drawio` | Publier et gérer ses annonces | EF-09 à 16, RG-15 |
| `cas-finances-bailleur.drawio` | Consulter son solde, retirer ses fonds | EF-41, RG-10 |
| `cas-incident.drawio` | Signaler, traiter et confirmer un incident | EF-44 à 48, RG-13 |
| `cas-candidature-cite.drawio` | Candidater à la cité, accepter la chambre | EF-50, 51, 53, 55 |
| `cas-gestion-cite.drawio` | Ouvrir une session, attribuer, états des lieux | EF-49, 52 à 55, RG-14 |
| `cas-administration.drawio` | Compte de collecte, modération, tableau de bord, audit | EF-57 à 61, RG-16 |
| `composants.drawio` | Services, bases, passerelle, Kafka, RabbitMQ, socle, intégrations ; appels OpenFeign autorisés | architecture.md 1 et 2 |
| `deploiement.drawio` | DEV, TEST, PROD, GitHub Actions | architecture.md 3.2, ADR 0001 |
| `classes-paiement.drawio` | Domaine de paiement-service : paiement, états, quittance, grand livre, soldes, retraits, échéancier, caution | openapi paiement, AGENTS.md 6 |
| `classes-recherche.drawio` | Document indexé, critères, projection des événements, cartes publique et inscrit | openapi recherche, EF-01, EF-22, EF-23 |
| `classes-utilisateur.drawio` | Compte bailleur, pièces, profil étudiant, inscription, OTP | EF-02 à 07, EF-56, RG-02 |
| `classes-logement.drawio` | Logement, photos, favoris, signalements, énumérations | EF-09 à 15, EF-20, EF-32, RG-15 |
| `classes-bail.drawio` | Visite, dossier, réservation, bail, signatures, états des lieux | EF-25 à 34, EF-43, RG-05 à 08 |
| `classes-maintenance.drawio` | Incident (document MongoDB) et son suivi | EF-44 à 48, RG-13 |
| `classes-cite.drawio` | Session, candidature, classement, attribution, états des lieux de cité | EF-49 à 55, RG-14 |
| `classes-notification.drawio` | Notification, préférences, abonné aux événements, canaux | EF-62, EF-63 |
| `etats-compte-bailleur.drawio` | Cycle de vie du compte bailleur | CdC 5, EF-06 |
| `etats-inscription.drawio` | Inscription de 500 FCFA | CdC 5, EF-02 |
| `etats-annonce.drawio` | Annonce | CdC 5, EF-14 |
| `etats-dossier.drawio` | Dossier de location | CdC 5, EF-29 |
| `etats-paiement.drawio` | Paiement | CdC 5, RG-09 |
| `etats-retrait.drawio` | Retrait du bailleur | RG-10 |
| `etats-bail.drawio` | Bail | CdC 5, RG-08 |
| `etats-incident.drawio` | Incident | CdC 5, RG-13, `incident.statut-change` |
| `etats-candidature.drawio` | Candidature en cité | CdC 5, EF-51 à 55 |
| `sequence-inscription.drawio` | Inscription de 500 FCFA et rappel signé | EF-02, RG-09 |
| `sequence-reservation.drawio` | Réservation par caution | EF-30, RG-05, RG-07 |
| `sequence-loyer.drawio` | Échéancier, loyer, quittance, crédit du bailleur | EF-35 à 40, RG-11 |
| `sequence-retrait.drawio` | Retrait vers le numéro enregistré | EF-41, RG-10 |

Les diagrammes de classes des services qui ne sont pas encore codés décrivent le modèle visé. Leurs propriétaires les relisent et les corrigent dans la PR qui code le service.
