# VoyageCam — Billetterie, embarquement et colis

Plateforme microservices pour agences de transport interurbain (Java 21 / Spring Boot 3, Vue.js / Nuxt, Flutter, Kafka, RabbitMQ, Keycloak).

## Structure du dépôt
- `docs/` : charte technique, contrats OpenAPI (`api/`), événements (`events/`), diagrammes (`c4/`)
- `infra/` : Docker Compose, export Keycloak, Kubernetes, Ansible
- `backend/` : socle Spring Cloud (`platform/`) et microservices métier (`services/`)
- `web/` : application web Vue 3 / Nuxt
- `mobile/` : application mobile Flutter (voyageur, contrôleur, chauffeur)

## Démarrage rapide (Tranche 0)
1. `git clone git@gitlab.com:voyagecam/voyagecam.git && cd voyagecam`
2. `git switch develop`
3. `docker compose -f infra/docker-compose.yml up -d`
