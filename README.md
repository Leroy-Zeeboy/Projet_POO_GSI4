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

## Démarrage avec Docker

Depuis la racine du dépôt, télécharger les images des dépendances, puis construire et démarrer tous les services :

```bash
export KEYCLOAK_ADMIN_PASSWORD='choisir-un-mot-de-passe-local'
docker compose -f infra/docker-compose.yml pull postgres rabbitmq redis kafka mongodb elasticsearch minio keycloak
docker compose -f infra/docker-compose.yml build
docker compose -f infra/docker-compose.yml up -d
```

La gateway est accessible sur `http://localhost:8080`, Keycloak sur `http://localhost:8180`, Eureka sur `http://localhost:8761` et le Config Server sur `http://localhost:8888`. Le realm `etatcivil` et le client public `etatcivil-client` sont importés au premier démarrage. Créer un utilisateur dans la console Keycloak (`http://localhost:8180`) pour obtenir un jeton. L'API n'accepte les requêtes qu'avec un JWT valide (`Authorization: Bearer <jeton>`). Les ports des microservices ne sont pas publiés sur l'hôte : ils sont accessibles à travers la gateway.

Vérifier la découverte OpenID du realm :

```bash
curl http://localhost:8180/realms/etatcivil/.well-known/openid-configuration
```

L'image MinIO est tirée de `quay.io/minio/minio`, le registre officiel de MinIO, plutôt que du dépôt Docker Hub `minio/minio` qui peut refuser l'accès.

Suivre le démarrage des services :

```bash
docker compose -f infra/docker-compose.yml logs -f
```

Les services JPA créent ou mettent à jour leurs tables au démarrage dans la base de développement. Pour arrêter la stack sans supprimer ses données :

```bash
docker compose -f infra/docker-compose.yml down
```
