# EtatCivilPlus

Plateforme d'état civil en microservices (Spring Boot 4, Java 21).

## Services et documentation API

La gateway est le point d'entrée HTTP. Les services métier écoutent sur des ports internes au réseau Docker et ne sont pas publiés directement sur l'hôte. Le détail des ports, des routes API, des corps JSON et des tests Postman se trouve dans [Tester l'API avec Postman](docs/API_POSTMAN.md).

Les contrats et flux interservices (Feign, Kafka, RabbitMQ, outbox et idempotence) sont décrits dans [Communications interservices](docs/INTERSERVICE_MESSAGING.md).

## Modules `platform`

Les trois modules exécutables — `config-server`, `discovery-server` et `api-gateway` — ont chacun leur propre conteneur. Les neuf microservices métier ont eux aussi leurs images applicatives.

Les quatre autres modules — `event-contracts`, `event-messaging`, `security-config` et `service-clients` — sont des bibliothèques Maven, pas des applications démarrables : ils ne possèdent ni processus principal ni port réseau propre. Maven les inclut comme dépendances dans les JAR exécutables des services qui en ont besoin; ils n'ont donc pas d'entrée ou d'image distincte dans Docker Compose.

## Démarrage avec Docker

Depuis la racine du dépôt, créer `.env` avec `KEYCLOAK_ADMIN_PASSWORD` défini, puis lancer le script :

```bash
./start.sh
```

Le script installe d'abord les modules Maven dans le dépôt local, télécharge les images externes, construit les images des applications puis démarre la stack et affiche l'état des conteneurs. Les tests ne sont pas compilés ni exécutés. Pour consulter les journaux : `docker compose --env-file .env -f infra/docker-compose.yml logs -f`; pour arrêter la stack sans supprimer ses données : `docker compose --env-file .env -f infra/docker-compose.yml down`.

La gateway est accessible sur `http://localhost:8080`, Keycloak sur `http://localhost:8180`, Eureka sur `http://localhost:8761` et le Config Server sur `http://localhost:8888`. Le realm `etatcivil` et le client public `etatcivil-client` sont importés au premier démarrage. L'API n'accepte les requêtes qu'avec un JWT valide (`Authorization: Bearer <jeton>`). Consulte [Tester l'API avec Postman](docs/API_POSTMAN.md) pour configurer le client OAuth2, obtenir un jeton et appeler les endpoints.

Vérifier la découverte OpenID du realm :

```bash
curl http://localhost:8180/realms/etatcivil/.well-known/openid-configuration
```

Compose utilise l'image MinIO `firstfinger/minio:latest-amd64`.

## Résoudre les dépendances Maven de `referentiel-service`

Le dépôt est un réacteur Maven multi-modules. `security-config` est une bibliothèque Maven, pas un service à démarrer séparément. Ouvrir dans VS Code le dossier racine qui contient `pom.xml`, puis recharger les projets Maven depuis la palette de commandes (**Maven: Reload Projects**). Si le diagnostic Java reste bloqué sur l'ancien classpath, exécuter **Java: Clean Java Language Server Workspace** et laisser VS Code redémarrer.

Pour construire le référentiel depuis la racine du dépôt, inclure ses dépendances du réacteur avec `-am` :

```bash
mvn -pl services/referentiel-service -am -DskipTests package
```

Ne pas lancer Maven depuis `services/referentiel-service` ni ouvrir ce sous-dossier comme projet indépendant : dans ce cas, Maven ne voit pas le module frère `platform/security-config`. La même commande de construction est utilisée par le Dockerfile commun pour intégrer `security-config` dans l'image de l'application.

Suivre le démarrage des services :

```bash
docker compose -f infra/docker-compose.yml logs -f
```

Les services JPA créent ou mettent à jour leurs tables au démarrage dans la base de développement. Pour arrêter la stack sans supprimer ses données :

```bash
docker compose -f infra/docker-compose.yml down
```
