# AGENTS.md — LogeCampus

Règles communes à tous les assistants IA qui travaillent sur ce dépôt (Claude Code, Cursor, Copilot, Codex, etc.).
Elles s'appliquent aussi aux humains. En cas de conflit, ce fichier et les documents de `documentation/` priment sur les habitudes de l'outil.

> **Fichier de référence.** `CLAUDE.md` charge ce fichier tel quel et `.cursorrules` en est une copie intégrale, sans condensation.
> En cas de conflit entre ces fichiers, **AGENTS.md fait foi**.
> On ne modifie que ce fichier, puis on lance `make regles-ia` pour régénérer `.cursorrules` ; la CI refuse une copie désynchronisée.

## 1. Le projet en bref

LogeCampus est une plateforme de recherche, de réservation et de gestion des logements étudiants au Cameroun (campus de Yaoundé I, Douala, Dschang, Buéa, Soa).

- Un **visiteur** consulte un catalogue public. Les informations complètes sont débloquées après une **inscription étudiante unique de 500 FCFA** payée par Mobile Money.
- Un **bailleur vérifié** publie ses logements, décide des dossiers, signe les baux et retire son solde virtuel.
- **Aucun contact direct** entre l'étudiant et le bailleur : tout passe par l'application.
- LogeCampus **encaisse tous les paiements** sur un compte de collecte et crédite un solde virtuel au bailleur.
- Le projet couvre aussi la maintenance (incidents) et la cité universitaire (candidatures, classement, attribution).

Équipe de 6 personnes. Développement du 1er au 7 décembre 2026, en 7 sprints d'une journée (S0 à S6), périmètre complet du cahier des charges.

## 2. Sources de vérité

Avant d'écrire du code métier, lis la source correspondante. N'invente jamais une exigence.

| Sujet | Où |
| --- | --- |
| Exigences fonctionnelles (EF-xx) et règles de gestion (RG-xx) | `documentation/cahier-des-charges.md` |
| Écrans (E01–E16, B01–B09, A01–A04, G01–G03), parcours, charte graphique | `documentation/interfaces.md` |
| Architecture, services, ports, routes, sécurité, environnements | `documentation/architecture.md` |
| Contrat des événements Kafka | `documentation/evenements.md` + `backend/commun/src/main/resources/schemas/` |
| Contrat HTTP d'un service | `backend/<service>/src/main/resources/static/openapi.yaml` |
| Décisions d'architecture | `documentation/adr/` |
| Sprint en cours et responsables | `documentation/repartition-taches.md` et GitHub Projects |
| Règles d'équipe | `documentation/charte-equipe.md` |

Chaque document de `documentation/` existe en `.md` et en `.docx`. Lis et modifie **uniquement le `.md`**, qui fait foi ; les `.docx` sont regénérés par `make documentation` et ne se modifient jamais à la main.

Si une demande contredit ces documents, ou si une règle est ambiguë, **arrête-toi et pose la question** au lieu de choisir.
Cite l'exigence concernée (`EF-30`, `RG-09`) dans tes explications et dans la description de PR.

## 3. Structure du dépôt

```
backend/                 Maven multi-modules, Java 21, Spring Boot 3.5, Spring Cloud 2025.0
  commun/                enveloppe d'événements, schémas JSON, sécurité, erreurs, patron State, MontantFcfa
  gateway/               Spring Cloud Gateway (:8080)
  utilisateur-service/   bailleurs, profil étudiant, statut inscrit, OTP        (:8081, PostgreSQL)
  logement-service/      biens, photos, équipements, favoris                    (:8082, PostgreSQL + PostGIS)
  recherche-service/     catalogue public, lecture seule                        (:8083, Elasticsearch)
  bail-service/          visites, dossiers, réservations, baux, états des lieux (:8084, PostgreSQL)
  paiement-service/      paiements, quittances, grand livre, soldes, retraits   (:8085, PostgreSQL)
  maintenance-service/   incidents                                              (:8086, MongoDB)
  cite-service/          cité universitaire                                     (:8087, PostgreSQL)
  notification-service/  SMS, push, e-mail                                      (:8088, Redis)
frontend-web/            Vue 3 + Vite + Pinia + TypeScript (bailleur, admin, cité, catalogue)
mobile/                  React Native (Expo) + TypeScript (étudiant)
infrastructure/          docker-compose (DEV/TEST/PROD), Keycloak, Kafka, simulateur Mobile Money, Ansible
documentation/                    documentation Markdown, UML, ADR
tests/                   Newman, Cypress, JMeter
```

## 4. Commandes

```bash
# Socle local (bases, Kafka, Apicurio, RabbitMQ, Keycloak, MinIO, Consul, Elasticsearch, Mailpit, simulateur)
docker compose -f infrastructure/docker-compose.yml --profile socle up -d

# Backend : un seul service et ses dépendances
mvn -f backend/pom.xml -pl paiement-service -am verify
mvn -f backend/pom.xml -pl paiement-service spring-boot:run

# Web
cd frontend-web && npm ci && npm run dev      # lint : npm run lint · tests : npm run test · build : npm run build

# Mobile
cd mobile && npm ci && npm start              # Expo sur le port 8089 · types : npm run lint · tests : npm test
```

Après chaque modification, lance les tests **du module modifié** et donne le résultat. Ne dis jamais qu'un test passe sans l'avoir lancé.

## 5. Règles d'architecture (non négociables)

1. **Une base par service.** Un service ne lit ni n'écrit jamais dans la base d'un autre.
2. **Communication asynchrone par défaut.**
   - Kafka pour les événements métier, avec l'enveloppe `fr.logecampus.commun.evenement.Evenement` (`eventId`, `type`, `version`, `occurredAt`, `payload`) et les noms de `Topics`.
   - RabbitMQ pour les tâches (relances, PDF, redimensionnement des photos, envois de notifications).
   - Appel HTTP synchrone (OpenFeign + Consul) **uniquement** pour un contrôle immédiat (bail actif, bailleur validé).
3. **Consommateurs idempotents** : un `eventId` déjà traité est ignoré (table `evenement_traite`).
   **Registre de schémas** : chaque événement a un JSON Schema dans `backend/commun/src/main/resources/schemas/`, publié dans Apicurio Registry. Un changement doit rester compatible ; sinon, nouvelle version de l'événement. Ne publie jamais un événement dont le schéma n'existe pas.
4. **Découpage interne identique** dans chaque service :
   ```
   fr.logecampus.<service>
     api/             contrôleurs REST, DTO (records), mappers
     application/     cas d'utilisation, transactions
     domaine/         entités, états, règles, calculs — aucune dépendance Spring ni JPA
     infrastructure/  JPA/Mongo, Kafka, RabbitMQ, MinIO, clients Feign
   ```
5. **Patron State** pour toute entité à cycle de vie (compte bailleur, inscription, annonce, dossier, paiement, bail, incident, candidature) : les états implémentent `fr.logecampus.commun.etat.Etat`, une transition interdite lève `TransitionInterditeException` (→ HTTP 409). Pas de `if (statut == …)` dispersés.
6. **recherche-service est en lecture seule** : il ne modifie aucune donnée métier et se reconstruit en rejouant les événements.
7. Ne modifie pas `backend/commun/`, un fichier `openapi.yaml`, un schéma d'événement ou `documentation/evenements.md` sans le signaler explicitement : ces changements touchent plusieurs membres de l'équipe (relecture de Gildas).

## 6. Règles métier à ne jamais casser

Ce sont les erreurs les plus graves possibles sur ce projet. Vérifie-les à chaque modification qui les touche.

- **RG-02 — Téléphone du bailleur** : jamais présent dans une réponse d'API, un DTO public, un événement, un log ou un écran. Il sert uniquement à l'inscription et aux retraits. Aucune messagerie ni bouton d'appel. Le test `ConfidentialiteRg02Test` de chaque service doit rester vert.
- **Catalogue public (EF-01)** : un visiteur voit titre, distance en minutes, type, loyers mensuel et annuel, badge. Adresse, équipements, photos détaillées et caution restent masqués tant que l'inscription n'est pas confirmée.
- **Paiements (RG-09)** :
  - Un paiement passe à « confirmé » **uniquement** sur le rappel signé de l'opérateur (en-tête `X-Momo-Signature`), jamais sur une action du client.
  - La référence opérateur est unique en base : un rappel reçu deux fois ne crédite qu'une fois.
  - Un paiement en échec ne réserve rien, ne débloque rien, ne crédite rien et n'émet aucun reçu.
  - Chaque paiement confirmé produit une quittance numérotée.
- **Grand livre** : insertions seulement (un déclencheur PostgreSQL bloque `UPDATE` et `DELETE`). Une correction est une écriture inverse.
- **Retraits (RG-10)** : uniquement vers le numéro Mobile Money enregistré du bailleur validé, montant ≤ solde virtuel et ≤ liquidités du compte de collecte, chaque retrait tracé.
- **Montants** : en FCFA entiers, avec `MontantFcfa` (Java) ou un entier (TS). Jamais `double`/`float` pour de l'argent. Loyer annuel = loyer mensuel × 12.
- **Réservation (RG-05, RG-07)** : une seule réservation active ou un seul bail actif par chambre.
- **Signature du bail (EF-34)** : OTP envoyé par SMS et par e-mail, horodaté.
- **Dates** : stockées en UTC, affichées en `Africa/Douala`.

Les valeurs paramétrables (délai de grâce, pénalités, taille des photos, pondérations de la cité) viennent de la configuration, jamais de constantes en dur.

## 7. Conventions de code

### Général
- Vocabulaire métier en français, comme dans le cahier des charges : `Bail`, `Quittance`, `Caution`, `Bailleur`, `Annonce`. Identifiants sans accents (`Echeance`, `etatDesLieux`).
- Termes techniques en anglais quand c'est l'usage (`Controller`, `Repository`, `Mapper`, `store`).
- Noms explicites, fonctions courtes, pas de code mort ni de code commenté.
- Commentaires seulement pour le *pourquoi*, en français.

### Backend (Java 21, Spring Boot 3.5)
- DTO en `record`, validation Bean Validation sur toutes les entrées.
- Erreurs au format `ProblemDetail` (RFC 9457) via `GestionnaireErreurs`, messages en français.
- `@PreAuthorize` sur chaque endpoint (rôles de `Roles`), avec vérification du propriétaire de la ressource.
- Migrations Flyway uniquement (`src/main/resources/db/migration`) ; `ddl-auto=validate`, jamais `update`.
- Configuration externalisée (`application.yml` + variables d'environnement), aucun secret dans le code.
- Toute intégration externe (Mobile Money, SMS, e-mail, cartes) passe par une interface du domaine, avec une implémentation simulée pour DEV et TEST.

### Web (Vue 3)
- `<script setup lang="ts">`, Composition API, Pinia pour l'état partagé.
- Un écran = `src/views/<espace>/<ID><Nom>.vue` + une route nommée par son ID.
- Réutilise les composants de `src/components/` (carte logement, pastille de statut, fenêtre de flux, carte montant) avant d'en créer un.
- Charte : vert `#14764F`, vert foncé `#0D573A`, fond `#EAF5EE`, accent `#F3C96B`, texte `#152A22`, police Inter, thèmes clair et sombre.
- Chaque écran gère ses états chargement, vide et erreur. Paiements : bouton « Réessayer ».
- Accessibilité : champs étiquetés, modales fermables avec Échap.

### Mobile (React Native, Expo)
- TypeScript strict, composants fonctionnels et hooks.
- Un écran = `src/screens/<ID><Nom>.tsx`. Onglets : Catalogue, Visites, Dossier, Paiements, Plus.
- Zones tactiles d'au moins 44 px (`zoneTactileMin`).
- Penser à la 3G : images compressées, pagination, cache local.

### Textes d'interface
- En français, phrases courtes, vocabulaire simple.
- Un même statut porte le même mot partout (« En attente », « Confirmé », « Échec »…).

## 8. Tests

- Chaque PR ajoute ou met à jour les tests de ce qu'elle change.
- **TDD obligatoire** (test écrit avant le code) pour : échéances, pénalités de retard, caution restituée, expiration des réservations, classement de la cité, crédit du solde virtuel, retraits, paiements en échec.
- Backend : JUnit 5 + AssertJ ; Testcontainers pour PostgreSQL/PostGIS, MongoDB, Kafka, Elasticsearch. Pas de H2.
- Web : Vitest ; mobile : Jest ; bout en bout : Cypress et Newman (`tests/`).
- Ne désactive, ne supprime et n'affaiblis jamais un test pour faire passer la CI. Si un test semble faux, signale-le.

## 9. Git

- Branches : `main` (stable), `develop` (intégration), puis une branche par tâche au prénom de son auteur : `<prenom>/<sujet>` pour une fonctionnalité, `<prenom>/fix-<sujet>` pour une correction (par exemple `gildas/paiement-rappel`, `loic/fix-carte-logement`). Prénom en minuscules, sans accent.
- Ne pousse jamais sur `main` ni sur `develop` ; tout passe par une Pull Request relue par un autre membre.
- Commits : `type(portée): résumé en français`, par exemple `feat(paiement): rappel opérateur idempotent`. Types : `feat`, `fix`, `test`, `refactor`, `docs`, `chore`, `ci`.
- PR petites et centrées sur un seul sujet ; la description cite les EF/RG concernées (modèle dans `.github/pull_request_template.md`).
- Ne fais pas de commit ni de push sans qu'on te le demande.

## 10. Sécurité

- Aucun secret, mot de passe, jeton ou clé dans le dépôt. Utilise `.env` (ignoré) et maintiens `.env.example` à jour.
- Pièces d'identité et preuves de propriété : bucket MinIO privé, lisibles seulement par l'administrateur via URL signée.
- Contrôle du type réel et de la taille des fichiers côté serveur (images uniquement, 6 photos max, 5 Mo).
- Ne journalise jamais de numéro Mobile Money complet, de pièce d'identité ni de jeton.

## 11. Ce que l'assistant doit faire

- Rester dans le périmètre demandé (un service, un écran). Pour un changement qui touche plusieurs services, propose d'abord un plan.
- Lire le code existant et suivre ses conventions avant d'en introduire de nouvelles.
- N'ajouter une dépendance qu'avec une justification, et la mentionner.
- Mettre à jour la documentation de `documentation/` dans le même commit quand un contrat, une exigence ou une décision change.
- Signaler ce qui n'a pas été fait ou vérifié, plutôt que de le passer sous silence.
- Répondre en français.

## 12. Propriétaires (pour la revue)

| Zone | Responsable |
| --- | --- |
| Architecture, `backend/commun/`, contrats et schémas, paiement-service, recherche-service, simulateur Mobile Money | Gildas |
| utilisateur-service, logement-service, bail-service | Georges |
| cite-service, écrans G01–G03, coordination | Abigaël |
| frontend-web | Loïc |
| mobile | Patricia |
| gateway, notification-service, maintenance-service, infrastructure, CI/CD, tests de bout en bout | Bertrand |
