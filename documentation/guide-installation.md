# Guide d'installation — LogeCampus

> Propriétaire : Bertrand. Environnements : [architecture.md](architecture.md), section 3.2. Ports : [infrastructure/README.md](../infrastructure/README.md).

## 1. Prérequis

| Outil | Version |
| --- | --- |
| Docker et Docker Compose | Docker 24 ou plus, Compose 2.24 ou plus |
| Java (JDK) | 21 |
| Maven | 3.9 |
| Node.js | 22 |
| Mémoire | 8 Go pour le socle et un service, 12 à 16 Go pour tout lancer |

## 2. Poste de développement (DEV)

1. Copier `.env.example` en `.env` à la racine et remplir les valeurs vides (mots de passe, `KC_SECRET_*`, `MOMO_SECRET`, `DEMO_MOT_DE_PASSE`). Le fichier `.env` n'est jamais versionné.
2. Démarrer le socle : `make socle` (PostgreSQL + PostGIS, MongoDB, Redis, Kafka et ses topics, Apicurio, RabbitMQ, Keycloak, MinIO, Consul, Elasticsearch, Mailpit, simulateur Mobile Money).
3. Créer les comptes de démonstration : voir [infrastructure/keycloak/README.md](../infrastructure/keycloak/README.md).
4. Lancer le service travaillé : `mvn -f backend/pom.xml -pl <service> spring-boot:run`, ou son conteneur : `docker compose -f infrastructure/docker-compose.yml --profile socle --profile <service> up -d`.
5. Site : `cd frontend-web && npm ci && npm run dev` (http://localhost:5173). Mobile : `cd mobile && npm ci && npm start` (serveur Expo sur le port 8089).
6. Observabilité (facultatif) : ajouter `--profile observabilite` (Prometheus :9090, Grafana :3000, Kibana :5601).

Vérification : `curl http://localhost:8080/actuator/health` renvoie `UP` ; les e-mails envoyés (OTP, notifications) arrivent dans Mailpit (http://localhost:8025).

Ne lancez tout (`--profile socle --profile services`) que sur une machine de 16 Go.

**Mobile sur un téléphone (Wi-Fi)** : un téléphone ne joint ni `localhost` ni `10.0.2.2` (réservé à l'émulateur Android). Mettre l'IP du PC (`hostname -I`) dans `KEYCLOAK_URL_PUBLIQUE` du `.env` racine (adresse publique de Keycloak et émetteur des jetons vérifié par les services), relancer avec `make services`, copier `mobile/.env.example` en `mobile/.env` avec la même IP et `EXPO_PUBLIC_BOUCHONS=false`, puis `npm start -- -c` dans `mobile/` (serveur Expo sur le port 8089, car le 8081 est pris par utilisateur-service). Le site web utilise la même valeur dans `VITE_KEYCLOAK_URL`. Ouvrir les ports 8080, 8180 et 8089 du pare-feu si besoin.

## 3. Serveur TEST

- Une VM partagée avec Docker. Le dossier `/opt/logecampus` contient `docker-compose.prod.yml`, les fichiers du socle et un `.env` propre au serveur.
- Déploiement automatique : chaque fusion dans `develop` construit les images (workflow `images`), les pousse sur GHCR, les analyse avec Trivy, puis redémarre TEST par SSH.
- Secrets GitHub à créer : `TEST_SSH_HOTE`, `TEST_SSH_UTILISATEUR`, `TEST_SSH_CLE`, `DEMO_MOT_DE_PASSE`, et facultativement `SONAR_TOKEN`, `SONAR_HOST_URL`.
- Variables GitHub : `TEST_URL_API`, `TEST_URL_WEB`, `TEST_URL_KEYCLOAK` (tests Newman, Cypress et OWASP ZAP).

## 4. Production (PROD)

1. VM Linux avec Docker, ports 80 et 443 ouverts, enregistrements DNS `<domaine>` et `auth.<domaine>` vers la VM.
2. Copier `infrastructure/ansible/inventaire.example.ini` en `inventaire.ini` et renseigner la VM.
3. Déposer sur la VM `/opt/logecampus/.env` avec au minimum : `DOMAINE`, `ACME_EMAIL`, `REGISTRE`, `VERSION`, `DB_USER`, `DB_PASSWORD`, `RABBITMQ_USER`, `RABBITMQ_PASSWORD`, `KEYCLOAK_ADMIN`, `KEYCLOAK_ADMIN_PASSWORD`, `MINIO_USER`, `MINIO_PASSWORD`, `MOMO_SECRET`, `SMTP_HOST`, et un `KC_SECRET_<SERVICE>` par service.
4. Supprimer le client `tests-e2e` du royaume avant le premier démarrage en PROD.
5. Déployer depuis `main` : `ansible-playbook -i infrastructure/ansible/inventaire.ini infrastructure/ansible/deploy.yml`. Le playbook valide la configuration (`docker compose config`) avant de redémarrer.
6. Essai à blanc sur un poste : déposer un `.env` factice dans `infrastructure/` puis `docker compose -f infrastructure/docker-compose.prod.yml config -q`.

Seul Traefik publie des ports ; les certificats viennent de Let's Encrypt. Sauvegarder les volumes `postgres-data`, `mongo-data` et `minio-data`.

## 5. Contrôles de sécurité

- Trivy : dépendances, secrets et configuration à chaque Pull Request ; images à chaque construction (workflow `securite` et `images`). Une exception se justifie dans `.trivyignore`.
- OWASP ZAP : analyse de base chaque nuit contre TEST ; règles dans `.zap/regles.tsv`.
