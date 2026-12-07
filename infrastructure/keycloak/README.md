# Keycloak

Le royaume `logecampus` est importé au démarrage (`realm-logecampus.json`).

- Console : http://localhost:8180 (identifiants admin dans `.env`).
- Émetteur des jetons : toujours `http://localhost:8180/realms/logecampus` (`KC_HOSTNAME`) ; les services lisent les clés
  en interne (`http://keycloak:8180/.../certs`).
- Rôles : ETUDIANT (par défaut à la création), ETUDIANT_INSCRIT, BAILLEUR, GESTIONNAIRE_CITE, ADMIN, SERVICE
  (comptes de service uniquement, appels `/interne/**`).
- Clients publics `web` et `mobile` (PKCE S256).
- Un client confidentiel par service (`bail-service`, `maintenance-service`…) en « client credentials », rôle SERVICE.
  Secret lu dans la variable `KC_SECRET_<SERVICE>` à l'import (valeur de DEV à remplacer hors DEV), et donné au
  service par `SERVICE_CLIENT_ID` / `SERVICE_CLIENT_SECRET`.
- `notification-service` a le rôle `view-users` (lecture de l'e-mail et du numéro au moment de l'envoi, RG-02).
- Client `tests-e2e` (mot de passe direct) : **DEV et TEST uniquement**, à supprimer du royaume en PROD.

## Comptes de démonstration

Aucun mot de passe n'est versionné. Après le démarrage du socle :

```bash
DEMO_MOT_DE_PASSE=... docker compose -f infrastructure/docker-compose.yml cp infrastructure/keycloak/comptes-demo.sh keycloak:/tmp/
DEMO_MOT_DE_PASSE=... docker compose -f infrastructure/docker-compose.yml exec -e DEMO_MOT_DE_PASSE keycloak sh /tmp/comptes-demo.sh
```

Comptes créés : `etudiant.demo`, `inscrit.demo`, `bailleur.demo`, `gestionnaire.demo`, `admin.demo`.
