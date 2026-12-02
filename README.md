# EtatCivilPlus

Plateforme d'état civil en microservices (Spring Boot 4, Java 21).

## Modules

| Module | Port | Rôle |
| --- | --- | --- |
| `platform/discovery-server` | 8761 | Annuaire Eureka |
| `platform/config-server` | 8888 | Configuration centralisée (`config-repo/`) |
| `platform/api-gateway` | 8080 | Point d'entrée HTTP |
| `services/acte-service` | 8081 | Actes |
| `services/citoyen-service` | 8082 | Citoyens |
| `services/declaration-service` | 8083 | Déclarations |
| `services/document-service` | 8084 | Documents |
| `services/paiement-service` | 8085 | Paiements |
| `services/verification-service` | 8086 | Vérifications |
| `services/audit-service` | 8087 | Audit |
| `services/referentiel-service` | 8088 | Référentiels |
| `services/notification-service` | 8089 | Notifications |

Chaque service métier répond sur `GET /api/.../info`. La gateway relaie le même chemin, par exemple `GET http://localhost:8080/api/actes/info`.

## Démarrage

Les services utilisent H2 en mémoire. PostgreSQL, RabbitMQ, Redis et Kafka sont dans `infra/docker-compose.yml`, pour plus tard.

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
mvn -B verify

mvn -pl platform/discovery-server spring-boot:run
mvn -pl platform/config-server spring-boot:run
mvn -pl services/acte-service spring-boot:run
mvn -pl platform/api-gateway spring-boot:run
```

Pour brancher un service sur PostgreSQL : `spring-boot:run -Dspring-boot.run.profiles=postgres` après `docker compose -f infra/docker-compose.yml up -d postgres`.
