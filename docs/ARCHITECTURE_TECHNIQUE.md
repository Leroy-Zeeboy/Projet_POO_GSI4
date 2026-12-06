# Documentation Technique - EtatCivilPlus

## 1. Vue d'ensemble de l'architecture

EtatCivilPlus est une plateforme de microservices pour la gestion de l'état civil, construite avec **Spring Boot 4**, **Java 21** et **Spring Cloud 2026.0.0**.

### 1.1 Architecture hexagonale des services métier

Chaque service métier sépare désormais ses ports applicatifs des adaptateurs techniques :

```text
infrastructure/adapter/in/rest, messaging      Adaptateurs entrants
                 │
                 ▼
          application/port/in                  Cas d'utilisation exposés
                 │
                 ▼
            application/service                Orchestration métier
                 │
                 ▼
          application/port/out                 Besoins exprimés par le métier
                 ▲
                 │
 infrastructure/adapter/out                    Adaptateurs sortants
 persistence, feign, redis, elasticsearch,
 pdfbox, messaging, storage
```

- Les objets métier sont regroupés sous `domain/model`; les règles métier qui ne dépendent pas des cas d'utilisation ont vocation à rester dans le domaine.
- Les contrôleurs et listeners convertissent les protocoles d'entrée en appels de ports entrants.
- Les services applicatifs dépendent des ports sortants, jamais directement des clients Feign, des dépôts Spring Data, de Redis, de MinIO, de PDFBox ou de l'Outbox.
- Les ports sortants sont implémentés par les adaptateurs du service. Les interfaces Spring Data se trouvent sous `infrastructure/adapter/out/persistence`; elles étendent le port applicatif et délèguent l'accès à la base à Spring Data.
- Les contrats de messages entrants sont convertis en commandes applicatives par les listeners, plutôt que de faire entrer `BusinessEvent` ou `BusinessCommand` dans les cas d'utilisation.
- Les cas d'utilisation sont injectés par constructeur et leur dépendance aux adaptateurs est remplacée par des ports, ce qui facilite les tests unitaires avec des doublures.

Les modèles de plusieurs services restent annotés JPA. Le port masque Spring Data, mais ces modèles ne sont donc pas encore indépendants de JPA : séparer les entités de persistance des objets métier est nécessaire si l'exigence impose un domaine sans dépendance ORM.

### Schéma général

```
CLIENTS --> API GATEWAY (8080) --> [acte(8081), citoyen(8082), declaration(8083),
                                   document(8084), paiement(8085), verification(8086),
                                   audit(8087), referentiel(8088), notification(8089)]

CONFIG SERVER (8888)  <-- config-repo/  <-- chaque service charge sa config
DISCOVERY SERVER (8761) <-- Eureka <-- chaque service s'enregistre
```

## 2. Logique de Routage de l'API Gateway

### Fichier : `platform/api-gateway/src/main/java/com/example/apigateway/ApiGatewayApplication.java`

Le gateway utilise **Spring Cloud Gateway** avec un `RouteLocator` bean qui définit les routes de manière programmatique :

```java
@Bean
public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
    return builder.routes()
        .route("actes",       r -> r.path("/api/actes/**").uri("lb://acte-service"))
        .route("citoyens",    r -> r.path("/api/citoyens/**").uri("lb://citoyen-service"))
        .route("declarations",r -> r.path("/api/declarations/**").uri("lb://declaration-service"))
        .route("documents",   r -> r.path("/api/documents/**").uri("lb://document-service"))
        .route("paiements",   r -> r.path("/api/paiements/**").uri("lb://paiement-service"))
        .route("verifications",r-> r.path("/api/verifications/**").uri("lb://verification-service"))
        .route("audit",       r -> r.path("/api/audit/**").uri("lb://audit-service"))
        .route("referentiels",r -> r.path("/api/referentiels/**").uri("lb://referentiel-service"))
        .route("notifications",r-> r.path("/api/notifications/**").uri("lb://notification-service"))
        .build();
}
```

### Comment fonctionne le routage :

| Étape | Description |
|-------|-------------|
| 1. Requête client | `GET http://localhost:8080/api/actes/1` arrive au Gateway |
| 2. Prédicat de chemin | Le gateway vérifie si le path correspond à `/api/actes/**` |
| 3. Résolution Eureka | `lb://acte-service` est résolu via Eureka Discovery Client |
| 4. Load balancing | Spring Cloud LoadBalancer répartit la charge entre instances |
| 5. Transfert | La requête est transférée vers `acte-service` sur le port résolu |
| 6. Réponse | Le service répond, le gateway relaye la réponse au client |

### Préfixe URI `lb://`
- `lb://` = **Load Balancer** : le gateway utilise Eureka pour découvrir l'instance et appliquer le load balancing
- Sans `lb://`, il faudrait une URL fixe en dur

## 3. Communication entre les composants

### 3.1 Eureka (Service Discovery)

```
Service ──(enregistrement + heartbeat 30s)──► Eureka Server (8761)
                                              ▲
                                              │ discovery query
Gateway ◄─────────────────────────────────────┘
  "Où est acte-service ?"
```

- Chaque service métier s'enregistre auprès d'Eureka au démarrage (`@EnableDiscoveryClient`)
- Envoi de heartbeat toutes les 30 secondes
- Le gateway interroge Eureka pour résoudre les noms de services (`lb://nom-service`)

### 3.2 Config Server (Configuration centralisée)

```
Service (démarrage) ──(bootstrap)──► Config Server (8888)
                                        │
                                        │ lit depuis Git
                                        ▼
                                    config-repo/
                                    *.yml
```

**Flux de démarrage d'un service :**
1. `bootstrap.yml` est chargé en premier (phase de bootstrap Spring)
2. Il contient `spring.config.import: "optional:configserver:"` → le service contacte le Config Server
3. Le Config Server lit les fichiers YAML dans `config-repo/`
4. Les propriétés sont injectées dans le contexte Spring du service
5. Puis `application.yml` local est chargé (override possible)

### 3.3 OAuth2 Resource Server (Sécurité)

L'API Gateway et les services utilisent `spring-boot-starter-oauth2-resource-server` pour valider les JWT émis par Keycloak :

```
Client ──(Bearer Token JWT)──► API Gateway ──(validation)──► Keycloak
                                    │
                                    │ (si valide, forward)
                                    ▼
                              Microservice cible
```

- Le gateway valide le JWT avant de router
- Chaque service peut aussi valider indépendamment le token

### 3.4 Messagerie asynchrone (Kafka & RabbitMQ)

| Service | Kafka (topics) | RabbitMQ (queues) |
|---------|---------------|-------------------|
| acte-service | sujet-actes | file-attente-actes |
| citoyen-service | sujet-citoyens | - |
| declaration-service | sujet-declarations | file-attente-declarations |
| document-service | sujet-documents | file-attente-documents |
| paiement-service | sujet-paiements | file-attente-paiements |
| verification-service | sujet-verifications | - |
| audit-service | sujet-audit | - |
| referentiel-service | sujet-referentiels | - |
| notification-service | - | file-attente-notifications |

### 3.5 Stockage de données

| Service | Base de données |
|---------|----------------|
| acte-service | PostgreSQL / H2 (dev) |
| citoyen-service | PostgreSQL / H2 (dev) |
| declaration-service | PostgreSQL / H2 (dev) |
| document-service | MinIO (fichiers) |
| paiement-service | PostgreSQL / H2 (dev) |
| verification-service | Redis (cache) |
| audit-service | Elasticsearch |
| referentiel-service | PostgreSQL / H2 (dev) |
| notification-service | MongoDB |
---

## 4. Fichiers de configuration YAML

### 4.1 `config-repo/application.yml` — Propriétés communes

```yaml
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
    instance-id: ${spring.application.name}:${random.value}

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics

spring:
  cloud:
    config:
      uri: ${CONFIG_SERVER_URI:http://localhost:8888}
```

**Rôle :** Définit l'URL d'Eureka, l'exposition des Actuator endpoints, et l'URI du Config Server (surchargeable via variable d'environnement `CONFIG_SERVER_URI`).

### 4.2 `config-repo/application-dev.yml` — Profil développement

```yaml
spring:
  h2:
    console:
      enabled: true
  jpa:
    show-sql: true
    hibernate:
      ddl-auto: create-drop
    database-platform: org.hibernate.dialect.H2Dialect
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password:

logging:
  level:
    root: INFO
    com.example: DEBUG

server:
  port: 0
```

**Rôle :** Active la console H2, le SQL debug, et un port aléatoire (`port: 0`) pour les tests d'intégration. Activation avec `--spring.profiles.active=dev`.

### 4.3 `config-repo/*-service.yml` — Configuration par service

Chaque fichier contient :
- `server.port` : port d'écoute du service
- `spring.datasource.*` : connexion PostgreSQL (variables d'environnement pour credentials)
- `spring.kafka.*` : brokers Kafka et group-id
- `spring.rabbitmq.*` : connexion RabbitMQ
- `topics.*` / `queues.*` : noms des topics/queues spécifiques
- Pour document-service : configuration MinIO
- Pour verification-service : configuration Redis
- Pour audit-service : configuration Elasticsearch
- Pour notification-service : configuration MongoDB

**Exemple (acte-service.yml) :**
```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:postgresql://${POSTGRES_HOST:localhost}:${POSTGRES_PORT:5432}/${POSTGRES_DB:etatcivil}
    username: ${POSTGRES_USER:etatcivil}
    password: ${POSTGRES_PASSWORD:etatcivil}
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
    consumer:
      group-id: acte-service
  rabbitmq:
    host: ${RABBITMQ_HOST:localhost}

topics:
  actes: sujet-actes

queues:
  actes: file-attente-actes
```

### 4.4 `application.yml` local de chaque service — Minimal

```yaml
spring:
  application:
    name: acte-service
  config:
    import: "optional:configserver:"
```

**Rôle :** Définit uniquement le nom du service et l'import optionnel du Config Server. Toute la configuration vient du `config-repo/`.

### 4.5 `bootstrap.yml` de chaque service

Identique à `application.yml` local, chargé au démarrage (phase bootstrap de Spring Cloud Config).

### 4.6 `platform/config-server/src/main/resources/application.yml`

```yaml
spring:
  application:
    name: config-server
  cloud:
    config:
      server:
        git:
          uri: file:///.../config-repo
          default-label: main

server:
  port: 8888

management:
  endpoints:
    web:
      exposure:
        include: health,info
```

**Rôle :** Configure le Config Server pour servir les fichiers depuis `config-repo/` en local.

### 4.7 `platform/discovery-server/src/main/resources/application.yml`

```yaml
spring:
  application:
    name: discovery-server
  config:
    import: "optional:configserver:"

server:
  port: 8761

eureka:
  client:
    register-with-eureka: false
    fetch-registry: false
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    hostname: localhost

management:
  endpoints:
    web:
      exposure:
        include: health,info
```

**Rôle :** Configure Eureka Server en mode standalone (pas d'enregistrement自己).

### 4.8 `platform/api-gateway/src/main/resources/application.yml`

```yaml
spring:
  application:
    name: api-gateway
  config:
    import: "optional:configserver:"
  cloud:
    gateway:
      discovery:
        locator:
          enabled: false

server:
  port: 8080

management:
  endpoints:
    web:
      exposure:
        include: health,info
```

**Rôle :** Le gateway ne utilise pas le locator automatique (`enabled: false`) car les routes sont définies manuellement dans `RouteLocator`.

---

## 5. Dépendances par module

### Socle commun (tous les services métier)

| Artefact | Rôle |
|----------|------|
| `spring-boot-starter-webmvc` | API REST (contrôleurs) |
| `spring-boot-starter-validation` | Validation des DTO (`@Valid`, `@NotBlank`, etc.) |
| `spring-boot-starter-actuator` | Health checks (`/actuator/health`), métriques |
| `spring-cloud-starter-netflix-eureka-client` | Enregistrement/découverte Eureka |
| `spring-cloud-starter-config` | Connexion au Config Server |
| `spring-boot-starter-oauth2-resource-server` | Validation JWT (Keycloak) |
| `spring-boot-starter-test` | Tests unitaires JUnit 5 |
| `spring-boot-testcontainers` | Tests avec infrastructure conteneurisée |
| `spring-cloud-starter-contract-verifier` | Tests de contrat (Pact/Spring Cloud Contract) |

### OpenFeign (uniquement les services qui appellent d'autres services)

| Service | Pourquoi OpenFeign |
|---------|-------------------|
| `acte-service` | Appelle citoyen-service, declaration-service |
| `declaration-service` | Appelle acte-service, citoyen-service |
| `document-service` | Appelle acte-service, paiement-service |
| `paiement-service` | Appelle acte-service |

### Dépendances métier spécifiques

| Service | Dépendances additionnelles | Rôle |
|---------|---------------------------|------|
| `acte-service` | JPA, PostgreSQL, Kafka, RabbitMQ, OpenFeign | Persistance actes, événements |
| `citoyen-service` | JPA, PostgreSQL, Kafka | Persistance citoyens |
| `declaration-service` | JPA, PostgreSQL, Kafka, RabbitMQ, OpenFeign | Workflow déclarations |
| `document-service` | Kafka, RabbitMQ, OpenFeign, MinIO, PDFBox, QRGen | Stockage docs, génération PDF/QR |
| `paiement-service` | JPA, PostgreSQL, Kafka, RabbitMQ, OpenFeign | Paiements, transactions |
| `verification-service` | Redis, Kafka | Cache vérification, événements |
| `notification-service` | MongoDB, RabbitMQ | Stockage templates, envoi notifications |
| `audit-service` | Elasticsearch, Kafka | Indexation logs, recherche audit |
| `referentiel-service` | JPA, PostgreSQL, Kafka | Tables de référence |

### Plateforme (pas de JPA/Kafka/PostgreSQL sans besoin)

| Module | Dépendances essentielles |
|--------|-------------------------|
| `config-server` | `spring-cloud-config-server`, Actuator |
| `discovery-server` | `spring-cloud-starter-netflix-eureka-server`, Config Client, Actuator |
| `api-gateway` | `spring-cloud-starter-gateway-server-webflux`, Eureka Client, Config Client, OAuth2 Resource Server, Actuator |

---

## 6. Sécurité et secrets

**Règle :** Aucun mot de passe, secret JWT ou identifiant Keycloak n'est commité dans Git.

- Toutes les valeurs sensibles utilisent des placeholders : `${VARIABLE:valeur_par_defaut}`
- Les valeurs réelles sont injectées via : variables d'environnement, Docker secrets, Kubernetes ConfigMap/Secret, CI/CD variables

**Exemple :**
```yaml
spring:
  datasource:
    password: ${POSTGRES_PASSWORD:etatcivil}  # valeur par défaut pour dev uniquement
```

---

## 7. Flux de démarrage complet

```
1. docker compose -f infra/docker-compose.yml up -d
   ├─ PostgreSQL (5432)
   ├─ RabbitMQ (5672)
   ├─ Redis (6379)
   └─ Kafka (9092)

2. mvn -pl platform/discovery-server spring-boot:run   ← Eureka (8761)
3. mvn -pl platform/config-server spring-boot:run       ← Config (8888)
4. mvn -pl platform/api-gateway spring-boot:run         ← Gateway (8080)
5. mvn -pl services/acte-service spring-boot:run        ← Service (8081)
   ... (chaque service s'enregistre sur Eureka et charge sa config)

6. Test : curl http://localhost:8080/api/actes/info
   → Gateway résout acte-service via Eureka
   → Transfère vers localhost:8081/api/actes/info
   → Retourne "acte-service - Gestion des actes d'état civil"
```

---

## 8. Résumé des ports

| Module | Port | Rôle |
|--------|------|------|
| discovery-server | 8761 | Eureka Service Registry |
| config-server | 8888 | Configuration centralisée |
| api-gateway | 8080 | Point d'entrée HTTP (Gateway) |
| acte-service | 8081 | Gestion des actes |
| citoyen-service | 8082 | Gestion des citoyens |
| declaration-service | 8083 | Déclarations d'état civil |
| document-service | 8084 | Stockage/traitement documents |
| paiement-service | 8085 | Paiements |
| verification-service | 8086 | Vérifications (cache Redis) |
| audit-service | 8087 | Audit (Elasticsearch) |
| referentiel-service | 8088 | Référentiels |
| notification-service | 8089 | Notifications (MongoDB) |

---

*Documentation générée pour le projet EtatCivilPlus — Architecture microservices Spring Boot 4 / Java 21 / Spring Cloud 2026.0.0*

---

---