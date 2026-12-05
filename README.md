# EtatCivilPlus

Plateforme d'état civil en microservices (Spring Boot 4, Java 21).

## Services et documentation API

La gateway est le point d'entrée HTTP. Les services métier écoutent sur des ports internes au réseau Docker et ne sont pas publiés directement sur l'hôte. Le détail des ports, des routes API, des corps JSON et des tests Postman se trouve dans [Tester l'API avec Postman](docs/API_POSTMAN.md).

Les contrats et flux interservices (Feign, Kafka, RabbitMQ, outbox et idempotence) sont décrits dans [Communications interservices](docs/INTERSERVICE_MESSAGING.md).

## Démarrage avec Docker

Depuis la racine du dépôt, télécharger les images des dépendances, puis construire et démarrer tous les services :

```bash
export KEYCLOAK_ADMIN_PASSWORD='choisir-un-mot-de-passe-local'
docker compose -f infra/docker-compose.yml pull postgres rabbitmq redis kafka mongodb elasticsearch minio keycloak
docker compose -f infra/docker-compose.yml build
docker compose -f infra/docker-compose.yml up -d
```

La gateway est accessible sur `http://localhost:8080`, Keycloak sur `http://localhost:8180`, Eureka sur `http://localhost:8761` et le Config Server sur `http://localhost:8888`. Le realm `etatcivil` et le client public `etatcivil-client` sont importés au premier démarrage. L'API n'accepte les requêtes qu'avec un JWT valide (`Authorization: Bearer <jeton>`). Consulte [Tester l'API avec Postman](docs/API_POSTMAN.md) pour configurer le client OAuth2, obtenir un jeton et appeler les endpoints.

Vérifier la découverte OpenID du realm :

```bash
curl http://localhost:8180/realms/etatcivil/.well-known/openid-configuration
```

Compose utilise l'image MinIO `firstfinger/minio:latest-amd64`.

Suivre le démarrage des services :

```bash
docker compose -f infra/docker-compose.yml logs -f
```

Les services JPA créent ou mettent à jour leurs tables au démarrage dans la base de développement. Pour arrêter la stack sans supprimer ses données :

```bash
docker compose -f infra/docker-compose.yml down
```
