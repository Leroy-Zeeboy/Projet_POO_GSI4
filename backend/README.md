# backend — LogeCampus

Projet Maven multi-modules : Java 21, Spring Boot 3.5.0, Spring Cloud 2025.0.0.

| Module | Rôle |
| --- | --- |
| `commun` | `Evenement` + `Topics`, schémas JSON des événements, `Etat` + `TransitionInterditeException` (patron State), `MontantFcfa`, sécurité Keycloak commune, `GestionnaireErreurs` (ProblemDetail), `VerificationRg02` |
| `gateway` | Spring Cloud Gateway : routes `lb://<service>` via Consul, JWT, CORS |
| `<nom>-service` | Un service par domaine (voir [documentation/architecture.md](../documentation/architecture.md)) |
| `../infrastructure/momo-simulateur` | Faux MTN MoMo et Orange Money |

Chaque service contient :

```
src/main/java/fr/logecampus/<nom>/
  <Nom>ServiceApplication.java
  api/ application/ domaine/ infrastructure/
src/main/resources/
  application.yml               configuration par variables d'environnement
  static/openapi.yaml           contrat HTTP (servi sur /openapi.yaml, Swagger UI sur /swagger-ui.html)
  db/migration/V1__init.sql     Flyway (services PostgreSQL)
src/test/java/.../api/ConfidentialiteRg02Test.java   garde-fou RG-02
Dockerfile
```

```bash
mvn -B verify                                  # tout
mvn -B -pl paiement-service -am verify         # un service et ses dépendances
mvn -pl paiement-service spring-boot:run       # lancer un service (socle démarré)
```
