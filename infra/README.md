# Infrastructure locale VoyageCam

Responsable : rôle C (DevOps). Ce dossier lance tout ce dont le backend, le web et le mobile ont besoin en local.

> Les identifiants ci-dessous sont **réservés au développement**. Ils ne doivent jamais servir en TEST ou en production.

## 1. Prérequis

- Docker et Docker Compose v2 (`docker compose version`)
- 8 Go de RAM conseillés (socle : environ 3 Go ; socle + backend complet : environ 7 Go)
- Ports libres : 5432, 27017, 6379, 9092, 5672, 15672, 8180 (et 8080 à 8088, 8761, 8888 pour le backend)

## 2. Démarrer l'infrastructure (socle)

```bash
cd infra
docker compose up -d
docker compose ps
```

Au bout de 1 à 2 minutes, tous les services doivent être `healthy`, sauf `kafka-init` qui affiche `Exited (0)` : c'est normal, il crée les sujets Kafka puis s'arrête.

| Commande | Effet |
|---|---|
| `docker compose stop` | Arrête les conteneurs et **garde** les données |
| `docker compose down` | Supprime les conteneurs et **garde** les données |
| `docker compose down -v` | Supprime tout, **données comprises** (repartir de zéro) |
| `docker compose logs -f <service>` | Suivre les logs d'un service |

## 3. Ce qui tourne, et comment s'y connecter

| Service | Depuis ton PC (IDE) | Depuis un conteneur | Identifiants |
|---|---|---|---|
| PostgreSQL | `localhost:5432` | `postgresql:5432` | une base par service, utilisateur = mot de passe = nom de la base (`agence_db`/`agence_db`, `trajet_db`/`trajet_db`, `reservation_db`, `paiement_db`, `embarquement_db`). Super-utilisateur : `voyagecam`/`voyagecam_dev` |
| MongoDB | `localhost:27017` | `mongodb:27017` | sans authentification (dev) |
| Redis | `localhost:6379` | `redis:6379` | aucun |
| Kafka | `localhost:9092` | `kafka:29092` | aucun |
| RabbitMQ | `localhost:5672` (interface web : http://localhost:15672) | `rabbitmq:5672` | `voyagecam`/`voyagecam_dev`, vhost **`voyagecam`** |
| Keycloak | http://localhost:8180 | `http://keycloak:8080` | console admin : `admin`/`admin`, realm **`voyagecam`** |

### Sujets Kafka (créés automatiquement, charte 3.5)

`siege.bloque` · `paiement.confirme` · `billet.emis` · `passager.embarque` · `colis.statut` · `bus.position`

L'auto-création est **désactivée** : un service qui utilise un autre nom de sujet échoue. Il faut alors corriger le nom ou demander l'ajout du sujet (fichier `docker-compose.yml`, service `kafka-init`).

### Files RabbitMQ (chargées au démarrage depuis `rabbitmq/definitions.json`)

| File | Rôle |
|---|---|
| `siege.expiration` | blocage d'un siège, durée de vie de 10 min, puis renvoi vers `siege.liberation` |
| `siege.liberation` | libère les sièges non payés |
| `sms.envoi` | SMS à envoyer (notification-service) |
| `notification.retry` | nouvel essai d'un SMS après 5 min |

### Keycloak : utilisateurs de test

Mot de passe pour tous : **`test123`**

| Utilisateur | Rôle | agenceId |
|---|---|---|
| `voyageur1` | VOYAGEUR | — |
| `guichetier1` | GUICHETIER | `11111111-1111-1111-1111-111111111111` |
| `controleur1` | CONTROLEUR | `11111111-1111-1111-1111-111111111111` |
| `chauffeur1` | CHAUFFEUR | `11111111-1111-1111-1111-111111111111` |
| `adminagence1` | ADMIN_AGENCE | `11111111-1111-1111-1111-111111111111` |
| `superadmin1` | SUPER_ADMIN | — |

Clients : `voyagecam-web` et `voyagecam-mobile` (publics, PKCE), `voyagecam-backend` (confidentiel). Le jeton contient les rôles (`realm_access.roles`) et, pour le personnel d'agence, le claim `agenceId`.

Obtenir un jeton en ligne de commande (pratique pour tester une API) :

```bash
curl -s -X POST http://localhost:8180/realms/voyagecam/protocol/openid-connect/token \
  -d client_id=voyagecam-web -d grant_type=password \
  -d username=guichetier1 -d password=test123
```

## 4. Lancer le backend dans Docker

Les services de A sont décrits dans `docker-compose.apps.yml`. On les lance **en plus** du socle, en ne prenant que ceux dont on a besoin, pour économiser la RAM (512 Mo maximum par service) :

```bash
cd infra
docker compose -f docker-compose.yml -f docker-compose.apps.yml up -d --build \
  eureka-server config-server api-gateway agence-service trajet-service
```

| Service | Port |
|---|---|
| API Gateway (point d'entrée unique du web et du mobile) | 8080 |
| Eureka | 8761 |
| Config Server | 8888 |
| agence / trajet / réservation / paiement / embarquement | 8081 / 8082 / 8083 / 8084 / 8085 |

Le premier `--build` télécharge les dépendances Maven : il est long.

## 5. Lancer un service depuis l'IDE

Seul le socle tourne dans Docker. Le service lancé depuis l'IDE doit recevoir ces variables d'environnement (exemple pour trajet-service) :

```
DB_USER=trajet_db
DB_PASS=trajet_db
RABBIT_USER=voyagecam
RABBIT_PASS=voyagecam_dev
SPRING_RABBITMQ_VIRTUAL_HOST=voyagecam
```

Les autres valeurs par défaut (`localhost`, port 9092 pour Kafka…) conviennent déjà.

## 6. Options

| Profil | Contenu | Commande |
|---|---|---|
| `monitoring` | Prometheus (9090), Grafana (3001, `admin`/`admin`) | `docker compose --profile monitoring up -d` |
| `extras` | ELK, MinIO, Mailhog (lourd : environ 2 Go de RAM en plus) | `docker compose --profile extras up -d` |

## 7. Dépannage

| Symptôme | Cause | Solution |
|---|---|---|
| `failed to bind host port 0.0.0.0:5432: address already in use` | Un PostgreSQL est installé sur le PC | `sudo systemctl stop 'postgresql@*' postgresql` |
| Postgres s'arrête avec `init-multiple-dbs.sh: Permission denied` | Le script n'est pas exécutable | `chmod 755 infra/init-multiple-dbs.sh`, puis `docker compose down -v && docker compose up -d` |
| RabbitMQ : `failed_to_parse_configuration_file`, ou Keycloak sans realm | Les fichiers montés ne sont pas lisibles | `chmod 644 infra/rabbitmq/* infra/keycloak/*.json infra/docker-compose*.yml` |
| `rabbitmq/definitions.conf` est devenu un **dossier** | Docker l'a créé alors que le fichier manquait | `docker compose down`, `sudo rm -rf infra/rabbitmq/definitions.conf`, puis `git checkout infra/rabbitmq/definitions.conf` |
| `TLS handshake timeout` pendant le téléchargement d'une image | Connexion instable | Télécharger image par image : `until docker pull <image>; do sleep 10; done` |
| Aucune file dans RabbitMQ | Définitions non chargées | `docker exec voyagecam-rabbitmq rabbitmqctl import_definitions /etc/rabbitmq/definitions.json` |
| Le PC rame ou des conteneurs redémarrent en boucle | RAM insuffisante | Fermer le navigateur, ne lancer que les services nécessaires, `docker stats` pour surveiller |
