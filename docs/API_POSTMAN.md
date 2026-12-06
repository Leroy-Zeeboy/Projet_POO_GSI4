# Tester l'API avec Postman

Toutes les API métier passent par l'API Gateway (`http://localhost:8080`) et nécessitent un access token JWT valide émis par Keycloak. Dans Postman, utiliser l'application desktop afin que Postman puisse joindre les services sur `localhost`.

La gateway et les microservices valident le JWT. À ce stade, le projet n'applique pas encore de règles d'autorisation métier par rôle ou par centre : tout utilisateur disposant d'un token valide peut appeler les routes disponibles, sous réserve de la validation des données par l'API.

## Ports Docker

Les ports indiqués comme « internes » ne sont accessibles que depuis le réseau Docker. Les services métier ne publient pas leurs ports sur l'hôte : il faut les appeler par la gateway.

| Composant | Port hôte | Port conteneur | Accès |
| --- | ---: | ---: | --- |
| API Gateway | 8080 | 8080 | Point d'entrée HTTP des API |
| Keycloak | 8180 | 8080 | Console et endpoints OpenID Connect |
| Eureka Discovery Server | 8761 | 8761 | Console Eureka |
| Config Server | 8888 | 8888 | Configuration centralisée |
| PostgreSQL | 5434 (127.0.0.1 seulement) | 5432 | Base partagée par les services |
| RabbitMQ | 5672 | 5672 | AMQP |
| RabbitMQ Management | 15672 | 15672 | Interface de gestion |
| Redis | 6379 | 6379 | Cache |
| Kafka | 9092 | 9092 | Broker |
| Kafka Controller | — | 9093 | Réseau Docker uniquement |
| MongoDB | 27017 | 27017 | Base notifications |
| Elasticsearch | 9200 | 9200 | Index de recherche et audit |
| MinIO API | 9000 | 9000 | Stockage d'objets |
| MinIO Console | 9001 | 9001 | Interface de stockage |
| MinIO Admin Console | — | 9002 | Non publié sur l'hôte |
| `acte-service` | Interne seulement | 8081 | Via `/api/actes` |
| `citoyen-service` | Interne seulement | 8082 | Via `/api/citoyens` |
| `declaration-service` | Interne seulement | 8083 | Via `/api/declarations` |
| `document-service` | Interne seulement | 8084 | Via `/api/documents` |
| `paiement-service` | Interne seulement | 8085 | Via `/api/paiements` |
| `verification-service` | Interne seulement | 8086 | Via `/api/verifications` |
| `audit-service` | Interne seulement | 8087 | Via `/api/audits` |
| `referentiel-service` | Interne seulement | 8088 | Via `/api/referentiels` |
| `notification-service` | Interne seulement | 8089 | Via `/api/notifications` |

PostgreSQL publie un seul port, mais les services qui utilisent JPA ont des bases séparées : `acte_db`, `citoyen_db`, `declaration_db`, `document_db`, `paiement_db`, `notification_db` et `referentiel_db`.

## Préparer Keycloak

1. Ouvrir `http://localhost:8180/admin` et se connecter avec le compte administrateur initialisé par Compose.
2. Sélectionner le realm `etatcivil`.
3. Dans **Users**, créer un utilisateur de test, définir un mot de passe et désactiver son caractère temporaire.
4. Dans **Clients → etatcivil-client → Settings**, vérifier que **Standard flow** est activé et ajouter cette URI de redirection autorisée :
   `https://oauth.pstmn.io/v1/browser-callback`

Le fichier `infra/keycloak/etatcivil-realm.json` inclut cette URI pour l'import initial. Keycloak n'applique pas automatiquement les changements du fichier à un realm qui existe déjà ; dans ce cas, ajouter la URI dans la console comme indiqué ci-dessus. Le client est public : aucun client secret n'est requis.

Les rôles de realm suivants sont déclarés dans le fichier d'import : `AGENT_SANTE`, `SECRETAIRE`, `OFFICIER`, `CITOYEN`, `SUPERVISEUR`, `ADMIN`, `SUPER_ADMIN`, `ADMIN_MAIRIE` et `CHEF_BUREAU`. Affecter les rôles voulus à l'utilisateur dans **Users → [utilisateur] → Role mapping**. Les services et la gateway lisent `realm_access.roles` et les exposent comme autorités Spring `ROLE_<NOM>`. À ce stade, ces autorités ne restreignent pas les routes : tout token valide reste accepté ; la matrice d'autorisations et le cloisonnement par mairie/citoyen restent à définir.

## Configurer l'autorisation OAuth 2.0 dans Postman

1. Créer une requête, par exemple `GET http://localhost:8080/api/actes/info`.
2. Dans l'onglet **Authorization**, choisir **OAuth 2.0**.
3. Configurer les valeurs suivantes :

| Champ Postman | Valeur |
| --- | --- |
| Grant Type | Authorization Code (With PKCE) |
| Callback URL | `https://oauth.pstmn.io/v1/browser-callback` |
| Auth URL | `http://localhost:8180/realms/etatcivil/protocol/openid-connect/auth` |
| Access Token URL | `http://localhost:8180/realms/etatcivil/protocol/openid-connect/token` |
| Client ID | `etatcivil-client` |
| Client Secret | Laisser vide |
| Scope | `openid` |
| Code Challenge Method | `SHA-256` |
| Client Authentication | Send client credentials in body (aucun secret n'est configuré) |

Dans **Add auth data to**, choisir **Request Headers**.

4. Cliquer **Get New Access Token**, se connecter dans la fenêtre Keycloak avec l'utilisateur de test, puis cliquer **Use Token**.
5. Envoyer la requête. Postman ajoute `Authorization: Bearer <access_token>`.

Le token a une durée de vie limitée. Quand il expire, demander un nouveau token avec **Get New Access Token** puis **Use Token**.
Lorsqu'un realm `etatcivil` existait déjà, l'import du JSON ne crée pas automatiquement les nouveaux rôles ; les ajouter une fois dans **Realm roles** avant de les affecter aux utilisateurs.

## Vérifier l'authentification et le routage

Sans token, l'appel doit être refusé :

```http
GET http://localhost:8080/api/actes/info
```

Résultat attendu : `401 Unauthorized`.

Avec le token récupéré dans Postman, `GET /api/actes/info` doit répondre `200 OK`. Cela vérifie que le JWT est accepté et que la gateway a routé la requête vers `acte-service`. Pour confirmer l'état des composants, `GET http://localhost:8080/actuator/health` est public et doit retourner `200 OK`.

Dans les exemples ci-dessous, toutes les dates sont au format `YYYY-MM-DD`. Pour les requêtes avec corps, choisir **Body → raw → JSON** et envoyer `Content-Type: application/json`. Ajouter le token OAuth 2.0 aux requêtes.

Autres endpoints de vérification utiles : le health check public de la gateway est `GET http://localhost:8080/actuator/health`, la configuration des actes est `GET http://localhost:8888/acte-service/default`, et la console Eureka est `http://localhost:8761`.

## API des actes — `acte-service`

Base : `http://localhost:8080/api/actes`

| Méthode | Chemin | Description |
| --- | --- | --- |
| GET | `/info` | Vérifier le service |
| GET | `/` | Lister les actes |
| GET | `/{id}` | Lire un acte |
| GET | `/citoyen/{citoyenId}` | Lister les actes d'un citoyen |
| POST | `/` | Créer un acte |
| PUT | `/{id}` | Remplacer les champs d'un acte |
| DELETE | `/{id}` | Supprimer un acte |
| POST | `/{id}/signature` | Signer un acte non signé et demander son PDF |
| POST | `/{id}/revocation` | Révoquer un acte signé |
| POST | `/{id}/mentions` | Ajouter une mention à un acte |

La signature renvoie l'acte avec son numéro national et son statut de validité. Elle publie également `acte.signe` et demande la génération du PDF de l'acte. Le corps facultatif de signature peut contenir `officierSignataireId`. Une révocation réussie publie `acte.revoque`.

Corps pour `POST /{id}/mentions` :

```json
{
  "texte": "Mention de test",
  "type": "RECTIFICATION"
}
```

Corps pour `POST` et `PUT` :

```json
{
  "type": "NAISSANCE",
  "numero": "ACT-2026-001",
  "date": "2026-12-03",
  "citoyenId": "1",
  "contenu": "Acte de naissance de test"
}
```

## API des citoyens — `citoyen-service`

Base : `http://localhost:8080/api/citoyens`

| Méthode | Chemin | Description |
| --- | --- | --- |
| GET | `/info` | Vérifier le service |
| GET | `/` | Lister les citoyens |
| GET | `/{id}` | Lire un citoyen |
| GET | `/{id}/evenements-etat-civil` | Lire les déclarations et actes projetés depuis Kafka |
| GET | `/search?nom={nom}` | Rechercher par nom (paramètre `nom` obligatoire) |
| GET | `/doublons?nom={nom}` | Rechercher des citoyens susceptibles d'être des doublons |
| POST | `/` | Créer un citoyen |
| PUT | `/{id}` | Mettre à jour un citoyen |
| DELETE | `/{id}` | Supprimer un citoyen |

Pour rechercher des doublons, `nom` est obligatoire. Les filtres facultatifs `dateNaissance` (`YYYY-MM-DD`) et `lieuNaissance` permettent de préciser la recherche. Le nom est recherché sans distinction de casse et par correspondance partielle ; le lieu est comparé sans distinction de casse.

L'endpoint d'événements renvoie la vue locale idempotente des déclarations de naissance et des actes signés/révoqués reçus par Kafka. Elle peut être temporairement en retard sur le service producteur pendant la propagation de l'événement. Un identifiant de citoyen inexistant renvoie `404`.

Exemple :

```http
GET http://localhost:8080/api/citoyens/doublons?nom=Dupont&dateNaissance=1990-04-15&lieuNaissance=Paris
```

Corps pour `POST` et `PUT` :

```json
{
  "nom": "Dupont",
  "prenoms": "Alex",
  "dateNaissance": "1990-04-15",
  "lieuNaissance": "Paris",
  "sexe": "F",
  "nationalite": "Française",
  "adresse": "1 rue de Test",
  "email": "alex@example.com",
  "telephone": "0600000000"
}
```

## API des déclarations — `declaration-service`

Base : `http://localhost:8080/api/declarations`

| Méthode | Chemin | Description |
| --- | --- | --- |
| GET | `/info` | Vérifier le service |
| GET | `/` | Lister les déclarations |
| GET | `/{id}` | Lire une déclaration |
| GET | `/citoyen/{citoyenId}` | Lister les déclarations d'un citoyen |
| POST | `/` | Créer une déclaration |
| PUT | `/{id}` | Mettre à jour une déclaration |
| DELETE | `/{id}` | Supprimer une déclaration |
| POST | `/{id}/instruction` | Passer la déclaration à `EN_CONTROLE` |
| POST | `/{id}/complement` | Demander un complément et passer à `COMPLEMENT_DEMANDE` |
| POST | `/{id}/validation` | Passer la déclaration à `PRETE_A_SIGNER` |
| POST | `/{id}/rejet` | Rejeter la déclaration |
| POST | `/sync` | Synchroniser une déclaration, notamment issue d'une saisie hors ligne |

Corps pour `POST` et `PUT` :

```json
{
  "type": "NAISSANCE",
  "numero": "DEC-2026-001",
  "dateDeclaration": "2026-12-03",
  "citoyenId": "1",
  "contenu": "Déclaration de test",
  "statut": "EN_COURS"
}
```

Pour `POST`, omettre `statut` le définit à `EN_COURS`.

Les routes d'instruction, de complément, de validation et de rejet renvoient la déclaration mise à jour (`200 OK`) ou `404 Not Found` si l'identifiant n'existe pas. Pour demander un complément, le corps est facultatif ; si fourni, il peut contenir un motif :

```json
{
  "motif": "Merci de joindre une pièce justificative lisible."
}
```

Le rejet exige un motif non vide ; sans motif, l'API renvoie `400 Bad Request`.

Pour synchroniser une déclaration, envoyer le même corps que pour `POST /`, avec l'en-tête facultatif `Idempotency-Key`. Une nouvelle déclaration est créée avec le statut `SOUMISE` (`201 Created`). Si une déclaration portant déjà cette clé existe, elle est renvoyée (`200 OK`) au lieu d'en créer une autre. Exemple :

```http
POST http://localhost:8080/api/declarations/sync
Idempotency-Key: mobile-2026-001
Content-Type: application/json
```

Le corps doit contenir les champs obligatoires `type`, `numero`, `dateDeclaration` et `citoyenId`, ainsi que les champs facultatifs `contenu` et `statut` (le statut fourni est ignoré par cette route). Pour une déclaration de naissance, la date limite légale est calculée côté service ; ces champs complémentaires ne sont pas inclus dans le DTO de réponse actuel.

## API des documents — `document-service`

Base : `http://localhost:8080/api/documents`

| Méthode | Chemin | Description |
| --- | --- | --- |
| GET | `/info` | Vérifier le service |
| GET | `/` | Lister les documents |
| GET | `/{id}` | Lire un document |
| GET | `/citoyen/{citoyenId}` | Lister les documents d'un citoyen |
| POST | `/` | Enregistrer les métadonnées d'un document |
| PUT | `/{id}` | Mettre à jour les métadonnées |
| DELETE | `/{id}` | Supprimer un document |
| POST | `/{id}/qr` | Générer et stocker un QR code |
| POST | `/{id}/pdf` | Demander la génération asynchrone d'un PDF |

Corps pour `POST` et `PUT` :

```json
{
  "type": "JUSTIFICATIF",
  "numero": "DOC-2026-001",
  "date": "2026-12-03",
  "citoyenId": "1",
  "acteId": "1",
  "cheminFichier": "documents/test.pdf",
  "taille": 12345,
  "mimeType": "application/pdf"
}
```

Cette API enregistre les métadonnées (`cheminFichier` inclus) ; le corps attendu est JSON, pas un téléversement `multipart/form-data`.
`acteId` est facultatif. Lorsqu'il est fourni, le service vérifie via `acte-service` que l'acte existe, appartient au citoyen et est signé et actif. Les PDF produits par la file RabbitMQ sont déposés dans MinIO ; l'événement `document.genere` est ensuite publié.

## API des paiements — `paiement-service`

Base : `http://localhost:8080/api/paiements`

| Méthode | Chemin | Description |
| --- | --- | --- |
| GET | `/info` | Vérifier le service |
| GET | `/demandes` | Lister les demandes de copie |
| GET | `/demandes/citoyen/{citoyenId}` | Lister les demandes d'un citoyen |
| POST | `/demandes` | Créer une demande de copie et démarrer son traitement |
| POST | `/callbacks/{callbackId}` | Recevoir le résultat du paiement |

Corps pour `POST /demandes` :

```json
{
  "citoyenId": "1",
  "acteId": "1",
  "typeCopie": "EXTRAIT",
  "modeRetrait": "GUICHET",
  "operateur": "GUICHET",
  "montant": 0,
  "email": "alex@example.com",
  "telephone": "0600000000"
}
```

Le service vérifie via `acte-service` que l'acte appartient au citoyen, est signé et actif. L'opérateur `GUICHET` confirme la demande immédiatement ; les autres opérateurs laissent la demande en attente jusqu'au callback. Un callback reçoit `{"demandeId": 1, "statut": "CONFIRME"}` ou `{"demandeId": 1, "statut": "ECHEC"}`. Une confirmation publie `paiement.confirme`, déclenche les notifications configurées et demande la génération de la copie PDF. Les réponses exposent un DTO, sans les coordonnées de contact fournies pour les notifications.

## API des vérifications — `verification-service`

Base : `http://localhost:8080/api/verifications`

| Méthode | Chemin | Description |
| --- | --- | --- |
| GET | `/info` | Vérifier le service |

## API d'audit — `audit-service`

Base : `http://localhost:8080/api/audits`

| Méthode | Chemin | Description |
| --- | --- | --- |
| GET | `/info` | Vérifier le service |

## API des référentiels — `referentiel-service`

Base : `http://localhost:8080/api/referentiels`

| Méthode | Chemin | Description |
| --- | --- | --- |
| GET | `/info` | Vérifier le service |
| GET | `/` | Lister les référentiels |
| GET | `/{id}` | Lire un référentiel |
| GET | `/categorie/{categorie}` | Filtrer par catégorie |
| GET | `/actif?actif=true` | Filtrer par état (paramètre facultatif, `true` par défaut) |
| POST | `/` | Créer un référentiel |
| PUT | `/{id}` | Mettre à jour un référentiel |
| DELETE | `/{id}` | Supprimer un référentiel |

Corps pour `POST` et `PUT` :

```json
{
  "code": "TYPE_ACTE_TEST",
  "libelle": "Type d'acte de test",
  "categorie": "TYPE_ACTE",
  "description": "Entrée créée pour tester l'API",
  "actif": true
}
```

## API des notifications — `notification-service`

Base : `http://localhost:8080/api/notifications`

| Méthode | Chemin | Description |
| --- | --- | --- |
| GET | `/info` | Vérifier le service |
| GET | `/` | Lister les notifications |
| GET | `/{id}` | Lire une notification |
| GET | `/destinataire/{destinataire}` | Lister par destinataire |
| POST | `/` | Créer une notification |
| PUT | `/{id}` | Mettre à jour une notification |
| DELETE | `/{id}` | Supprimer une notification |

Corps pour `POST` et `PUT` :

```json
{
  "destinataire": "Alex Dupont",
  "email": "alex@example.com",
  "sujet": "Notification de test",
  "contenu": "Message de test",
  "type": "EMAIL",
  "statut": "EN_ATTENTE"
}
```

Pour `POST`, omettre `statut` le définit à `EN_ATTENTE`.

## Réponses fréquentes

| Statut | Signification habituelle |
| --- | --- |
| 200 | Lecture ou mise à jour réussie |
| 201 | Ressource créée |
| 204 | Ressource supprimée |
| 400 | Corps invalide ou code/numéro déjà utilisé |
| 401 | JWT absent, invalide ou expiré |
| 404 | Identifiant non trouvé |
