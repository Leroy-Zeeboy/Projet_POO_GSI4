<<<<<<< HEAD
# VoyageCam — Billetterie, Embarquement et Colis

Plateforme microservices pour les agences de transport interurbain au Cameroun (axes Yaoundé–Douala, Yaoundé–Ebolowa, Douala–Bafoussam).

## 1. Stack technique
- **Backend** : Java 21, Spring Boot 3.5.15, Spring Cloud 2025.0.3 (Gateway, Eureka, Config Server, OpenFeign, Resilience4j)
- **Web & Mobile** : Vue 3 / Nuxt, Flutter (profils Voyageur, Contrôleur hors ligne, Chauffeur)
- **Données & Messagerie** : PostgreSQL (Flyway), Redis, MongoDB, Apache Kafka, RabbitMQ
- **Sécurité & Qualité** : Keycloak (OAuth2 / OIDC, JWT), JUnit 5, Mockito, Testcontainers, JaCoCo ($\ge 80\,\%$), SonarQube, Trivy, OWASP ZAP
- **Conteneurisation & CI/CD** : Docker multi-stage, Docker Compose, Kubernetes, Ansible, GitLab CI (+ miroir GitHub)

## 2. Architecture des microservices
| Service | Port | Responsabilité | Stockage |
| :--- | :--- | :--- | :--- |
| `eureka-server` | `8761` | Annuaire et découverte des services | — |
| `config-server` | `8888` | Configuration centralisée (`dev`, `test`, `prod`) | `infra/config-repo` |
| `api-gateway` | `8080` | Point d'entrée unique, routage, validation JWT Keycloak & RBAC | — |
| `agence-service` | `8081` | Agences, lignes, calculateur de tarifs (pattern *Strategy*) | PostgreSQL |
| `trajet-service` | `8082` | Départs, règle des 30 min, blocage siège Redis (10 min) + DLQ RabbitMQ + `@Version` | PostgreSQL + Redis |
| `reservation-service` | `8083` | Réservations, pattern *State* (`Billet`), QR code signé HMAC | PostgreSQL |
| `paiement-service` | `8084` | `PaiementProvider` (*Strategy*), `Idempotency-Key`, *Circuit Breaker* | PostgreSQL |
| `embarquement-service` | `8085` | Scan QR HMAC hors ligne, sync par lot, clôture du manifeste | PostgreSQL |

## 3. Prérequis d'installation
- **JDK 21** (`openjdk-21-jdk`) & **Maven 3.9+**
- **Docker** & **Docker Compose**
- **Node.js LTS** (pour le front Vue/Nuxt et le mock Prism) & **Flutter SDK**

## 4. Démarrage rapide (5 commandes)
```bash
# 1. Cloner le dépôt et se placer sur develop
git clone git@gitlab.com:voyagecam/voyagecam.git && cd voyagecam
git switch develop

# 2. Démarrer l'infrastructure locale (bases, Kafka, RabbitMQ, Keycloak)
docker compose -f infra/docker-compose.yml up -d

# 3. Compiler et exécuter tous les tests + vérification JaCoCo (>= 80 %)
cd backend && mvn clean verify

# 4. (Optionnel Frontend/Mobile) Lancer le serveur mock OpenAPI sans backend
npx @stoplight/prism-cli mock docs/api/voyagecam-openapi.yaml -p 8080
=======
# VoyageCam — Billetterie, Embarquement & Colis Transport Interurbain

> Projet 5 — Équipe de 3 : **Koji (A: Architecte+Backend)**, **Toi (B: Frontend+Mobile)**, **Bill (C: DevOps+Services légers)**

## 🎯 Objectif

Système complet pour les agences de transport interurbain camerounaises (axes Yaoundé–Douala, Douala–Bafoussam, Yaoundé–Ebolowa) :
- Gestion multi-agences (flottes, lignes, horaires, tarifs)
- Réservation en ligne avec choix du siège + paiement Mobile Money
- Billets électroniques à QR code
- Embarquement par scan (mode hors ligne) + manifeste passagers
- Suivi colis de bout en bout (QR, états, code retrait)
- Suivi GPS temps réel + ETA via Kafka Streams

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        API Gateway (8080)                       │
│                          Spring Cloud Gateway                   │
└─────────────────────────────────────────────────────────────────┘
                                    │
        ┌───────────────┬───────────┼───────────┬───────────────┐
        ▼               ▼           ▼           ▼               ▼
   ┌─────────┐    ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
   │ Agence  │    │ Trajet   │ │Réservation│ │ Paiement │ │Embarquement│
   │ Service │    │ Service  │ │ Service  │ │ Service  │ │ Service  │
   │  (8081) │    │  (8082)  │ │  (8083)  │ │  (8084)  │ │  (8085)  │
   └────┬────┘    └────┬─────┘ └────┬─────┘ └────┬─────┘ └────┬─────┘
        │              │            │            │            │
        ▼              ▼            ▼            ▼            ▼
   ┌─────────────────────────────────────────────────────────────────┐
   │                    Kafka (événements métier)                    │
   │  siege.bloque • billet.emis • passager.embarque • colis.statut  │
   │                    bus.position → Kafka Streams                 │
   └─────────────────────────────────────────────────────────────────┘
                                    │
        ┌───────────────┬───────────┼───────────┬───────────────┐
        ▼               ▼           ▼           ▼               ▼
   ┌──────────┐    ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
   │ Colis    │    │Géolocal. │ │Notif.    │ │ Keycloak │ │ Eureka   │
   │ Service  │    │ Service  │ │ Service  │ │ (8180)   │ │ (8761)   │
   │  (8086)  │    │ (8087)   │ │ (8088)   │ │          │ │          │
   └──────────┘    └──────────┘ └──────────┘ └──────────┘ └──────────┘
```

## 👥 Rôles & Périmètres

| Rôle | Membre | Responsabilités |
|------|--------|-----------------|
| **A — Architecte + Backend** | **Koji** | Fondations, contrats OpenAPI, services cœur (agence, trajet, réservation, paiement, embarquement), Gateway/Eureka/Config, intégration, diagrammes C4 |
| **B — Frontend + Mobile** | **Toi** | Web Nuxt (voyageur + back-office), Mobile Flutter (3 profils: voyageur/contrôleur/chauffeur), Keycloak, tests Vitest/Cypress/Flutter |
| **C — DevOps + Services légers** | **Bill** | Docker Compose, CI/CD GitLab, K8s blue/green, Ansible, monitoring, services légers (notification, géolocalisation, colis) |

## 🛠️ Stack Technique

| Domaine | Technologie |
|---------|-------------|
| **Backend** | Java 21, Spring Boot 3, Spring Cloud (Gateway, Eureka, Config, OpenFeign), Resilience4j, Spring Data JPA+Flyway, Spring Data Redis, Spring Kafka, Spring AMQP, ZXing (QR), springdoc-openapi |
| **Web** | Vue 3, Nuxt 3, Pinia, Leaflet/OpenStreetMap, keycloak-js, Vitest, Cypress, TailwindCSS |
| **Mobile** | Flutter 3.24+, Riverpod, go_router, flutter_appauth (Keycloak PKCE), geolocator, mobile_scanner, Drift (SQLite offline) |
| **Bases** | PostgreSQL (agence, trajet, réservation, paiement, embarquement), MongoDB (colis, géolocalisation), Redis (notification, cache sièges) |
| **Messaging** | Kafka (événements métier), RabbitMQ (files travail: expiration sièges, SMS) |
| **Sécurité** | Keycloak (OAuth2/OIDC, JWT, PKCE), rôles: VOYAGEUR, GUICHETIER, CONTROLEUR, CHAUFFEUR, ADMIN_AGENCE, SUPER_ADMIN |
| **Infra** | Docker multi-stage, Docker Compose (DEV), Kubernetes k3s/Minikube (PROD), Traefik, Ansible |
| **CI/CD** | GitLab CI (build, lint, test, SonarQube, Docker, deploy TEST, review env par MR) |
| **Tests** | JUnit 5, Mockito, Testcontainers, Spring Cloud Contract, JaCoCo (≥80%), Vitest, Cypress, flutter_test, integration_test, Newman, k6 (300 achats/70 sièges) |
| **Observabilité** | Prometheus + Grafana, ELK, SonarQube, Trivy, OWASP ZAP |

## 🚀 Démarrage Rapide

### Prérequis
- Docker & Docker Compose
- Node.js 20+ (pour web)
- Flutter 3.24+ (pour mobile)
- Java 21 + Maven (pour backend - géré par Koji/Bill)

### 1. Infrastructure (fourni par Bill)
```bash
cd infra
docker compose up -d
# Lance : PostgreSQL, MongoDB, Redis, Kafka, RabbitMQ, Keycloak, Prometheus, Grafana, MinIO, Mailhog
```

### 2. Keycloak
- Accéder à http://localhost:8180 (admin/admin)
- Realm `voyagecam` déjà importé avec clients et utilisateurs de test
- Users : `voyageur1`/`test123`, `guichetier1`/`test123`, `controleur1`/`test123`, `chauffeur1`/`test123`, `admin1`/`test123`

### 3. Web (Ton périmètre)
```bash
cd web
cp .env.example .env  # Configurer NUXT_PUBLIC_API_BASE, KEYCLOAK_URL, etc.
npm install
npm run dev           # http://localhost:3000
npm run mock:api      # Serveur factice Prism sur port 4010 (depuis docs/api/)
npm run test:unit     # Vitest
npm run test:e2e      # Cypress
```

### 4. Mobile (Ton périmètre)
```bash
cd mobile
flutter pub get
flutter run           # Device/émulateur
flutter test          # Tests unitaires/widget
flutter test integration_test/app_test.dart  # Tests d'intégration
```

## 📁 Structure du Monorepo

```
voyagecam/
├── docs/
│   ├── api/              # OpenAPI YAML (fourni par Koji)
│   ├── events/           # Fiches événements Kafka/RabbitMQ
│   ├── c4/               # Diagrammes C4 (Koji)
│   └── originals/        # Documents sources (PDF, DOCX)
├── infra/
│   ├── docker-compose.yml
│   ├── keycloak/realm-export.json
│   ├── prometheus/
│   ├── grafana/
│   ├── rabbitmq/
│   └── init-multiple-dbs.sh
├── backend/              # Géré par Koji (A)
│   ├── pom.xml           # Parent POM
│   ├── platform/         # Gateway, Eureka, Config Server
│   └── services/         # 8 microservices
├── web/                  # TON DOSSIER (B)
│   ├── app/
│   │   ├── pages/        # Voyageur + Back-office
│   │   ├── components/
│   │   ├── composables/  # useAuth, useApi
│   │   ├── stores/       # Pinia (auth, reservation)
│   │   └── utils/        # Types, api-client généré
│   ├── tests/
│   │   ├── unit/         # Vitest
│   │   └── e2e/          # Cypress
│   └── package.json
├── mobile/               # TON DOSSIER (B)
│   ├── lib/
│   │   ├── core/         # Config, theme, router, auth, offline
│   │   ├── features/
│   │   │   ├── voyageur/ # Recherche, siège, paiement, billet, suivi
│   │   │   ├── controleur/ # Scan hors ligne, sync
│   │   │   └── chauffeur/ # GPS 30s
│   │   └── shared/
│   ├── test/             # flutter_test
│   └── integration_test/
├── .gitlab-ci.yml        # Fourni par Bill (C)
├── CODEOWNERS
└── README.md
```

## 🔄 Workflow Git (GitFlow)

```bash
# Branches principales
main        # Stable, tags v0.x.x
develop     # Intégration (MR only, pipeline verte)

# Branches de travail
feature/<zone>-<sujet>    # Ex: feature/web-recherche-departs
bugfix/...                # Sur develop
hotfix/...                # Sur main

# Règles
- Pas de push direct sur main/develop
- MR obligatoire, approuvée par Koji (A), pipeline verte
- Commits conventionnels: feat(web): ..., test(mobile): ...
- TDD visible: commit test AVANT commit code
- Pas de squash (historique préservé)
```

## 📦 Cycles d'Intégration (Tranches)

| Tranche | Fonctionnalité | Validé quand |
|---------|---------------|--------------|
| **0** | Fondations: charte, dépôt, POM, Gateway, Eureka, Config, Keycloak, Docker Compose, Nuxt/Flutter squelettes, login Keycloak | Les 3 lancent le projet en local, se connectent |
| **1** | Agences, lignes, départs, recherche | Admin crée ligne/départ → voyageur trouve places dispo |
| **2** | **CŒUR**: Réservation, paiement, billet QR, expiration siège | Achat complet sans double vente, siège libéré après 10 min |
| **3** | Embarquement, manifeste (scan hors ligne) | Billet scanné hors ligne accepté 1×, manifeste complet |
| **4** | Colis (enregistrement, suivi, retrait) | Colis DEPOSE→CHARGE→ARRIVE→REMIS avec code |
| **5** | GPS temps réel, dashboard, ETA | Position bus sur carte + ETA |
| **6** | Durcissement, livrables prof, démo | Tous livrables prêts, démo répétée |

> **Règle**: Si temps manque, sacrifier dernières tranches, jamais la qualité des premières.

## 🧪 Stratégie de Tests

| Type | Outil | Qui | Couverture |
|------|-------|-----|------------|
| Unitaires (métier) | JUnit 5 + Mockito | Koji, Bill | TDD, avant chaque code |
| Intégration (vraies bases) | Testcontainers (PG, Redis, Kafka) | Koji, Bill | Par service, dans pipeline |
| Contrat entre services | Spring Cloud Contract + OpenAPI | Koji | À chaque changement contrat |
| **Couverture** | **JaCoCo** | **Pipeline (Bill)** | **≥ 80% bloquant** |
| Web composants | Vitest | **Toi (B)** | À chaque tranche |
| Web parcours (E2E) | Cypress | **Toi (B)** | À chaque tranche |
| Mobile | flutter_test, integration_test | **Toi (B)** | À chaque tranche |
| API bout en bout | Newman (Postman) | Bill | En TEST après déploiement |
| Charge/concurrence | **k6: 300 achats/70 sièges** | Bill | Tranche 2 + fin projet |
| Sécurité | SonarQube, Dependency-Check, Trivy, ZAP | Bill | Dans pipeline |

## 📋 Definition of Done (par MR)

- [ ] Test écrit **avant** le code (historique visible: rouge → vert → refactor)
- [ ] Tous tests passent (Vitest + Cypress + flutter_test + integration_test)
- [ ] Couverture ≥ 80% (bloquant en pipeline)
- [ ] API respecte contrat OpenAPI (ou contrat modifié avec accord de tous)
- [ ] Erreurs utilisent format/codes communs (`SIEGE_DEJA_BLOQUE`, `DEPART_FERME`...)
- [ ] Service démarre avec Docker Compose, répond sur `/actuator/health`
- [ ] README/doc du service à jour

## 📦 Livrables Prof (Section 9 charte)

| Livrable | Responsable | Deadline |
|----------|-------------|----------|
| Dépôt Git (GitFlow, commits conventionnels, MR) | Koji (règles) · Tous | Tranche 0 |
| README installation | Koji, relu par **Toi & Bill** | Tranche 0, maj chaque tranche |
| Diagrammes C4 & séquence | Koji | Tranche 6 (premiers dès tranche 1) |
| `.gitlab-ci.yml` complet | Bill | Base tranche 0, complet tranche 6 |
| Playbooks Ansible | Bill | Tranche 6 |
| Rapport SonarQube | Bill | Tranche 6 |
| Rapport ZAP | Bill | Tranche 3 + 6 |
| Rapports tests (couverture, k6) | Bill (Koji, **Toi** fournissent tests) | Tranche 2 + 6 |
| **Démonstration soutenance** | **Les trois** | Répétée fin tranche 6 |

## 🔐 Variables d'Environnement

### Web (`.env`)
```bash
NUXT_PUBLIC_API_BASE=http://localhost:8080/api/v1
NUXT_PUBLIC_MOCK_API_BASE=http://localhost:4010
NUXT_PUBLIC_USE_MOCK=true
NUXT_PUBLIC_KEYCLOAK_URL=http://localhost:8180
NUXT_PUBLIC_KEYCLOAK_REALM=voyagecam
NUXT_PUBLIC_KEYCLOAK_CLIENT_ID=voyagecam-web
```

### Mobile (`--dart-define` ou `.env`)
```bash
API_BASE_URL=http://10.0.2.2:8080/api/v1
MOCK_API_BASE_URL=http://10.0.2.2:4010
USE_MOCK_API=true
KEYCLOAK_URL=http://10.0.2.2:8180
KEYCLOAK_REALM=voyagecam
KEYCLOAK_CLIENT_ID=voyagecam-mobile
```

## 📚 Documentation Utile

- [Charte technique complète](docs/charte.md) — Ce document en version texte
- [Contrats API](docs/api/) — OpenAPI YAML par service
- [Événements Kafka/RabbitMQ](docs/events/) — Fiches par topic/queue
- [Diagrammes C4](docs/c4/) — Architecture, conteneurs, composants

## 🤝 Communication

- **Blocage/retard/changement contrat** : Message dans le groupe **le jour même** (règle #10)
- **MR** : Petite (une fonctionnalité), relecture rapide par Koji
- **Conflits évités** : Chacun dans son dossier (`web/`, `mobile/`, `backend/`, `infra/`)
- **Fichiers partagés** (POM, docker-compose, docs/api) : MR dédiée annoncée

---

**Équipe** : Koji (A) • **Toi (B)** • Bill (C)  
**Projet** : VoyageCam — Projet 5 POO  
**Stack** : Spring Boot 3 • Vue 3/Nuxt • Flutter • Kafka • RabbitMQ • Docker • GitLab CI
>>>>>>> origin/future/tranche-0-foundations
