# Architecture technique — LogeCampus

> Version du 1er décembre 2026 · Auteur : Gildas (architecture et conception).
> Source vivante : [Architecture technique — LogeCampus](https://claude.ai/artifact/XebZ5EX39NB3RbbP9xewAQ). Ce fichier en est la version Markdown pour l'équipe et les assistants IA.

LogeCampus compte 8 microservices Spring Boot derrière une passerelle unique. Chaque service possède sa base ; les services ne s'appellent directement que pour un contrôle immédiat, tout le reste passe par Kafka ou RabbitMQ.

## 1. Architecture logique

```
                 ┌──────────────────────┐   ┌──────────────────────────┐
                 │ Site Vue.js          │   │ Application React Native │
                 │ bailleur, admin,     │   │ étudiant (Android        │
                 │ cité, catalogue      │   │ en priorité)             │
                 └──────────┬───────────┘   └────────────┬─────────────┘
                            └──────────────┬─────────────┘
┌──────────────┐        ┌──────────────────▼───────────────┐       ┌────────────────┐
│ Keycloak     │◄───────┤ Spring Cloud Gateway             ├──────►│ Consul         │
│ identités,   │        │ JWT, routes, limitation de débit │       │ découverte,    │
│ rôles        │        └──────────────────┬───────────────┘       │ configuration  │
└──────────────┘                           │                       └────────────────┘
┌──────────────────────────────────────────▼──────────────────────────────────────────┐
│ Microservices Spring Boot                         service · base · propriétaire       │
│  utilisateur      logement            recherche        bail                          │
│  PostgreSQL       PostgreSQL+PostGIS  Elasticsearch    PostgreSQL                    │
│  Georges          Georges             Gildas           Georges                       │
│                                                                                      │
│  paiement         maintenance         cité             notification                  │
│  PostgreSQL       MongoDB             PostgreSQL       Redis                         │
│  Gildas           Bertrand            Abigaël          Bertrand                      │
└──────────────┬─────────────────────────────┬─────────────────────────┬──────────────┘
               │                             │                         │
┌──────────────▼──────────────┐   ┌──────────▼───────────┐   ┌─────────▼────────────────┐
│ Kafka · événements métier   │   │ Apicurio Registry    │   │ RabbitMQ · tâches        │
│ annonces, paiements, baux,  │   │ schémas JSON des     │   │ relances, PDF, photos,   │
│ incidents                   │   │ événements           │   │ envois                   │
└─────────────────────────────┘   └──────────────────────┘   └──────────────────────────┘
┌─────────────────────────────────────────────────────────────────────────────────────┐
│ Stockage et systèmes externes                                                        │
│  MinIO (photos, pièces, PDF) · MTN MoMo / Orange Money (simulateur en dev)           │
│  Passerelle SMS (OTP, relances) · SMTP (e-mails) · OpenStreetMap (cartes, distances) │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

Version image du schéma : [images/architecture-logique.png](images/architecture-logique.png).

Les flèches sont des appels HTTP ; Kafka et RabbitMQ portent les messages asynchrones entre services.

### 1.1 Rôle de chaque service

| Service | Port local | Contenu | Base | Entités à états (patron State) | Propriétaire |
| --- | --- | --- | --- | --- | --- |
| gateway | 8080 | Point d'entrée unique, JWT, routes, limitation de débit | Redis (débit) | — | Bertrand |
| utilisateur | 8081 | Bailleurs, pièces, validation ; profil étudiant, statut inscrit ; OTP | PostgreSQL | Compte bailleur, inscription étudiante | Georges |
| logement | 8082 | Biens, photos, équipements, disponibilité, favoris | PostgreSQL + PostGIS | Annonce | Georges |
| recherche | 8083 | Catalogue public et recherche, en lecture seule, alimenté par Kafka | Elasticsearch | Aucune | Gildas |
| bail | 8084 | Visites, dossiers, réservations, baux, états des lieux des logements privés | PostgreSQL | Dossier, bail | Georges |
| paiement | 8085 | Paiements, quittances, grand livre, soldes virtuels, retraits, échéancier des loyers | PostgreSQL | Paiement | Gildas |
| maintenance | 8086 | Incidents | MongoDB | Incident | Bertrand |
| cite | 8087 | Sessions, candidatures, classement, attribution, états des lieux de cité | PostgreSQL | Candidature | Abigaël |
| notification | 8088 | SMS, push, e-mail, préférences | Redis | Aucune | Bertrand |
| momo-simulateur | 8090 | Faux MTN MoMo et Orange Money (collecte, décaissement, rappels signés) | Mémoire | — | Gildas |

### 1.2 Règles d'architecture

- **Une base par service** : aucun service ne lit la base d'un autre.
- **Appels synchrones limités** (OpenFeign, découverte par Consul) aux contrôles immédiats : maintenance vérifie un bail actif, logement vérifie qu'un bailleur est validé. Le reste passe par les événements de la section 2.
- **Découpage interne identique** dans chaque service : `api`, `application`, `domaine`, `infrastructure`. Le domaine ne dépend d'aucun framework, ce qui permet de tester en TDD les calculs d'échéances, de pénalités, de caution et de score.
- **Patron State** : une interface d'état commune dans le module `commun` ; chaque transition interdite lève la même exception métier (`TransitionInterditeException`), traduite en erreur HTTP 409.
- **recherche** est un modèle de lecture : il ne modifie jamais une donnée métier, il se reconstruit en rejouant les événements d'annonce.

## 2. Contrats entre services

Les contrats sont figés à la fin de S0 : chaque développeur peut alors travailler contre un contrat, avec des bouchons, sans attendre le service des autres. Toute modification passe par une Pull Request relue par Gildas.

- Contrat HTTP de chaque service : `backend/<service>/src/main/resources/static/openapi.yaml` (servi sur `/openapi.yaml` et affiché par `/swagger-ui.html`).
- Catalogue des événements : [evenements.md](evenements.md) ; schémas JSON dans `backend/commun/src/main/resources/schemas/`.

### 2.1 Routes de la passerelle (Spring Cloud Gateway)

| Préfixe | Service | Accès |
| --- | --- | --- |
| `/api/catalogue/**` | recherche-service | Public (visiteur) |
| `/api/catalogue/inscrits/**` | recherche-service | ETUDIANT_INSCRIT (filtre par équipements, carte) |
| `/api/comptes/**` | utilisateur-service | Authentifié ; validation des bailleurs : ADMIN ; `POST /api/comptes/inscription` (C01) : public, limité en débit |
| `/api/logements/**` | logement-service | Lecture détaillée : ETUDIANT_INSCRIT ; écriture : BAILLEUR validé ; avis : locataire (RG-17) ; modération, avis signalés, audit, indicateurs : ADMIN |
| `/api/favoris/**` | logement-service | ETUDIANT_INSCRIT |
| `/api/visites/**`, `/api/dossiers/**`, `/api/reservations/**`, `/api/baux/**` | bail-service | ETUDIANT_INSCRIT, BAILLEUR ; `/api/baux/stats` : ADMIN |
| `/api/paiements/**`, `/api/quittances/**` | paiement-service | ETUDIANT (inscription : visiteur connecté) |
| `/api/soldes/**`, `/api/retraits/**` | paiement-service | BAILLEUR ; compte de collecte : ADMIN |
| `/api/paiements/callback/{operateur}` | paiement-service | Opérateur seulement, signature vérifiée, aucune session utilisateur |
| `/api/incidents/**` | maintenance-service | Locataire à bail actif, BAILLEUR |
| `/api/cite/**` | cite-service | ETUDIANT_INSCRIT, GESTIONNAIRE_CITE |
| `/api/notifications/**` | notification-service | Authentifié |

### 2.2 Événements et registre de schémas

Chaque événement porte une enveloppe commune : `eventId`, `type`, `version`, `occurredAt`, `payload`. Les consommateurs ignorent un `eventId` déjà traité. Le schéma de chaque événement (JSON Schema) est déposé dans le registre **Apicurio Registry** ; la CI refuse un schéma qui casse la compatibilité ascendante, et une rupture impose une nouvelle version de l'événement. Liste complète : [evenements.md](evenements.md).

### 2.3 Files de tâches (RabbitMQ)

| File | Producteur | Consommateur | Règle |
| --- | --- | --- | --- |
| `relances.loyer` | paiement | paiement | Messages différés à J-3, J+1, J+7 (RG-11), repris après redémarrage |
| `photos.redimensionnement` | logement, maintenance | logement | Vignette et taille moyenne stockées dans MinIO |
| `documents.generation` | bail, paiement | bail, paiement | Bail et quittances PDF (PDFBox) |
| `notifications.envoi` | notification | notification | 3 tentatives, puis file d'erreurs (DLQ) |

> **Écart décidé au rattrapage du 7 décembre 2026 (paiement-service, à valider par l'équipe).** Les relances de loyer sont produites par une tâche planifiée quotidienne (`logecampus.paiement.relances-cron`, 8 h Africa/Douala) qui lit les échéances impayées et note chaque relance envoyée dans la table `relance_envoyee` : elle reprend après un redémarrage et n'envoie jamais deux fois la même relance. Les relances partent comme événements Kafka `loyer.relance` (et `loyer.en-retard` à J+1), consommés par notification-service. La quittance PDF est générée à la demande (PDFBox), sans passer par `documents.generation`.

### 2.4 Règles d'argent communes

- La référence de l'opérateur porte une contrainte d'unicité : un rappel reçu deux fois ne crédite qu'une fois (RG-09).
- Seul le rappel signé de l'opérateur fait passer un paiement à « confirmé », jamais l'application cliente.
- Le grand livre n'accepte que des insertions ; une correction est une écriture inverse.
- Montants en FCFA entiers (`long`), jamais en virgule flottante.
- Toute demande de paiement ou de retrait porte un en-tête `Idempotency-Key` (UUID du client) : un renvoi ne crée pas de second débit.
- Le client n'envoie jamais le montant à payer : paiement-service le calcule (inscription en configuration, caution lue dans logement-service par OpenFeign, loyer × 1 ou × 12).
- Grand livre à deux comptes : `COLLECTE` (argent réellement détenu) et `BAILLEUR` (soldes virtuels). Un paiement confirmé crédite la collecte et, pour une caution ou un loyer, le solde du bailleur ; un décaissement (retrait, remboursement, restitution) débite le solde dès la demande, puis la collecte à la confirmation de l'opérateur ; un échec passe une écriture inverse.
- Liquidités disponibles pour un retrait = liquidités de la collecte − décaissements en attente. Les décaissements sont sérialisés par un verrou PostgreSQL.
- Rapprochement : `GET /api/soldes/collecte/rapprochement` compare les écritures de collecte au relevé des opérateurs ; journal d'audit des paiements et retraits en insertion seule (EF-60).

## 3. Sécurité, déploiement et dépôt

Keycloak porte toutes les identités, la passerelle vérifie chaque jeton, et chaque service revérifie les rôles : une erreur de route ne suffit donc pas à ouvrir une donnée.

### 3.1 Sécurité

- **Keycloak** : royaume `logecampus`, clients `web` et `mobile` (publics, PKCE), un client confidentiel par service pour les appels internes. Rôles : ETUDIANT, ETUDIANT_INSCRIT, BAILLEUR, GESTIONNAIRE_CITE, ADMIN. L'inscription donne ETUDIANT ; le dépôt du dossier bailleur (B01) le remplace par BAILLEUR (EF-05), sauf pour un étudiant déjà inscrit ; le paiement de 500 FCFA ajoute ETUDIANT_INSCRIT.
- **Sessions** : jeton d'accès de 15 min renouvelé automatiquement par le jeton de rafraîchissement. Web : jetons dans le stockage local du navigateur, session Keycloak de 8 h d'inactivité (7 jours au plus), 30 jours avec « Se souvenir de moi » (cookies Keycloak conservés). Mobile : jeton de rafraîchissement hors ligne (30 jours d'inactivité) dans le coffre sécurisé du téléphone (`expo-secure-store`). La déconnexion efface tout.
- **Passerelle** : validation JWT, limitation de débit (Redis) sur OTP, inscription, paiements et retraits, en-têtes de sécurité, CORS limité aux domaines du site.
- **Services** : `@PreAuthorize` sur chaque endpoint, validation des entrées (Bean Validation), contrôle du propriétaire (un bailleur ne lit que ses annonces).
- **Téléphone du bailleur** : absent de tous les DTO publics ; un test automatisé par service vérifie qu'aucune réponse ne contient ce champ (RG-02).
- **OTP** : envoyé par SMS et par e-mail (signature du bail, connexion), durée de vie courte, nombre d'essais limité.
- **Fichiers (MinIO)** : bucket `pieces` privé, lu par l'administrateur via URL signée de courte durée ; bucket `photos` pour les images redimensionnées ; type réel et taille vérifiés côté serveur (RG-15).
- **Secrets** : jamais dans Git ; fichiers `.env` locaux et secrets GitHub Actions.

### 3.2 Environnements

| Environnement | Où | Déploiement | Usage |
| --- | --- | --- | --- |
| DEV | Poste de chaque membre | Docker Compose avec profils | Socle + le seul service travaillé |
| TEST | Un serveur ou une VM partagée | Automatique à chaque fusion dans `develop` | Revues de sprint, tests Cypress et Newman |
| PROD | VM avec Docker Compose + Traefik (k3s plus tard) | Manuel depuis `main`, via Ansible | Démonstration finale |

Lancer les 8 services et tout le socle demande environ 12 à 16 Go de mémoire. Les profils Docker Compose (`socle`, `services`, ou un profil par service) permettent à chacun de ne démarrer que ce dont il a besoin ; les autres services sont appelés sur TEST ou simulés.

### 3.3 Organisation du dépôt

```
LogeCampus/
  backend/                  projet Maven multi-modules (Java 21, Spring Boot 3)
    commun/                 enveloppe d'événements, schémas, sécurité, erreurs, patron State
    gateway/
    utilisateur-service/  logement-service/  recherche-service/  bail-service/
    paiement-service/  maintenance-service/  cite-service/  notification-service/
  frontend-web/             Vue 3 + Vite + Pinia + TypeScript + Leaflet
  mobile/                   React Native (Expo) + TypeScript
  infrastructure/
    docker-compose.yml      profils socle / services
    docker-compose.prod.yml PROD sur VM
    keycloak/               export du royaume
    kafka/                  création des topics
    momo-simulateur/        faux MTN MoMo et Orange Money (Spring Boot)
    traefik/  ansible/
  documentation/                     documentation (Markdown), UML, ADR
  tests/                    Cypress, collections Newman, JMeter
  .github/workflows/        un workflow par dossier modifié
```

Branches : `main` (stable), `develop` (intégration), `<prenom>/<sujet>` et `<prenom>/fix-<sujet>`. Messages de commit au format `type(portée): résumé`, par exemple `feat(paiement): rappel opérateur idempotent`.

## 4. Risques techniques et décisions

| Risque | Signal | Parade |
| --- | --- | --- |
| VM de PROD unique (Docker Compose) | Panne ou saturation de la VM pendant la démonstration | Redéploiement en une commande via Ansible, sauvegarde des volumes, passage à k3s si le besoin apparaît |
| Elasticsearch trop gourmand | TEST instable | Nœud unique avec 1 Go de mémoire ; recherche de secours en PostGIS |
| Accès aux API Mobile Money réelles | Pas d'agrément avant la soutenance | Interface `OperateurMobileMoney` + simulateur ; API réelles branchées ensuite |
| Doublons ou confirmations perdues | Écart entre grand livre et opérateur | Idempotence sur la référence, rapprochement quotidien |

### Décisions prises (1er décembre 2026)

- [x] utilisateur-service remplace bailleur-service : il gère aussi le profil étudiant, le statut « inscrit » et l'OTP.
- [x] PROD en Docker Compose pour le moment, k3s envisagé plus tard.
- [x] Signature du bail : OTP envoyé par SMS et par e-mail.
- [x] Versionnage des événements : registre de schémas (Apicurio Registry).
