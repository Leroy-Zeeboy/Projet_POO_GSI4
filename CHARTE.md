# Charte Technique & Répartition des Rôles — VoyageCam

> Document de référence pour l'équipe : **Koji (A)**, **Toi (B)**, **Bill (C)**
> Extrait de la charte officielle (Projet 5 POO)

---

## 👥 Équipe & Rôles

| Rôle | Membre | Périmètre |
|------|--------|-----------|
| **A — Architecte + Backend** | **Koji** | Architecture globale, contrats OpenAPI, services cœur (agence, trajet, réservation, paiement, embarquement), Gateway/Eureka/Config, intégration, diagrammes C4 |
| **B — Frontend + Mobile** | **Toi** | Web Nuxt (voyageur + back-office), Mobile Flutter (3 profils: voyageur/contrôleur/chauffeur), Keycloak, tests Vitest/Cypress/Flutter |
| **C — DevOps + Services légers** | **Bill** | Docker Compose, CI/CD GitLab, K8s blue/green, Ansible, monitoring, services légers (notification, géolocalisation, colis) |

---

## 🏗️ Architecture Cible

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

---

## 🛠️ Stack Technique Validée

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

---

## 📦 Tranches du Projet

### Tranche 0 — Fondations (Semaine 1) ✅ **TERMINÉE**
- [x] Structure monorepo (docs, infra, backend, web, mobile)
- [x] Docker Compose complet (PostgreSQL, MongoDB, Redis, Kafka, RabbitMQ, Keycloak, Prometheus, Grafana, MinIO, Mailhog)
- [x] Keycloak realm `voyagecam` avec 3 clients (web PKCE, mobile PKCE, backend bearer-only), 6 rôles, 5 utilisateurs test
- [x] GitLab CI/CD 8 stages (validate, build, test, quality, security, docker, deploy-test, deploy-prod)
- [x] Scaffolding Web Nuxt 3 : pages, composables, stores Pinia, types TS, tests Vitest + Cypress
- [x] Scaffolding Mobile Flutter : 3 profils (voyageur/contrôleur/chauffeur), Riverpod, go_router, offline Drift/SQLite, Keycloak PKCE
- [x] Tests k6 : 300 VUs concurrent sur 70 sièges, zéro double vente
- [x] Monitoring : Prometheus scrape configs + Grafana dashboard JVM/HTTP/DB

### Tranche 1 — Cœur Métier (Semaines 2-3) 🔄 **EN ATTENTE**
**Koji (A) — Livrables :**
- [ ] Contrats OpenAPI : `docs/api/agence.yaml`, `docs/api/trajet.yaml`
- [ ] Services Agence + Trajet (CRUD, recherche, disponibilités)
- [ ] Gateway + Eureka + Config Server
- [ ] Diagrammes C4 (contexte, conteneur)

**Bill (C) — Livrables :**
- [ ] Fiches événements Kafka/RabbitMQ dans `docs/events/`
- [ ] Docker Compose finalisé (si ajustements)

**Toi (B) — Livrables :**
- [ ] Page recherche départs (Web + Mobile) contre mock Prism
- [ ] Sélection siège avec optimiste locking (10 min Redis + RabbitMQ TTL)
- [ ] Auth Keycloak intégrée (login, refresh, roles guards)

### Tranche 2 — Réservation & Paiement (Semaines 4-5)
**Koji (A) :**
- [ ] Service Réservation (bloquer siège 10 min, créer réservation idempotente)
- [ ] Service Paiement (Mobile Money MTN/Orange, webhook, réconciliation)
- [ ] Événements Kafka : `siege.bloque`, `reservation.creee`, `paiement.reussi/echec`

**Toi (B) :**
- [ ] Flux réservation complet Web + Mobile (siège → passager → paiement → billet)
- [ ] Page billet avec QR code (Web + Mobile)
- [ ] Tests E2E Cypress + integration_test Flutter

### Tranche 3 — Embarquement & Colis (Semaines 6-7)
**Koji (A) :**
- [ ] Service Embarquement (scan QR, manifeste, mode dégradé)
- [ ] Service Colis (CRUD, états, QR, code retrait)
- [ ] Événements : `passager.embarque`, `colis.statut.change`

**Toi (B) :**
- [ ] Mobile Contrôleur : scan hors ligne (Drift) + sync arrière-plan
- [ ] Mobile Chauffeur : envoi GPS 30s + cache local
- [ ] Back-office guichetier : gestion départs, passagers, colis

### Tranche 4 — Suivi & Durcissement (Semaines 8-9)
**Koji (A) :**
- [ ] Service Géolocalisation + Kafka Streams (position bus → ETA)
- [ ] Service Notification (email/SMS via RabbitMQ)
- [ ] Tests contrat Spring Cloud Contract

**Bill (C) :**
- [ ] K8s manifests (Helm/Kustomize) + blue/green
- [ ] Ansible playbooks (VM → k3s)
- [ ] Observabilité complète (ELK, alerting, dashboards métier)

**Toi (B) :**
- [ ] Page suivi bus temps réel (Leaflet + WebSocket/SSE)
- [ ] PWA mobile (offline, installable)
- [ ] Tests charge k6 (critères: p95 < 500ms, 0 double vente)

---

## 🔄 Workflow Git & CI/CD

### Branches (GitFlow léger)
- `main` : production uniquement (tags `v*`)
- `develop` : intégration continue
- `feature/*` : une feature = une branche depuis `develop`
- `hotfix/*` : depuis `main` pour correctifs urgents

### Merge Requests
- **Obligatoire** : MR vers `develop` (pas de push direct)
- **Reviews** : 1 approval minimum (voir CODEOWNERS)
- **CI verte** : tous les stages passent
- **Pas de squash** : conserve l'historique propre
- **Conventional Commits** : `feat:`, `fix:`, `chore:`, `docs:`, `test:`, `refactor:`

### Pipeline par MR (Review Apps)
- Déploiement automatique namespace `review-{MR_ID}`
- URL : `https://review-{MR_ID}.voyagecam.local`
- Nettoyage manuel via job `stop:review:app`

---

## 🧪 Standards de Tests (OBLIGATOIRES)

| Niveau | Outil | Couverture | Bloquant |
|--------|-------|------------|----------|
| **Unitaire** | JUnit 5 / Vitest / flutter_test | ≥ 80% | ✅ Oui (pipeline) |
| **Intégration** | Testcontainers / Cypress / integration_test | Scénarios critiques | ✅ Oui |
| **Contrat** | Spring Cloud Contract | APIs inter-services | ✅ Oui |
| **Charge** | k6 | 300 VUs / 70 sièges | ✅ Oui (0 double vente) |
| **Sécurité** | OWASP ZAP, Trivy, Dependency Check | Vulnérabilités HIGH/CRITICAL | ✅ Oui |

### Règle TDD
> **Test d'abord, code après.** Tout commit de fonctionnalité doit être précédé ou accompagné de son test.

---

## 📋 Definition of Done (DoD)

Une tâche est **DONE** seulement si :
- [ ] Code écrit + tests unitaires ≥ 80%
- [ ] Tests d'intégration passent
- [ ] Build CI verte (tous stages)
- [ ] MR revue + approuvée (CODEOWNERS)
- [ ] Documentation mise à jour (README, OpenAPI, événements)
- [ ] Pas de régression SonarQube (quality gate)
- [ ] Déployé sur environnement TEST (review app ou develop)

---

## 📞 Communication & Rituels

| Rituel | Fréquence | Participants |
|--------|-----------|--------------|
| Daily standup | Quotidien 15 min | Koji, Toi, Bill |
| Refinement | Hebdo 1h | Koji, Toi, Bill |
| Demo / Review | Fin de tranche | Équipe + PO |
| Rétrospective | Fin de tranche | Équipe |

### Canaux
- **GitLab** : Issues, MR, CI/CD, Wiki
- **Slack/Discord** : `#voyagecam-dev` (alertes CI, questions rapides)
- **Confluence/Notion** : Architecture decisions (ADR), specs détaillées

---

## 🎯 Critères de Succès Projet

1. **Fonctionnel** : Tous les parcours utilisateur (voyageur, guichetier, contrôleur, chauffeur, admin) opérationnels
2. **Performance** : k6 300 achats/70 sièges → 0 double vente, p95 < 500ms
3. **Qualité** : SonarQube Quality Gate verte, 0 fail sécurité HIGH/CRITICAL
4. **Déploiement** : Blue/green PROD sans downtime, rollback < 5 min
5. **Observabilité** : Dashboards Grafana métier + technique, alerting configuré

---

## 📎 Documents Sources

- `docs/originals/VoyageCam_Charte_et_Repartition.pdf` — Charte complète (13 pages)
- `docs/originals/Projets POO.docx` — Sujet complet avec tous les projets
- `docs/originals/Image collée.png` — Répartition visuelle des rôles

---

*Dernière mise à jour : 2026-11-29 — Tranche 0 validée, prêt pour Tranche 1*