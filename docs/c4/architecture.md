# Architecture C4 & Diagramme de Séquence — VoyageCam

## 1. Diagramme C4 — Conteneurs
```mermaid
flowchart TB
    V[Voyageur / Contrôleur / Admin] --> WEB[Web Vue 3 / Nuxt]
    V --> MOB[Mobile Flutter]
    WEB --> GW[API Gateway :8080 - Spring Cloud + JWT Keycloak]
    MOB --> GW

    GW --> AG[agence-service :8081]
    GW --> TR[trajet-service :8082]
    GW --> RE[reservation-service :8083]
    GW --> PA[paiement-service :8084]
    GW --> EM[embarquement-service :8085]

    RE -->|OpenFeign REST| TR
    TR <-->|Lock 10m| REDIS[(Redis)]
    TR -->|DLQ 10m| RMQ[[RabbitMQ]]

    PA -->|paiement.confirme| K[(Kafka)]
    RE -->|billet.emis / annule| K
    TR -->|siege.bloque| K
    EM -->|passager.embarque| K
    K --> RE
    K --> EM
