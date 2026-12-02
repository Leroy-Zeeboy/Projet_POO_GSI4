# Infrastructure — LogeCampus

Propriétaire : Bertrand. Détail des environnements : [documentation/architecture.md](../documentation/architecture.md), section 3.2.

| Fichier | Rôle |
| --- | --- |
| `docker-compose.yml` | DEV et TEST, avec profils `socle`, `services`, un profil par service, `observabilite` |
| `docker-compose.prod.yml` | PROD sur une VM, avec Traefik |
| `postgres/init-bases.sql` | Une base par service + Keycloak, extension PostGIS pour logement |
| `kafka/create-topics.sh` | Topics de [documentation/evenements.md](../documentation/evenements.md) |
| `keycloak/realm-logecampus.json` | Royaume, rôles et clients |
| `momo-simulateur/` | Faux MTN MoMo et Orange Money (module Maven) |
| `prometheus/` | Collecte des métriques `/actuator/prometheus` |
| `ansible/` | Déploiement PROD |

## Ports locaux

| Service | Port | Console |
| --- | --- | --- |
| Passerelle | 8080 | — |
| Services | 8081 à 8088 | `/swagger-ui.html` sur chaque service |
| Simulateur Mobile Money | 8090 | — |
| Apicurio Registry | 8091 | http://localhost:8091 |
| Keycloak | 8180 | http://localhost:8180 |
| PostgreSQL | 5432 | — |
| MongoDB | 27017 | — |
| Redis | 6379 | — |
| Kafka | 9092 | — |
| RabbitMQ | 5672 | http://localhost:15672 |
| MinIO | 9000 | http://localhost:9001 |
| Consul | 8500 | http://localhost:8500 |
| Elasticsearch | 9200 | — |
| Mailpit (e-mails de test) | 1025 | http://localhost:8025 |
| Prometheus / Grafana | 9090 / 3000 | — |
