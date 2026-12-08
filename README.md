# LogeCampus

Plateforme de recherche, de réservation et de gestion des logements étudiants au Cameroun : catalogue public, inscription étudiante de 500 FCFA par Mobile Money, bailleurs vérifiés, réservation par caution, bail numérique, loyers et retraits, maintenance et cité universitaire.

Projet 8 — ESTLC, Université d'Ebolowa · Équipe : Abigaël, Gildas, Georges, Loïc, Patricia, Bertrand · 1er au 7 décembre 2026.

## Architecture

8 microservices Spring Boot derrière Spring Cloud Gateway, un site Vue 3 et une application React Native (Expo).
Kafka pour les événements métier (schémas dans Apicurio Registry), RabbitMQ pour les tâches, Keycloak pour les identités.

| Composant | Dossier | Port | Propriétaire |
| --- | --- | --- | --- |
| Passerelle | `backend/gateway` | 8080 | Bertrand |
| utilisateur-service | `backend/utilisateur-service` | 8081 | Georges |
| logement-service | `backend/logement-service` | 8082 | Georges |
| recherche-service | `backend/recherche-service` | 8083 | Gildas |
| bail-service | `backend/bail-service` | 8084 | Georges |
| paiement-service | `backend/paiement-service` | 8085 | Gildas |
| maintenance-service | `backend/maintenance-service` | 8086 | Bertrand |
| cite-service | `backend/cite-service` | 8087 | Abigaël |
| notification-service | `backend/notification-service` | 8088 | Bertrand |
| Simulateur Mobile Money | `infrastructure/momo-simulateur` | 8090 | Gildas |
| Site web | `frontend-web` | 5173 | Loïc |
| Application mobile | `mobile` | Expo | Patricia |

Détail : [documentation/architecture.md](documentation/architecture.md).

## Démarrage rapide

Prérequis : voir [REQUIREMENTS.md](REQUIREMENTS.md).

```bash
# 1. Configuration locale
cp .env.example .env   # puis remplir les secrets (mots de passe, MOMO_SECRET) ; .env n'est jamais versionné

# 2. Socle : bases, Kafka, Apicurio, RabbitMQ, Keycloak, MinIO, Consul, Elasticsearch, Mailpit, simulateur
make socle

# 3. Backend
make backend                                   # build + tests de tous les modules
mvn -f backend/pom.xml -pl paiement-service spring-boot:run

# 4. Web
cd frontend-web && npm ci && npm run dev       # http://localhost:5173

# 5. Mobile
cd mobile && npm ci && npm start          # serveur Expo sur le port 8089 (8081 pris par utilisateur-service)
```

Chaque service expose sa documentation d'API sur `http://localhost:<port>/swagger-ui.html` et sa santé sur `/actuator/health`.

## Organisation du dépôt

```
backend/          Maven multi-modules (commun, gateway, 8 services)
frontend-web/     Vue 3 + Vite + Pinia + TypeScript
mobile/           React Native (Expo) + TypeScript
infrastructure/   Docker Compose (DEV/TEST/PROD), Keycloak, Kafka, simulateur Mobile Money, Ansible
documentation/             Cahier des charges, interfaces, architecture, événements, planning, charte, UML, ADR
tests/            Newman, Cypress, JMeter
.github/          CI et modèles de PR et de tâches
```

## Documentation

Tout est dans [documentation/](documentation/README.md), en Markdown :

- [Cahier des charges](documentation/cahier-des-charges.md) — exigences EF et règles RG
- [Interfaces](documentation/interfaces.md) — 32 écrans et parcours
- [Architecture](documentation/architecture.md) et [événements](documentation/evenements.md)
- [Répartition des tâches](documentation/repartition-taches.md) — sprints S0 à S6
- [Charte d'équipe](documentation/charte-equipe.md)

## Contribuer

1. Une branche par tâche, au prénom de l'auteur : `gildas/paiement-rappel`, `loic/fix-carte-logement`.
2. Pull Request vers `develop`, relue par un autre membre, CI verte (modèle de PR fourni).
3. Commits `type(portée): résumé`, par exemple `feat(paiement): rappel opérateur idempotent`.

Les assistants IA suivent [AGENTS.md](AGENTS.md), qui fait foi. Claude Code le charge via [CLAUDE.md](CLAUDE.md) ; Cursor lit `.cursorrules`, copie intégrale générée par `make regles-ia`.
