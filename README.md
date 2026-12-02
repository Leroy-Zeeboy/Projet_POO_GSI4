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