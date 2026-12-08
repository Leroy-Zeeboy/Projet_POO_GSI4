# Contrat final : ce que le front doit appeler

Fichier **généré** par `scripts/generer-contrat-final.py` à partir de `contracts/openapi/` : ne pas le modifier à la main.

## Adresse et authentification

- **Adresse de base** (tout passe par la gateway) : `http://localhost:8090`
- Toutes les routes sont sous `/api/...`. Format : JSON (`Content-Type: application/json`).
- **Jeton :** chaque route non publique exige `Authorization: Bearer <jeton>`. Le jeton vient de Keycloak (royaume `concourscam`, client `concourscam-web`).
- **Rôles :** `candidat` ou `agent`. Un rôle non autorisé reçoit 403 ; une ressource d'un autre candidat est introuvable (404).

## Format des erreurs (`ErreurChamp`)

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `champ` | string | oui | Nom du champ concerné, tel qu'il apparaît dans le JSON. |
| `message` | string | oui | Explication lisible, que l'on peut afficher à l'utilisateur. |

## Format des erreurs (`Erreur`)

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `type` | string | non | Adresse décrivant le type d'erreur. `about:blank` par défaut. |
| `title` | string | oui | Résumé court, identique pour toutes les erreurs d'un même type. |
| `status` | integer | oui | Code HTTP, répété dans le corps. |
| `detail` | string | non | Explication de cette erreur précise. |
| `instance` | string | non | Chemin de la requête qui a provoqué l'erreur. |
| `code` | string | oui | Code stable, lisible par un programme. Les codes communs sont listés dans `contracts/README.md`, les codes propres à un service sont décrits dans son contrat. |
| `correlationId` | string | non | Identifiant de la requête, à communiquer à l'équipe pour retrouver la trace dans les logs. |
| `timestamp` | string (date-time) | non |  |
| `erreurs` | liste de ErreurChamp | non | Présent pour les erreurs de validation (400) : une entrée par champ. |

## Services

| Service | Routes |
|---|---|
| [candidature-service](#candidature-service) | 10 |
| [centre-service](#centre-service) | 13 |
| [concours-service](#concours-service) | 15 |
| [deliberation-service](#deliberation-service) | 14 |
| [document-service](#document-service) | 7 |
| [notification-service](#notification-service) | 4 |
| [paiement-service](#paiement-service) | 5 |
| [resultat-service](#resultat-service) | 5 |

**Total : 73 routes.**

## candidature-service

ConcoursCam - candidature-service

### `GET /api/candidats/moi`

Obtenir mon profil

**Rôle :** candidat

**Accès : rôle `candidat`.** Erreur 404 tant que le candidat n'a jamais enregistré son profil.

**Réponses :**

- **200** : Le profil du candidat connecté.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `email` | string (email) | non | Repris du compte Keycloak. |
| `nom` | string | oui |  |
| `prenoms` | string | oui |  |
| `dateNaissance` | string (date) | oui |  |
| `lieuNaissance` | string | non |  |
| `sexe` | MASCULIN \| FEMININ | oui |  |
| `nationalite` | string | non |  |
| `telephone` | string | oui | Au format international, sans espace. |
| `diplome` | BEPC \| PROBATOIRE \| BACCALAUREAT \| GCE_ADVANCED_LEVEL \| BTS \| DUT \| LICENCE \| MASTER | oui | Diplômes pouvant être exigés. La liste est à valider avec les règles métier. |
| `serie` | string | non | Série ou spécialité du diplôme, si elle existe. |
| `anneeObtentionDiplome` | integer | non |  |
| `dateCreation` | string (date-time) | non |  |
| `dateModification` | string (date-time) | non |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `PUT /api/candidats/moi`

Créer ou modifier mon profil

**Rôle :** candidat

**Accès : rôle `candidat`.** Crée le profil au premier appel, le remplace ensuite. Modifier le profil ne change pas les candidatures déjà créées : l'éligibilité a été contrôlée au moment de leur création.

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `email` | string (email) | non | Repris du compte Keycloak. |
| `nom` | string | oui |  |
| `prenoms` | string | oui |  |
| `dateNaissance` | string (date) | oui |  |
| `lieuNaissance` | string | non |  |
| `sexe` | MASCULIN \| FEMININ | oui |  |
| `nationalite` | string | non |  |
| `telephone` | string | oui | Au format international, sans espace. |
| `diplome` | BEPC \| PROBATOIRE \| BACCALAUREAT \| GCE_ADVANCED_LEVEL \| BTS \| DUT \| LICENCE \| MASTER | oui | Diplômes pouvant être exigés. La liste est à valider avec les règles métier. |
| `serie` | string | non | Série ou spécialité du diplôme, si elle existe. |
| `anneeObtentionDiplome` | integer | non |  |
| `dateCreation` | string (date-time) | non |  |
| `dateModification` | string (date-time) | non |  |

**Réponses :**

- **200** : Profil enregistré.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `email` | string (email) | non | Repris du compte Keycloak. |
| `nom` | string | oui |  |
| `prenoms` | string | oui |  |
| `dateNaissance` | string (date) | oui |  |
| `lieuNaissance` | string | non |  |
| `sexe` | MASCULIN \| FEMININ | oui |  |
| `nationalite` | string | non |  |
| `telephone` | string | oui | Au format international, sans espace. |
| `diplome` | BEPC \| PROBATOIRE \| BACCALAUREAT \| GCE_ADVANCED_LEVEL \| BTS \| DUT \| LICENCE \| MASTER | oui | Diplômes pouvant être exigés. La liste est à valider avec les règles métier. |
| `serie` | string | non | Série ou spécialité du diplôme, si elle existe. |
| `anneeObtentionDiplome` | integer | non |  |
| `dateCreation` | string (date-time) | non |  |
| `dateModification` | string (date-time) | non |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.

### `GET /api/candidatures`

Lister les candidatures d'un concours

**Rôle :** agent

**Accès : rôle `agent`.** Ne renvoie que les candidatures `SOUMISE` d'un concours de l'établissement de l'agent. Pour un concours d'un autre établissement : 404.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | query | oui | string (uuid) | Concours dont on veut les candidatures. |
| `filiereId` | query | non | string (uuid) | Ne garder que les candidatures à cette filière. |
| `q` | query | non | string | Recherche dans le nom, le prénom et le numéro de dossier. |
| `page` | query | non | integer | Numéro de la page demandée, en commençant à 0. |
| `size` | query | non | integer | Nombre d'éléments par page (100 au maximum). |
| `sort` | query | non | string | Tri au format `champ,direction`, où la direction est `asc` ou `desc`. Exemple : `intitule,asc`. |

**Réponses :**

- **200** : Une page de candidatures.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `page` | integer | oui | Numéro de la page renvoyée, en commençant à 0. |
| `size` | integer | oui | Nombre d'éléments demandés par page. |
| `totalElements` | integer (int64) | oui | Nombre total d'éléments, toutes pages confondues. |
| `totalPages` | integer | oui | Nombre total de pages. |
| `content` | liste de CandidatureResume | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `POST /api/candidatures`

Créer une candidature

**Rôle :** candidat

**Accès : rôle `candidat`.** Crée un dossier en `BROUILLON` après contrôle d'éligibilité. Erreurs 400 : - `FILIERE_INVALIDE` : la filière n'est pas offerte par ce concours. Erreurs 409 : - `INSCRIPTIONS_FERMEES` : le concours n'est pas ouvert aux inscriptions à cet instant ; - `CANDIDATURE_EXISTANTE` : ce candidat a déjà une candidature à ce concours ; - `PROFIL_INCOMPLET` : il manque dans le profil une information nécessaire au contrôle (date de naissance, diplôme, série). Erreurs 422 (candidat non éligible) : - `AGE_HORS_LIMITES` ; - `DIPLOME_NON_ACCEPTE` ; - `SERIE_NON_ACCEPTEE`. Erreur 404 si le concours n'existe pas ou n'est pas visible.

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `concoursId` | string (uuid) | oui |  |
| `filiereId` | string (uuid) | oui | Une des filières offertes par le concours. |
| `centreId` | string (uuid) | oui | Centre d'examen choisi par le candidat, parmi les centres ouverts pour ce concours (centre-service). |

**Réponses :**

- **201** : Candidature créée, en `BROUILLON`.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `numero` | string | oui | Numéro de dossier lisible, attribué par le serveur. |
| `statut` | BROUILLON \| SOUMISE \| PAYEE \| VALIDEE \| REJETEE | oui | `BROUILLON` : en préparation, modifiable. `SOUMISE` : envoyée, non modifiable. `PAYEE` : frais payés (événement `paiement.confirme`). `VALIDEE` : dossier accepté par un agent. `REJETEE` : dossier refusé par un agent, avec un motif. `VALIDEE` et `REJETEE` sont définitifs. |
| `candidat` | CandidatResume | oui | Identité courte d'un candidat, pour les listes et le détail agent. |
| `concours` | ConcoursReference | oui | Rappel du concours visé par une candidature. |
| `filiere` | FiliereReference | oui | Rappel de la filière choisie. |
| `pieces` | liste de Piece | oui |  |
| `motifRejet` | string | non | Présent seulement si le statut est `REJETEE`. Lisible du candidat. |
| `piecesManquantes` | liste de ACTE_NAISSANCE \| DIPLOME \| PHOTO_IDENTITE \| CNI \| RELEVE_NOTES \| AUTRE | oui | Types de pièces obligatoires non encore fournis. Calculé par le serveur, le client ne doit pas le recalculer. Vide quand le dossier est complet. |
| `dateCreation` | string (date-time) | non |  |
| `dateSoumission` | string (date-time) | non | Présente seulement quand la candidature est `SOUMISE`. |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **422** : Le candidat ne remplit pas une règle d'éligibilité du concours. Le `code` indique la règle (`AGE_HORS_LIMITES`, `DIPLOME_NON_ACCEPTE`, `SERIE_NON_ACCEPTEE`) et `detail` donne un message à afficher.

### `GET /api/candidatures/moi`

Lister mes candidatures

**Rôle :** candidat

**Accès : rôle `candidat`.** Toutes les candidatures du candidat connecté, quel que soit leur statut. La liste n'est pas paginée.

**Réponses :**

- **200** : Les candidatures du candidat connecté.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `numero` | string | oui |  |
| `statut` | BROUILLON \| SOUMISE \| PAYEE \| VALIDEE \| REJETEE | oui | `BROUILLON` : en préparation, modifiable. `SOUMISE` : envoyée, non modifiable. `PAYEE` : frais payés (événement `paiement.confirme`). `VALIDEE` : dossier accepté par un agent. `REJETEE` : dossier refusé par un agent, avec un motif. `VALIDEE` et `REJETEE` sont définitifs. |
| `candidat` | CandidatResume | oui | Identité courte d'un candidat, pour les listes et le détail agent. |
| `concours` | objet | oui |  |
| `filiere` | FiliereReference | oui | Rappel de la filière choisie. |
| `piecesManquantes` | liste de ACTE_NAISSANCE \| DIPLOME \| PHOTO_IDENTITE \| CNI \| RELEVE_NOTES \| AUTRE | non |  |
| `dateSoumission` | string (date-time) | non |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.

### `GET /api/candidatures/{candidatureId}`

Obtenir une candidature

**Rôle :** candidat, agent

**Accès : rôles `candidat` et `agent`.** Un candidat n'accède qu'à ses propres candidatures. Un agent n'accède qu'aux candidatures `SOUMISE` des concours de son établissement. Sinon : 404.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `candidatureId` | path | oui | string (uuid) | Identifiant de la candidature. |

**Réponses :**

- **200** : La candidature, avec ses pièces.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `numero` | string | oui | Numéro de dossier lisible, attribué par le serveur. |
| `statut` | BROUILLON \| SOUMISE \| PAYEE \| VALIDEE \| REJETEE | oui | `BROUILLON` : en préparation, modifiable. `SOUMISE` : envoyée, non modifiable. `PAYEE` : frais payés (événement `paiement.confirme`). `VALIDEE` : dossier accepté par un agent. `REJETEE` : dossier refusé par un agent, avec un motif. `VALIDEE` et `REJETEE` sont définitifs. |
| `candidat` | CandidatResume | oui | Identité courte d'un candidat, pour les listes et le détail agent. |
| `concours` | ConcoursReference | oui | Rappel du concours visé par une candidature. |
| `filiere` | FiliereReference | oui | Rappel de la filière choisie. |
| `pieces` | liste de Piece | oui |  |
| `motifRejet` | string | non | Présent seulement si le statut est `REJETEE`. Lisible du candidat. |
| `piecesManquantes` | liste de ACTE_NAISSANCE \| DIPLOME \| PHOTO_IDENTITE \| CNI \| RELEVE_NOTES \| AUTRE | oui | Types de pièces obligatoires non encore fournis. Calculé par le serveur, le client ne doit pas le recalculer. Vide quand le dossier est complet. |
| `dateCreation` | string (date-time) | non |  |
| `dateSoumission` | string (date-time) | non | Présente seulement quand la candidature est `SOUMISE`. |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `PUT /api/candidatures/{candidatureId}`

Modifier un brouillon

**Rôle :** candidat

**Accès : rôle `candidat`.** Permet de changer la filière choisie. Le contrôle d'éligibilité n'est pas refait : il porte sur le concours, pas sur la filière. Erreurs : - 400 `FILIERE_INVALIDE` : la filière n'est pas offerte par ce concours ; - 409 `CANDIDATURE_NON_MODIFIABLE` : la candidature n'est plus en `BROUILLON`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `candidatureId` | path | oui | string (uuid) | Identifiant de la candidature. |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `filiereId` | string (uuid) | oui | Une des filières offertes par le concours. |

**Réponses :**

- **200** : Candidature modifiée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `numero` | string | oui | Numéro de dossier lisible, attribué par le serveur. |
| `statut` | BROUILLON \| SOUMISE \| PAYEE \| VALIDEE \| REJETEE | oui | `BROUILLON` : en préparation, modifiable. `SOUMISE` : envoyée, non modifiable. `PAYEE` : frais payés (événement `paiement.confirme`). `VALIDEE` : dossier accepté par un agent. `REJETEE` : dossier refusé par un agent, avec un motif. `VALIDEE` et `REJETEE` sont définitifs. |
| `candidat` | CandidatResume | oui | Identité courte d'un candidat, pour les listes et le détail agent. |
| `concours` | ConcoursReference | oui | Rappel du concours visé par une candidature. |
| `filiere` | FiliereReference | oui | Rappel de la filière choisie. |
| `pieces` | liste de Piece | oui |  |
| `motifRejet` | string | non | Présent seulement si le statut est `REJETEE`. Lisible du candidat. |
| `piecesManquantes` | liste de ACTE_NAISSANCE \| DIPLOME \| PHOTO_IDENTITE \| CNI \| RELEVE_NOTES \| AUTRE | oui | Types de pièces obligatoires non encore fournis. Calculé par le serveur, le client ne doit pas le recalculer. Vide quand le dossier est complet. |
| `dateCreation` | string (date-time) | non |  |
| `dateSoumission` | string (date-time) | non | Présente seulement quand la candidature est `SOUMISE`. |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `POST /api/candidatures/{candidatureId}/soumission`

Soumettre une candidature

**Rôle :** candidat

**Accès : rôle `candidat`.** Pas de corps de requête. Passe la candidature de `BROUILLON` à `SOUMISE`. Elle n'est alors plus modifiable et devient visible par les agents. Erreurs 409 : - `PIECES_MANQUANTES` : au moins une pièce obligatoire n'a pas été fournie (voir `piecesManquantes` dans la candidature) ; - `INSCRIPTIONS_FERMEES` : le concours n'est plus ouvert aux inscriptions ; - `CANDIDATURE_NON_MODIFIABLE` : la candidature n'est pas en `BROUILLON`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `candidatureId` | path | oui | string (uuid) | Identifiant de la candidature. |

**Réponses :**

- **200** : Candidature soumise.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `numero` | string | oui | Numéro de dossier lisible, attribué par le serveur. |
| `statut` | BROUILLON \| SOUMISE \| PAYEE \| VALIDEE \| REJETEE | oui | `BROUILLON` : en préparation, modifiable. `SOUMISE` : envoyée, non modifiable. `PAYEE` : frais payés (événement `paiement.confirme`). `VALIDEE` : dossier accepté par un agent. `REJETEE` : dossier refusé par un agent, avec un motif. `VALIDEE` et `REJETEE` sont définitifs. |
| `candidat` | CandidatResume | oui | Identité courte d'un candidat, pour les listes et le détail agent. |
| `concours` | ConcoursReference | oui | Rappel du concours visé par une candidature. |
| `filiere` | FiliereReference | oui | Rappel de la filière choisie. |
| `pieces` | liste de Piece | oui |  |
| `motifRejet` | string | non | Présent seulement si le statut est `REJETEE`. Lisible du candidat. |
| `piecesManquantes` | liste de ACTE_NAISSANCE \| DIPLOME \| PHOTO_IDENTITE \| CNI \| RELEVE_NOTES \| AUTRE | oui | Types de pièces obligatoires non encore fournis. Calculé par le serveur, le client ne doit pas le recalculer. Vide quand le dossier est complet. |
| `dateCreation` | string (date-time) | non |  |
| `dateSoumission` | string (date-time) | non | Présente seulement quand la candidature est `SOUMISE`. |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `POST /api/candidatures/{candidatureId}/validation`

Valider un dossier

**Rôle :** agent

**Accès : agent** de l'établissement du concours (sinon `404`). Le dossier passe à `VALIDEE`, état définitif, et l'événement `dossier.valide` est publié. Erreurs : `409 PAIEMENT_REQUIS` (statut `SOUMISE`, frais non payés), `409 STATUT_INVALIDE` (`BROUILLON`, `VALIDEE` ou `REJETEE`). Règle provisoire : seul un dossier `PAYEE` peut être validé.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `candidatureId` | path | oui | string (uuid) |  |

**Réponses :**

- **200** : Dossier validé.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `numero` | string | oui |  |
| `statut` | BROUILLON \| SOUMISE \| PAYEE \| VALIDEE \| REJETEE | oui | `BROUILLON` : en préparation, modifiable. `SOUMISE` : envoyée, non modifiable. `PAYEE` : frais payés (événement `paiement.confirme`). `VALIDEE` : dossier accepté par un agent. `REJETEE` : dossier refusé par un agent, avec un motif. `VALIDEE` et `REJETEE` sont définitifs. |
| `decideLe` | string (date-time) | oui |  |
| `motifRejet` | string | non | Présent seulement si le statut est `REJETEE`. |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `POST /api/candidatures/{candidatureId}/rejet`

Rejeter un dossier

**Rôle :** agent

**Accès : agent** de l'établissement du concours (sinon `404`). Le dossier passe à `REJETEE`, état définitif, avec un motif que le candidat peut lire. Possible depuis `SOUMISE` ou `PAYEE` (`409 STATUT_INVALIDE` sinon). Le remboursement d'un dossier déjà payé n'est pas traité dans cette version. Publie `dossier.rejete`, sans le motif.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `candidatureId` | path | oui | string (uuid) |  |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `motif` | string | oui | Raison du rejet, visible du candidat. |

**Réponses :**

- **200** : Dossier rejeté.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `numero` | string | oui |  |
| `statut` | BROUILLON \| SOUMISE \| PAYEE \| VALIDEE \| REJETEE | oui | `BROUILLON` : en préparation, modifiable. `SOUMISE` : envoyée, non modifiable. `PAYEE` : frais payés (événement `paiement.confirme`). `VALIDEE` : dossier accepté par un agent. `REJETEE` : dossier refusé par un agent, avec un motif. `VALIDEE` et `REJETEE` sont définitifs. |
| `decideLe` | string (date-time) | oui |  |
| `motifRejet` | string | non | Présent seulement si le statut est `REJETEE`. |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

## centre-service

ConcoursCam - centre-service

### `GET /api/centres`

Lister les centres

**Rôle :** voir la description (route publique si aucun jeton n'est exigé).

Accès : public. Avec concoursId, seulement les centres ouverts pour ce concours.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | query | non | string (uuid) |  |

**Réponses :**

- **200** : Les centres

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `nom` | string | oui |  |
| `ville` | string | oui |  |
| `adresse` | string | non |  |
| `id` | string (uuid) | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.

### `POST /api/centres`

Créer un centre

**Rôle :** agent

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `nom` | string | oui |  |
| `ville` | string | oui |  |
| `adresse` | string | non |  |

**Réponses :**

- **201** : Créé

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `nom` | string | oui |  |
| `ville` | string | oui |  |
| `adresse` | string | non |  |
| `id` | string (uuid) | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `PUT /api/centres/{centreId}`

Modifier un centre

**Rôle :** agent

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `centreId` | path | oui | string (uuid) |  |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `nom` | string | oui |  |
| `ville` | string | oui |  |
| `adresse` | string | non |  |

**Réponses :**

- **200** : Modifié

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `nom` | string | oui |  |
| `ville` | string | oui |  |
| `adresse` | string | non |  |
| `id` | string (uuid) | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `DELETE /api/centres/{centreId}`

Supprimer un centre

**Rôle :** agent

409 CENTRE_UTILISE si des candidats y sont affectés.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `centreId` | path | oui | string (uuid) |  |

**Réponses :**

- **204** : Supprimé
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `GET /api/centres/{centreId}/salles`

Lister les salles d'un centre

**Rôle :** agent, surveillant

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `centreId` | path | oui | string (uuid) |  |

**Réponses :**

- **200** : Les salles

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `nom` | string | oui |  |
| `capacite` | integer | oui |  |
| `id` | string (uuid) | oui |  |
| `centreId` | string (uuid) | oui |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `POST /api/centres/{centreId}/salles`

Créer une salle

**Rôle :** agent

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `centreId` | path | oui | string (uuid) |  |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `nom` | string | oui |  |
| `capacite` | integer | oui |  |

**Réponses :**

- **201** : Créée

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `nom` | string | oui |  |
| `capacite` | integer | oui |  |
| `id` | string (uuid) | oui |  |
| `centreId` | string (uuid) | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `PUT /api/centres/{centreId}/salles/{salleId}`

Modifier une salle

**Rôle :** agent

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `centreId` | path | oui | string (uuid) |  |
| `salleId` | path | oui | string (uuid) |  |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `nom` | string | oui |  |
| `capacite` | integer | oui |  |

**Réponses :**

- **200** : Modifiée

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `nom` | string | oui |  |
| `capacite` | integer | oui |  |
| `id` | string (uuid) | oui |  |
| `centreId` | string (uuid) | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `DELETE /api/centres/{centreId}/salles/{salleId}`

Supprimer une salle

**Rôle :** agent

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `centreId` | path | oui | string (uuid) |  |
| `salleId` | path | oui | string (uuid) |  |

**Réponses :**

- **204** : Supprimée
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `PUT /api/centres/concours/{concoursId}/ouverts`

Fixer les centres ouverts pour un concours

**Rôle :** agent

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |

**Corps de la requête (JSON) :**

(libre)

**Réponses :**

- **204** : Enregistré
- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `POST /api/centres/concours/{concoursId}/repartition`

Répartir les candidats validés

**Rôle :** agent

409 CAPACITE_INSUFFISANTE (rien n'est affecté). Relancer ne place que les nouveaux validés, sans déplacer les autres.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `dateEpreuve` | string (date-time) | oui |  |

**Réponses :**

- **200** : Résumé

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `affectes` | integer | oui |  |
| `dejaAffectes` | integer | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `GET /api/centres/concours/{concoursId}/affectations`

Lister les affectations d'un concours

**Rôle :** agent

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |
| `page` | query | non | integer | Numéro de la page demandée, en commençant à 0. |
| `size` | query | non | integer | Nombre d'éléments par page (100 au maximum). |

**Réponses :**

- **200** : Liste paginée

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `page` | integer | oui | Numéro de la page renvoyée, en commençant à 0. |
| `size` | integer | oui | Nombre d'éléments demandés par page. |
| `totalElements` | integer (int64) | oui | Nombre total d'éléments, toutes pages confondues. |
| `totalPages` | integer | oui | Nombre total de pages. |
| `content` | liste de Affectation | oui |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `GET /api/centres/affectations/moi`

Mes affectations

**Rôle :** candidat

**Réponses :**

- **200** : Les affectations du candidat

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `candidatureId` | string (uuid) | oui |  |
| `numero` | string | oui |  |
| `concoursId` | string (uuid) | oui |  |
| `centre` | string | oui |  |
| `salle` | string | oui |  |
| `numeroPlace` | integer | oui |  |
| `dateEpreuve` | string (date-time) | oui |  |
| `present` | boolean | oui |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.

### `POST /api/centres/presences`

Enregistrer une présence (scan du QR code)

**Rôle :** surveillant

404 si le candidat n'a pas d'affectation. 409 PRESENCE_DEJA_ENREGISTREE.

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `candidatureId` | string (uuid) | oui |  |

**Réponses :**

- **201** : Présence enregistrée

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `candidatureId` | string (uuid) | oui |  |
| `numero` | string | oui |  |
| `concoursId` | string (uuid) | oui |  |
| `centre` | string | oui |  |
| `salle` | string | oui |  |
| `numeroPlace` | integer | oui |  |
| `dateEpreuve` | string (date-time) | oui |  |
| `present` | boolean | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

## concours-service

ConcoursCam - concours-service (catalogue)

### `GET /api/etablissements`

Lister les établissements

**Rôle :** public

**Accès : public.**

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `page` | query | non | integer | Numéro de la page demandée, en commençant à 0. |
| `size` | query | non | integer | Nombre d'éléments par page (100 au maximum). |
| `sort` | query | non | string | Tri au format `champ,direction`, où la direction est `asc` ou `desc`. Exemple : `intitule,asc`. |
| `region` | query | non | ADAMAOUA \| CENTRE \| EST \| EXTREME_NORD \| LITTORAL \| NORD \| NORD_OUEST \| OUEST \| SUD \| SUD_OUEST | Ne garder que les établissements de cette région. |
| `type` | query | non | GRANDE_ECOLE \| INSTITUT \| BTS \| AUTRE | Ne garder que ce type d'établissement. |
| `q` | query | non | string | Recherche dans le nom, le sigle et la ville. |

**Réponses :**

- **200** : Une page d'établissements.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `page` | integer | oui | Numéro de la page renvoyée, en commençant à 0. |
| `size` | integer | oui | Nombre d'éléments demandés par page. |
| `totalElements` | integer (int64) | oui | Nombre total d'éléments, toutes pages confondues. |
| `totalPages` | integer | oui | Nombre total de pages. |
| `content` | liste de Etablissement | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.

### `POST /api/etablissements`

Créer un établissement

**Rôle :** agent

**Accès : rôle `agent`.** Erreur 409 avec le code `DOUBLON` si un établissement du même nom existe déjà dans la même ville.

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `nom` | string | oui |  |
| `sigle` | string | non |  |
| `type` | GRANDE_ECOLE \| INSTITUT \| BTS \| AUTRE | oui |  |
| `region` | ADAMAOUA \| CENTRE \| EST \| EXTREME_NORD \| LITTORAL \| NORD \| NORD_OUEST \| OUEST \| SUD \| SUD_OUEST | oui | Les dix régions du Cameroun. |
| `ville` | string | oui |  |
| `adresse` | string | non |  |
| `email` | string (email) | non |  |
| `telephone` | string | non | Au format international, sans espace. |
| `siteWeb` | string (uri) | non |  |
| `dateCreation` | string (date-time) | non |  |

**Réponses :**

- **201** : Établissement créé.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `nom` | string | oui |  |
| `sigle` | string | non |  |
| `type` | GRANDE_ECOLE \| INSTITUT \| BTS \| AUTRE | oui |  |
| `region` | ADAMAOUA \| CENTRE \| EST \| EXTREME_NORD \| LITTORAL \| NORD \| NORD_OUEST \| OUEST \| SUD \| SUD_OUEST | oui | Les dix régions du Cameroun. |
| `ville` | string | oui |  |
| `adresse` | string | non |  |
| `email` | string (email) | non |  |
| `telephone` | string | non | Au format international, sans espace. |
| `siteWeb` | string (uri) | non |  |
| `dateCreation` | string (date-time) | non |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `GET /api/etablissements/{etablissementId}`

Obtenir un établissement

**Rôle :** public

**Accès : public.**

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `etablissementId` | path | oui | string (uuid) | Identifiant de l'établissement. |

**Réponses :**

- **200** : L'établissement.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `nom` | string | oui |  |
| `sigle` | string | non |  |
| `type` | GRANDE_ECOLE \| INSTITUT \| BTS \| AUTRE | oui |  |
| `region` | ADAMAOUA \| CENTRE \| EST \| EXTREME_NORD \| LITTORAL \| NORD \| NORD_OUEST \| OUEST \| SUD \| SUD_OUEST | oui | Les dix régions du Cameroun. |
| `ville` | string | oui |  |
| `adresse` | string | non |  |
| `email` | string (email) | non |  |
| `telephone` | string | non | Au format international, sans espace. |
| `siteWeb` | string (uri) | non |  |
| `dateCreation` | string (date-time) | non |  |

- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `PUT /api/etablissements/{etablissementId}`

Modifier un établissement

**Rôle :** agent

**Accès : rôle `agent`.** Remplace toutes les informations modifiables de l'établissement.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `etablissementId` | path | oui | string (uuid) | Identifiant de l'établissement. |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `nom` | string | oui |  |
| `sigle` | string | non |  |
| `type` | GRANDE_ECOLE \| INSTITUT \| BTS \| AUTRE | oui |  |
| `region` | ADAMAOUA \| CENTRE \| EST \| EXTREME_NORD \| LITTORAL \| NORD \| NORD_OUEST \| OUEST \| SUD \| SUD_OUEST | oui | Les dix régions du Cameroun. |
| `ville` | string | oui |  |
| `adresse` | string | non |  |
| `email` | string (email) | non |  |
| `telephone` | string | non | Au format international, sans espace. |
| `siteWeb` | string (uri) | non |  |
| `dateCreation` | string (date-time) | non |  |

**Réponses :**

- **200** : Établissement modifié.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `nom` | string | oui |  |
| `sigle` | string | non |  |
| `type` | GRANDE_ECOLE \| INSTITUT \| BTS \| AUTRE | oui |  |
| `region` | ADAMAOUA \| CENTRE \| EST \| EXTREME_NORD \| LITTORAL \| NORD \| NORD_OUEST \| OUEST \| SUD \| SUD_OUEST | oui | Les dix régions du Cameroun. |
| `ville` | string | oui |  |
| `adresse` | string | non |  |
| `email` | string (email) | non |  |
| `telephone` | string | non | Au format international, sans espace. |
| `siteWeb` | string (uri) | non |  |
| `dateCreation` | string (date-time) | non |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `GET /api/etablissements/{etablissementId}/filieres`

Lister les filières d'un établissement

**Rôle :** public

**Accès : public.** La liste n'est pas paginée.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `etablissementId` | path | oui | string (uuid) | Identifiant de l'établissement. |

**Réponses :**

- **200** : Les filières de l'établissement.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `etablissementId` | string (uuid) | non |  |
| `code` | string | oui | Code court, unique dans l'établissement. |
| `intitule` | string | oui |  |
| `description` | string | non |  |

- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `POST /api/etablissements/{etablissementId}/filieres`

Créer une filière

**Rôle :** agent

**Accès : rôle `agent`.** Erreur 409 avec le code `DOUBLON` si le `code` existe déjà dans cet établissement.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `etablissementId` | path | oui | string (uuid) | Identifiant de l'établissement. |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `etablissementId` | string (uuid) | non |  |
| `code` | string | oui | Code court, unique dans l'établissement. |
| `intitule` | string | oui |  |
| `description` | string | non |  |

**Réponses :**

- **201** : Filière créée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `etablissementId` | string (uuid) | non |  |
| `code` | string | oui | Code court, unique dans l'établissement. |
| `intitule` | string | oui |  |
| `description` | string | non |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `GET /api/filieres/{filiereId}`

Obtenir une filière

**Rôle :** public

**Accès : public.**

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `filiereId` | path | oui | string (uuid) | Identifiant de la filière. |

**Réponses :**

- **200** : La filière.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `etablissementId` | string (uuid) | non |  |
| `code` | string | oui | Code court, unique dans l'établissement. |
| `intitule` | string | oui |  |
| `description` | string | non |  |

- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `PUT /api/filieres/{filiereId}`

Modifier une filière

**Rôle :** agent

**Accès : rôle `agent`.**

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `filiereId` | path | oui | string (uuid) | Identifiant de la filière. |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `etablissementId` | string (uuid) | non |  |
| `code` | string | oui | Code court, unique dans l'établissement. |
| `intitule` | string | oui |  |
| `description` | string | non |  |

**Réponses :**

- **200** : Filière modifiée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | non |  |
| `etablissementId` | string (uuid) | non |  |
| `code` | string | oui | Code court, unique dans l'établissement. |
| `intitule` | string | oui |  |
| `description` | string | non |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `GET /api/concours`

Lister les concours

**Rôle :** public

**Accès : public.** Un utilisateur non agent ne voit que les concours `PUBLIE` et `CLOTURE`. Un agent voit aussi les `BROUILLON`. Pour l'écran « concours ouverts » du candidat, utiliser `inscriptionsOuvertes=true`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `page` | query | non | integer | Numéro de la page demandée, en commençant à 0. |
| `size` | query | non | integer | Nombre d'éléments par page (100 au maximum). |
| `sort` | query | non | string | Tri au format `champ,direction`, où la direction est `asc` ou `desc`. Exemple : `intitule,asc`. |
| `inscriptionsOuvertes` | query | non | boolean | Si `true`, ne garde que les concours dont les inscriptions sont ouvertes à l'instant de la requête. |
| `etablissementId` | query | non | string (uuid) | Ne garder que les concours de cet établissement. |
| `region` | query | non | ADAMAOUA \| CENTRE \| EST \| EXTREME_NORD \| LITTORAL \| NORD \| NORD_OUEST \| OUEST \| SUD \| SUD_OUEST | Ne garder que les concours dont l'établissement est dans cette région. |
| `session` | query | non | string | Ne garder que cette session. |
| `statut` | query | non | BROUILLON \| PUBLIE \| CLOTURE | Filtrer par statut. `BROUILLON` n'est accepté que pour un agent. |
| `q` | query | non | string | Recherche dans l'intitulé du concours et le nom de l'établissement. |

**Réponses :**

- **200** : Une page de concours.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `page` | integer | oui | Numéro de la page renvoyée, en commençant à 0. |
| `size` | integer | oui | Nombre d'éléments demandés par page. |
| `totalElements` | integer (int64) | oui | Nombre total d'éléments, toutes pages confondues. |
| `totalPages` | integer | oui | Nombre total de pages. |
| `content` | liste de ConcoursResume | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.

### `POST /api/concours`

Créer un concours

**Rôle :** agent

**Accès : rôle `agent`.** Le concours est créé en `BROUILLON`. Le calendrier, les règles d'éligibilité et les filières offertes peuvent être fournis tout de suite ou complétés ensuite avec `PUT /api/concours/{concoursId}`. Erreurs 400 possibles, en plus de la validation des champs : - `CALENDRIER_INVALIDE` : les dates ne sont pas dans l'ordre attendu ; - `FILIERE_INVALIDE` : une filière n'appartient pas à l'établissement du concours.

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `etablissementId` | string (uuid) | oui |  |
| `intitule` | string | oui |  |
| `description` | string | non |  |
| `session` | string | oui | Session du concours, par exemple l'année. |
| `fraisInscription` | integer | oui | Frais d'inscription en francs CFA (XAF), sans décimales. |
| `calendrier` | Calendrier | oui | Dates du concours. Elles doivent respecter l'ordre : `ouvertureInscriptions` < `clotureInscriptions` < `debutEpreuves` <= `finEpreuves` < `publicationResultats`. Sinon, erreur 400 avec le code `CALENDRIER_INVALIDE`. Les heures sont à l'heure du Cameroun (UTC+01:00). |
| `regles` | liste de RegleEligibilite | non |  |
| `filieres` | liste de FiliereOfferte | non |  |

**Réponses :**

- **201** : Concours créé, en `BROUILLON`.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `etablissement` | EtablissementResume | oui | Version courte d'un établissement, pour l'inclure dans un concours. |
| `intitule` | string | oui |  |
| `description` | string | non |  |
| `session` | string | oui |  |
| `fraisInscription` | integer | oui | En francs CFA (XAF). |
| `statut` | BROUILLON \| PUBLIE \| CLOTURE | oui | `BROUILLON` : en préparation, visible par les agents seulement. `PUBLIE` : visible de tous. `CLOTURE` : inscriptions fermées. |
| `inscriptionsOuvertes` | boolean | oui | `true` si le concours est `PUBLIE` et que l'instant présent est entre l'ouverture et la clôture des inscriptions. Calculé par le serveur, le client ne doit pas le recalculer. |
| `calendrier` | Calendrier | oui | Dates du concours. Elles doivent respecter l'ordre : `ouvertureInscriptions` < `clotureInscriptions` < `debutEpreuves` <= `finEpreuves` < `publicationResultats`. Sinon, erreur 400 avec le code `CALENDRIER_INVALIDE`. Les heures sont à l'heure du Cameroun (UTC+01:00). |
| `regles` | liste de RegleEligibilite | oui |  |
| `filieres` | liste de FiliereOfferte | oui |  |
| `dateCreation` | string (date-time) | non |  |
| `dateModification` | string (date-time) | non |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `GET /api/concours/{concoursId}`

Obtenir le détail d'un concours

**Rôle :** public

**Accès : public.** Renvoie le concours avec son calendrier, ses règles d'éligibilité et ses filières offertes. Un concours en `BROUILLON` renvoie 404 à tout utilisateur qui n'est pas agent.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) | Identifiant du concours. |

**Réponses :**

- **200** : Le concours.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `etablissement` | EtablissementResume | oui | Version courte d'un établissement, pour l'inclure dans un concours. |
| `intitule` | string | oui |  |
| `description` | string | non |  |
| `session` | string | oui |  |
| `fraisInscription` | integer | oui | En francs CFA (XAF). |
| `statut` | BROUILLON \| PUBLIE \| CLOTURE | oui | `BROUILLON` : en préparation, visible par les agents seulement. `PUBLIE` : visible de tous. `CLOTURE` : inscriptions fermées. |
| `inscriptionsOuvertes` | boolean | oui | `true` si le concours est `PUBLIE` et que l'instant présent est entre l'ouverture et la clôture des inscriptions. Calculé par le serveur, le client ne doit pas le recalculer. |
| `calendrier` | Calendrier | oui | Dates du concours. Elles doivent respecter l'ordre : `ouvertureInscriptions` < `clotureInscriptions` < `debutEpreuves` <= `finEpreuves` < `publicationResultats`. Sinon, erreur 400 avec le code `CALENDRIER_INVALIDE`. Les heures sont à l'heure du Cameroun (UTC+01:00). |
| `regles` | liste de RegleEligibilite | oui |  |
| `filieres` | liste de FiliereOfferte | oui |  |
| `dateCreation` | string (date-time) | non |  |
| `dateModification` | string (date-time) | non |  |

- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `PUT /api/concours/{concoursId}`

Modifier un concours

**Rôle :** agent

**Accès : rôle `agent`.** Remplace entièrement le contenu du concours : informations générales, calendrier, **la liste complète des règles** et **la liste complète des filières offertes**. Pour ne rien changer à une liste, la renvoyer telle quelle. Possible seulement si le concours est en `BROUILLON`. Sinon, erreur 409 avec le code `CONCOURS_NON_MODIFIABLE`. Pour ajuster uniquement les dates d'un concours publié, utiliser `PUT .../calendrier`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) | Identifiant du concours. |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `etablissementId` | string (uuid) | oui |  |
| `intitule` | string | oui |  |
| `description` | string | non |  |
| `session` | string | oui | Session du concours, par exemple l'année. |
| `fraisInscription` | integer | oui | Frais d'inscription en francs CFA (XAF), sans décimales. |
| `calendrier` | Calendrier | oui | Dates du concours. Elles doivent respecter l'ordre : `ouvertureInscriptions` < `clotureInscriptions` < `debutEpreuves` <= `finEpreuves` < `publicationResultats`. Sinon, erreur 400 avec le code `CALENDRIER_INVALIDE`. Les heures sont à l'heure du Cameroun (UTC+01:00). |
| `regles` | liste de RegleEligibilite | non |  |
| `filieres` | liste de FiliereOfferte | non |  |

**Réponses :**

- **200** : Concours modifié.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `etablissement` | EtablissementResume | oui | Version courte d'un établissement, pour l'inclure dans un concours. |
| `intitule` | string | oui |  |
| `description` | string | non |  |
| `session` | string | oui |  |
| `fraisInscription` | integer | oui | En francs CFA (XAF). |
| `statut` | BROUILLON \| PUBLIE \| CLOTURE | oui | `BROUILLON` : en préparation, visible par les agents seulement. `PUBLIE` : visible de tous. `CLOTURE` : inscriptions fermées. |
| `inscriptionsOuvertes` | boolean | oui | `true` si le concours est `PUBLIE` et que l'instant présent est entre l'ouverture et la clôture des inscriptions. Calculé par le serveur, le client ne doit pas le recalculer. |
| `calendrier` | Calendrier | oui | Dates du concours. Elles doivent respecter l'ordre : `ouvertureInscriptions` < `clotureInscriptions` < `debutEpreuves` <= `finEpreuves` < `publicationResultats`. Sinon, erreur 400 avec le code `CALENDRIER_INVALIDE`. Les heures sont à l'heure du Cameroun (UTC+01:00). |
| `regles` | liste de RegleEligibilite | oui |  |
| `filieres` | liste de FiliereOfferte | oui |  |
| `dateCreation` | string (date-time) | non |  |
| `dateModification` | string (date-time) | non |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `PUT /api/concours/{concoursId}/calendrier`

Ajuster le calendrier d'un concours

**Rôle :** agent

**Accès : rôle `agent`.** Permet par exemple de prolonger les inscriptions d'un concours déjà publié. Possible tant que le concours n'est pas `CLOTURE`. Sinon, erreur 409 avec le code `CONCOURS_NON_MODIFIABLE`. Erreur 400 avec le code `CALENDRIER_INVALIDE` si les dates ne sont pas dans l'ordre attendu.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) | Identifiant du concours. |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `ouvertureInscriptions` | string (date-time) | oui |  |
| `clotureInscriptions` | string (date-time) | oui |  |
| `debutEpreuves` | string (date) | oui |  |
| `finEpreuves` | string (date) | oui |  |
| `publicationResultats` | string (date-time) | non |  |

**Réponses :**

- **200** : Le concours avec son nouveau calendrier.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `etablissement` | EtablissementResume | oui | Version courte d'un établissement, pour l'inclure dans un concours. |
| `intitule` | string | oui |  |
| `description` | string | non |  |
| `session` | string | oui |  |
| `fraisInscription` | integer | oui | En francs CFA (XAF). |
| `statut` | BROUILLON \| PUBLIE \| CLOTURE | oui | `BROUILLON` : en préparation, visible par les agents seulement. `PUBLIE` : visible de tous. `CLOTURE` : inscriptions fermées. |
| `inscriptionsOuvertes` | boolean | oui | `true` si le concours est `PUBLIE` et que l'instant présent est entre l'ouverture et la clôture des inscriptions. Calculé par le serveur, le client ne doit pas le recalculer. |
| `calendrier` | Calendrier | oui | Dates du concours. Elles doivent respecter l'ordre : `ouvertureInscriptions` < `clotureInscriptions` < `debutEpreuves` <= `finEpreuves` < `publicationResultats`. Sinon, erreur 400 avec le code `CALENDRIER_INVALIDE`. Les heures sont à l'heure du Cameroun (UTC+01:00). |
| `regles` | liste de RegleEligibilite | oui |  |
| `filieres` | liste de FiliereOfferte | oui |  |
| `dateCreation` | string (date-time) | non |  |
| `dateModification` | string (date-time) | non |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `POST /api/concours/{concoursId}/publication`

Publier un concours

**Rôle :** agent

**Accès : rôle `agent`.** Pas de corps de requête. Passe le concours de `BROUILLON` à `PUBLIE`. Il devient visible par tous et les candidatures s'ouvrent à la date d'ouverture du calendrier. Erreur 409 : - `CONCOURS_INCOMPLET` : il manque un calendrier valide ou au moins une filière offerte avec des places ; - `CONCOURS_NON_MODIFIABLE` : le concours n'est pas en `BROUILLON`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) | Identifiant du concours. |

**Réponses :**

- **200** : Concours publié.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `etablissement` | EtablissementResume | oui | Version courte d'un établissement, pour l'inclure dans un concours. |
| `intitule` | string | oui |  |
| `description` | string | non |  |
| `session` | string | oui |  |
| `fraisInscription` | integer | oui | En francs CFA (XAF). |
| `statut` | BROUILLON \| PUBLIE \| CLOTURE | oui | `BROUILLON` : en préparation, visible par les agents seulement. `PUBLIE` : visible de tous. `CLOTURE` : inscriptions fermées. |
| `inscriptionsOuvertes` | boolean | oui | `true` si le concours est `PUBLIE` et que l'instant présent est entre l'ouverture et la clôture des inscriptions. Calculé par le serveur, le client ne doit pas le recalculer. |
| `calendrier` | Calendrier | oui | Dates du concours. Elles doivent respecter l'ordre : `ouvertureInscriptions` < `clotureInscriptions` < `debutEpreuves` <= `finEpreuves` < `publicationResultats`. Sinon, erreur 400 avec le code `CALENDRIER_INVALIDE`. Les heures sont à l'heure du Cameroun (UTC+01:00). |
| `regles` | liste de RegleEligibilite | oui |  |
| `filieres` | liste de FiliereOfferte | oui |  |
| `dateCreation` | string (date-time) | non |  |
| `dateModification` | string (date-time) | non |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `POST /api/concours/{concoursId}/cloture`

Clôturer un concours

**Rôle :** agent

**Accès : rôle `agent`.** Pas de corps de requête. Passe le concours de `PUBLIE` à `CLOTURE`. Les inscriptions sont fermées, quelle que soit la date de clôture du calendrier. Erreur 409 avec le code `ETAT_INVALIDE` si le concours n'est pas `PUBLIE`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) | Identifiant du concours. |

**Réponses :**

- **200** : Concours clôturé.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `etablissement` | EtablissementResume | oui | Version courte d'un établissement, pour l'inclure dans un concours. |
| `intitule` | string | oui |  |
| `description` | string | non |  |
| `session` | string | oui |  |
| `fraisInscription` | integer | oui | En francs CFA (XAF). |
| `statut` | BROUILLON \| PUBLIE \| CLOTURE | oui | `BROUILLON` : en préparation, visible par les agents seulement. `PUBLIE` : visible de tous. `CLOTURE` : inscriptions fermées. |
| `inscriptionsOuvertes` | boolean | oui | `true` si le concours est `PUBLIE` et que l'instant présent est entre l'ouverture et la clôture des inscriptions. Calculé par le serveur, le client ne doit pas le recalculer. |
| `calendrier` | Calendrier | oui | Dates du concours. Elles doivent respecter l'ordre : `ouvertureInscriptions` < `clotureInscriptions` < `debutEpreuves` <= `finEpreuves` < `publicationResultats`. Sinon, erreur 400 avec le code `CALENDRIER_INVALIDE`. Les heures sont à l'heure du Cameroun (UTC+01:00). |
| `regles` | liste de RegleEligibilite | oui |  |
| `filieres` | liste de FiliereOfferte | oui |  |
| `dateCreation` | string (date-time) | non |  |
| `dateModification` | string (date-time) | non |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

## deliberation-service

ConcoursCam - deliberation-service

### `GET /api/deliberations/concours/{concoursId}/epreuves`

Lister les épreuves d'un concours

**Rôle :** agent, president_jury

**Accès : agent, président du jury.**

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |

**Réponses :**

- **200** : Les épreuves, sans pagination (il y en a peu).

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `intitule` | string | oui |  |
| `coefficient` | number | oui |  |
| `dateEpreuve` | string (date-time) | oui |  |
| `id` | string (uuid) | oui |  |
| `concoursId` | string (uuid) | oui |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `POST /api/deliberations/concours/{concoursId}/epreuves`

Créer une épreuve

**Rôle :** agent

**Accès : agent.** Impossible une fois la délibération `CLOTUREE` (`409 DELIBERATION_CLOTUREE`).

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `intitule` | string | oui |  |
| `coefficient` | number | oui |  |
| `dateEpreuve` | string (date-time) | oui |  |

**Réponses :**

- **201** : Épreuve créée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `intitule` | string | oui |  |
| `coefficient` | number | oui |  |
| `dateEpreuve` | string (date-time) | oui |  |
| `id` | string (uuid) | oui |  |
| `concoursId` | string (uuid) | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `POST /api/deliberations/epreuves/{epreuveId}/copies`

Enregistrer une copie remise

**Rôle :** surveillant, agent

**Accès : surveillant, agent.** Enregistre la copie d'un candidat et lui attribue un numéro de copie anonyme. Le numéro de candidature n'est jamais renvoyé. Une copie par candidat et par épreuve (`409 COPIE_DEJA_ENREGISTREE`).

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `epreuveId` | path | oui | string (uuid) |  |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `numeroCandidature` | string | oui |  |

**Réponses :**

- **201** : Copie enregistrée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `epreuveId` | string (uuid) | oui |  |
| `numeroCopie` | string | oui | Numéro anonyme, sans lien lisible avec le candidat. |
| `statut` | A_CORRIGER \| CORRECTION_1 \| CORRIGEE \| ARBITRAGE_REQUIS \| ARBITREE | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `GET /api/deliberations/epreuves/{epreuveId}/copies-a-corriger`

Mes copies à corriger

**Rôle :** correcteur

**Accès : correcteur.** Les copies de l'épreuve que ce correcteur n'a pas encore corrigées, et qui ont moins de deux corrections. Seuls le numéro de copie et l'identifiant sont renvoyés.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `epreuveId` | path | oui | string (uuid) |  |
| `page` | query | non | integer | Numéro de la page demandée, en commençant à 0. |
| `size` | query | non | integer | Nombre d'éléments par page (100 au maximum). |

**Réponses :**

- **200** : Liste paginée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `page` | integer | oui | Numéro de la page renvoyée, en commençant à 0. |
| `size` | integer | oui | Nombre d'éléments demandés par page. |
| `totalElements` | integer (int64) | oui | Nombre total d'éléments, toutes pages confondues. |
| `totalPages` | integer | oui | Nombre total de pages. |
| `content` | liste de CopieACorriger | oui |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `PUT /api/deliberations/copies/{copieId}/correction`

Saisir ma note pour une copie

**Rôle :** correcteur

**Accès : correcteur.** Enregistre la note du correcteur connecté. Erreurs : `409 MEME_CORRECTEUR` (il a déjà corrigé cette copie), `409 COPIE_DEJA_CORRIGEE` (deux corrections existent déjà), `409 DELIBERATION_CLOTUREE`. Quand la deuxième note arrive, le statut de la copie devient `CORRIGEE` ou `ARBITRAGE_REQUIS`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `copieId` | path | oui | string (uuid) |  |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `note` | number | oui |  |

**Réponses :**

- **200** : Note enregistrée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `copieId` | string (uuid) | oui |  |
| `numeroCopie` | string | oui |  |
| `statut` | A_CORRIGER \| CORRECTION_1 \| CORRIGEE \| ARBITRAGE_REQUIS \| ARBITREE | oui |  |
| `noteFinale` | number | non | Présente seulement pour `CORRIGEE` et `ARBITREE`, et jamais renvoyée à un correcteur. |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `GET /api/deliberations/epreuves/{epreuveId}/ecarts`

Copies dont l'écart dépasse 3 points

**Rôle :** president_jury, agent

**Accès : président du jury, agent.** Copies en `ARBITRAGE_REQUIS` : les deux notes et l'écart. Le numéro de candidature n'est pas renvoyé.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `epreuveId` | path | oui | string (uuid) |  |
| `page` | query | non | integer | Numéro de la page demandée, en commençant à 0. |
| `size` | query | non | integer | Nombre d'éléments par page (100 au maximum). |

**Réponses :**

- **200** : Liste paginée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `page` | integer | oui | Numéro de la page renvoyée, en commençant à 0. |
| `size` | integer | oui | Nombre d'éléments demandés par page. |
| `totalElements` | integer (int64) | oui | Nombre total d'éléments, toutes pages confondues. |
| `totalPages` | integer | oui | Nombre total de pages. |
| `content` | liste de Ecart | oui |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `PUT /api/deliberations/copies/{copieId}/arbitrage`

Fixer la note finale d'une copie en écart

**Rôle :** president_jury

**Accès : président du jury.** Seulement pour une copie en `ARBITRAGE_REQUIS` (`409 ARBITRAGE_NON_REQUIS` sinon). La copie passe à `ARBITREE`. Le motif est conservé pour la traçabilité.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `copieId` | path | oui | string (uuid) |  |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `note` | number | oui |  |
| `motif` | string | oui |  |

**Réponses :**

- **200** : Note finale enregistrée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `copieId` | string (uuid) | oui |  |
| `numeroCopie` | string | oui |  |
| `statut` | A_CORRIGER \| CORRECTION_1 \| CORRIGEE \| ARBITRAGE_REQUIS \| ARBITREE | oui |  |
| `noteFinale` | number | non | Présente seulement pour `CORRIGEE` et `ARBITREE`, et jamais renvoyée à un correcteur. |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `GET /api/deliberations/concours/{concoursId}/quotas`

Quotas par filière

**Rôle :** agent, president_jury

**Accès : agent, président du jury.**

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |

**Réponses :**

- **200** : Un quota par filière du concours.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `filiereId` | string (uuid) | oui |  |
| `places` | integer | oui |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `PUT /api/deliberations/concours/{concoursId}/quotas`

Fixer les quotas par filière

**Rôle :** agent

**Accès : agent.** Remplace tous les quotas du concours. Impossible une fois la délibération `CLOTUREE` (`409 DELIBERATION_CLOTUREE`).

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `filiereId` | string (uuid) | oui |  |
| `places` | integer | oui |  |

**Réponses :**

- **200** : Quotas enregistrés.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `filiereId` | string (uuid) | oui |  |
| `places` | integer | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `POST /api/deliberations/concours/{concoursId}/calcul`

Calculer les moyennes et le classement

**Rôle :** president_jury

**Accès : président du jury.** Calcule la moyenne pondérée de chaque candidat, le classement par filière, et répartit en `ADMIS`, `LISTE_ATTENTE` et `REFUSE` selon les quotas. Peut être relancé tant que la délibération n'est pas `CLOTUREE`. Erreurs : `409 CORRECTIONS_INCOMPLETES`, `409 ARBITRAGES_EN_ATTENTE`, `409 QUOTAS_MANQUANTS`, `409 DELIBERATION_CLOTUREE`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |

**Réponses :**

- **200** : Calcul effectué.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `concoursId` | string (uuid) | oui |  |
| `nombreCandidats` | integer | oui |  |
| `nombreAdmis` | integer | oui |  |
| `nombreListeAttente` | integer | oui |  |
| `nombreRefuses` | integer | oui |  |
| `calculeLe` | string (date-time) | oui |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `GET /api/deliberations/concours/{concoursId}/classement`

Lire le classement

**Rôle :** president_jury, agent

**Accès : président du jury, agent.** Disponible dès que la délibération est `CALCULEE` (`409 CALCUL_NON_FAIT` avant).

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |
| `filiereId` | query | non | string (uuid) |  |
| `decision` | query | non | ADMIS \| LISTE_ATTENTE \| REFUSE |  |
| `page` | query | non | integer | Numéro de la page demandée, en commençant à 0. |
| `size` | query | non | integer | Nombre d'éléments par page (100 au maximum). |

**Réponses :**

- **200** : Liste paginée, triée par filière puis par rang.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `page` | integer | oui | Numéro de la page renvoyée, en commençant à 0. |
| `size` | integer | oui | Nombre d'éléments demandés par page. |
| `totalElements` | integer (int64) | oui | Nombre total d'éléments, toutes pages confondues. |
| `totalPages` | integer | oui | Nombre total de pages. |
| `content` | liste de LigneClassement | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `POST /api/deliberations/concours/{concoursId}/cloture`

Clôturer la délibération

**Rôle :** president_jury

**Accès : président du jury.** Rend les résultats définitifs et publie l'événement `deliberation.cloturee` (une seule fois). Erreurs : `409 CALCUL_NON_FAIT`, `409 DELIBERATION_CLOTUREE`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |

**Réponses :**

- **200** : Délibération clôturée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `concoursId` | string (uuid) | oui |  |
| `statut` | OUVERTE \| CALCULEE \| CLOTUREE | oui |  |
| `calculeLe` | string (date-time) | non |  |
| `clotureeLe` | string (date-time) | non |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `GET /api/deliberations/concours/{concoursId}`

État de la délibération

**Rôle :** agent, president_jury

**Accès : agent, président du jury.**

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |

**Réponses :**

- **200** : L'état courant.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `concoursId` | string (uuid) | oui |  |
| `statut` | OUVERTE \| CALCULEE \| CLOTUREE | oui |  |
| `calculeLe` | string (date-time) | non |  |
| `clotureeLe` | string (date-time) | non |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `GET /api/deliberations/concours/{concoursId}/resultats-definitifs`

Résultats définitifs (appel de service à service)

**Rôle :** service

**Accès : rôle `service`** (compte technique de resultat-service, à créer dans Keycloak). Mêmes lignes que le classement, mais seulement quand la délibération est `CLOTUREE` (`409 DELIBERATION_NON_CLOTUREE` sinon). Les agents et le président utilisent `/classement`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |
| `page` | query | non | integer | Numéro de la page demandée, en commençant à 0. |
| `size` | query | non | integer | Nombre d'éléments par page (100 au maximum). |

**Réponses :**

- **200** : Liste paginée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `page` | integer | oui | Numéro de la page renvoyée, en commençant à 0. |
| `size` | integer | oui | Nombre d'éléments demandés par page. |
| `totalElements` | integer (int64) | oui | Nombre total d'éléments, toutes pages confondues. |
| `totalPages` | integer | oui | Nombre total de pages. |
| `content` | liste de LigneClassement | oui |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

## document-service

ConcoursCam - document-service

### `GET /api/candidatures/{candidatureId}/pieces`

Lister les pièces d'une candidature

**Rôle :** candidat, agent

Accès : candidat (sa candidature) et agent.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `candidatureId` | path | oui | string (uuid) | Identifiant de la candidature. |

**Réponses :**

- **200** : Les pièces

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `type` | ACTE_NAISSANCE \| DIPLOME \| PHOTO_IDENTITE \| CNI \| RELEVE_NOTES \| AUTRE | oui | Types de pièces. Obligatoires : `ACTE_NAISSANCE`, `DIPLOME`, `PHOTO_IDENTITE`. Liste à valider avec le métier. |
| `nomFichier` | string | oui |  |
| `typeMime` | application/pdf \| image/jpeg \| image/png | oui |  |
| `taille` | integer | oui | Taille en octets. |
| `dateAjout` | string (date-time) | oui |  |
| `normalisee` | boolean | non | Vrai pour une photo d'identité normalisée. |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `POST /api/candidatures/{candidatureId}/pieces`

Ajouter une pièce

**Rôle :** candidat

**Accès : rôle `candidat`.** Envoi en `multipart/form-data`. Formats : PDF, JPEG, PNG. Taille maximale : 5 Mo. Une seule pièce par type, sauf `AUTRE` (5 au maximum) : envoyer un type déjà présent remplace la pièce précédente. Pour `PHOTO_IDENTITE`, la photo est normalisée (recadrage, taille, fond) et c'est la version normalisée qui est conservée. Erreurs 400 : `FICHIER_TROP_GROS`, `FORMAT_NON_ACCEPTE`, `TROP_DE_PIECES`, `PHOTO_INUTILISABLE` (visage non détecté ou image trop petite). Erreur 409 `CANDIDATURE_NON_MODIFIABLE` si la candidature n'est plus en `BROUILLON`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `candidatureId` | path | oui | string (uuid) | Identifiant de la candidature. |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `type` | ACTE_NAISSANCE \| DIPLOME \| PHOTO_IDENTITE \| CNI \| RELEVE_NOTES \| AUTRE | oui | Types de pièces. Obligatoires : `ACTE_NAISSANCE`, `DIPLOME`, `PHOTO_IDENTITE`. Liste à valider avec le métier. |
| `fichier` | string (binary) | oui |  |

**Réponses :**

- **201** : Pièce ajoutée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `type` | ACTE_NAISSANCE \| DIPLOME \| PHOTO_IDENTITE \| CNI \| RELEVE_NOTES \| AUTRE | oui | Types de pièces. Obligatoires : `ACTE_NAISSANCE`, `DIPLOME`, `PHOTO_IDENTITE`. Liste à valider avec le métier. |
| `nomFichier` | string | oui |  |
| `typeMime` | application/pdf \| image/jpeg \| image/png | oui |  |
| `taille` | integer | oui | Taille en octets. |
| `dateAjout` | string (date-time) | oui |  |
| `normalisee` | boolean | non | Vrai pour une photo d'identité normalisée. |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `DELETE /api/candidatures/{candidatureId}/pieces/{pieceId}`

Retirer une pièce

**Rôle :** candidat

**Accès : rôle `candidat`.** Erreur 409 `CANDIDATURE_NON_MODIFIABLE` si la candidature n'est plus en `BROUILLON`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `candidatureId` | path | oui | string (uuid) | Identifiant de la candidature. |
| `pieceId` | path | oui | string (uuid) | Identifiant de la pièce. |

**Réponses :**

- **204** : Pièce retirée
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.

### `GET /api/candidatures/{candidatureId}/pieces/{pieceId}/contenu`

Télécharger une pièce

**Rôle :** candidat, agent

**Accès : rôles `candidat` et `agent`.** Pour la photo d'identité, c'est la version normalisée.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `candidatureId` | path | oui | string (uuid) | Identifiant de la candidature. |
| `pieceId` | path | oui | string (uuid) | Identifiant de la pièce. |

**Réponses :**

- **200** : Le contenu du fichier.


- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `GET /api/documents/pieces`

Lister les pièces de plusieurs candidatures

**Rôle :** candidat, agent

Utilisée par candidature-service pour remplir `pieces` et `piecesManquantes`. **Ne rappelle pas candidature-service** (pas de boucle entre les deux services). Le candidat ne reçoit que ses pièces, l'agent que celles de son établissement ; les autres identifiants sont ignorés. Le statut du dossier n'est pas connu ici : la visibilité des brouillons est contrôlée par candidature-service. 100 identifiants au maximum (valeur provisoire).

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `candidatureId` | query | oui | liste de string (uuid) |  |

**Réponses :**

- **200** : Les pièces visibles.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `type` | ACTE_NAISSANCE \| DIPLOME \| PHOTO_IDENTITE \| CNI \| RELEVE_NOTES \| AUTRE | oui | Types de pièces. Obligatoires : `ACTE_NAISSANCE`, `DIPLOME`, `PHOTO_IDENTITE`. Liste à valider avec le métier. |
| `nomFichier` | string | oui |  |
| `typeMime` | application/pdf \| image/jpeg \| image/png | oui |  |
| `taille` | integer | oui | Taille en octets. |
| `dateAjout` | string (date-time) | oui |  |
| `normalisee` | boolean | non | Vrai pour une photo d'identité normalisée. |
| `candidatureId` | string (uuid) | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.

### `GET /api/documents/concours/{concoursId}/doublons`

Lister les pièces suspectées d'être dupliquées

**Rôle :** agent

Accès : agent. Une ligne par paire de candidatures ayant une pièce identique. Le rejet éventuel reste une décision de l'agent.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |

**Réponses :**

- **200** : Les doublons suspectés

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `pieceId` | string (uuid) | oui |  |
| `candidatureId` | string (uuid) | oui |  |
| `numero` | string | oui |  |
| `autreCandidatureId` | string (uuid) | oui |  |
| `autreNumero` | string | oui |  |
| `type` | ACTE_NAISSANCE \| DIPLOME \| PHOTO_IDENTITE \| CNI \| RELEVE_NOTES \| AUTRE | oui | Types de pièces. Obligatoires : `ACTE_NAISSANCE`, `DIPLOME`, `PHOTO_IDENTITE`. Liste à valider avec le métier. |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `GET /api/candidatures/{candidatureId}/convocation`

Télécharger la convocation PDF

**Rôle :** candidat, agent

**Accès : rôles `candidat` (sa candidature) et `agent`.** Le PDF contient le nom, le numéro, le centre, la salle, le numéro de place, la date de l'épreuve et un QR code. 404 `CONVOCATION_INDISPONIBLE` tant que le candidat n'est pas affecté à une salle.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `candidatureId` | path | oui | string (uuid) | Identifiant de la candidature. |

**Réponses :**

- **200** : La convocation


- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

## notification-service

ConcoursCam - notification-service

### `GET /api/notifications/moi`

Mes notifications

**Rôle :** candidat

**Accès : candidat.** Messages envoyés au candidat connecté, les plus récents d'abord.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `page` | query | non | integer | Numéro de la page demandée, en commençant à 0. |
| `size` | query | non | integer | Nombre d'éléments par page (100 au maximum). |

**Réponses :**

- **200** : Liste paginée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `page` | integer | oui | Numéro de la page renvoyée, en commençant à 0. |
| `size` | integer | oui | Nombre d'éléments demandés par page. |
| `totalElements` | integer (int64) | oui | Nombre total d'éléments, toutes pages confondues. |
| `totalPages` | integer | oui | Nombre total de pages. |
| `content` | liste de Notification | oui |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `GET /api/notifications`

Lister les notifications

**Rôle :** agent

**Accès : agent.** Notifications des concours de son établissement.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `page` | query | non | integer | Numéro de la page demandée, en commençant à 0. |
| `size` | query | non | integer | Nombre d'éléments par page (100 au maximum). |
| `canal` | query | non | SMS \| EMAIL |  |
| `statut` | query | non | EN_ATTENTE \| ENVOYE \| ECHEC |  |
| `candidatureId` | query | non | string (uuid) |  |

**Réponses :**

- **200** : Liste paginée.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `page` | integer | oui | Numéro de la page renvoyée, en commençant à 0. |
| `size` | integer | oui | Nombre d'éléments demandés par page. |
| `totalElements` | integer (int64) | oui | Nombre total d'éléments, toutes pages confondues. |
| `totalPages` | integer | oui | Nombre total de pages. |
| `content` | liste de Notification | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `POST /api/notifications/lots`

Lancer un envoi en lot

**Rôle :** agent

**Accès : agent.** Envoie un SMS à tous les candidats d'un concours de son établissement. Réponse immédiate `202` ; l'envoi se fait en arrière-plan. Suivre l'avancement avec `GET /api/notifications/lots/{id}`.

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `concoursId` | string (uuid) | oui |  |
| `type` | CONVOCATION \| RESULTATS \| ANNONCE | oui | `CONVOCATION` et `RESULTATS` utilisent le texte prévu par le service. `ANNONCE` exige `message`. |
| `message` | string | non | Texte libre, obligatoire seulement pour `ANNONCE`. |

**Réponses :**

- **202** : Lot accepté, envoi en cours.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `concoursId` | string (uuid) | oui |  |
| `type` | CONVOCATION \| RESULTATS \| ANNONCE | oui |  |
| `statut` | EN_COURS \| TERMINE | oui |  |
| `total` | integer | oui | Nombre de messages à envoyer. |
| `envoyes` | integer | oui |  |
| `echecs` | integer | oui |  |
| `creeLe` | string (date-time) | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `GET /api/notifications/lots/{id}`

Suivre un lot

**Rôle :** agent

**Accès : agent.** Avancement d'un envoi en lot.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `id` | path | oui | string (uuid) |  |

**Réponses :**

- **200** : Le lot.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `concoursId` | string (uuid) | oui |  |
| `type` | CONVOCATION \| RESULTATS \| ANNONCE | oui |  |
| `statut` | EN_COURS \| TERMINE | oui |  |
| `total` | integer | oui | Nombre de messages à envoyer. |
| `envoyes` | integer | oui |  |
| `echecs` | integer | oui |  |
| `creeLe` | string (date-time) | oui |  |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

## paiement-service

ConcoursCam - paiement-service

### `GET /api/paiements`

Lister des paiements

**Rôle :** candidat, agent

**Accès : rôles `candidat` et `agent`.** Un candidat obtient ses propres paiements. Un agent obtient ceux des concours de son établissement. Les plus récents d'abord par défaut.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `page` | query | non | integer | Numéro de la page demandée, en commençant à 0. |
| `size` | query | non | integer | Nombre d'éléments par page (100 au maximum). |
| `sort` | query | non | string | Tri au format `champ,direction`, où la direction est `asc` ou `desc`. Exemple : `intitule,asc`. |
| `candidatureId` | query | non | string (uuid) | Ne garder que les paiements de cette candidature. |
| `concoursId` | query | non | string (uuid) | Ne garder que les paiements de ce concours. |
| `statut` | query | non | EN_ATTENTE \| CONFIRME \| ECHEC \| EXPIRE | Ne garder que les paiements dans cet état. |

**Réponses :**

- **200** : Une page de paiements.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `page` | integer | oui | Numéro de la page renvoyée, en commençant à 0. |
| `size` | integer | oui | Nombre d'éléments demandés par page. |
| `totalElements` | integer (int64) | oui | Nombre total d'éléments, toutes pages confondues. |
| `totalPages` | integer | oui | Nombre total de pages. |
| `content` | liste de Paiement | oui |  |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.

### `POST /api/paiements`

Payer les frais d'inscription d'une candidature

**Rôle :** candidat

**Accès : rôle `candidat`.** Crée un paiement `EN_ATTENTE` et demande à l'opérateur d'envoyer une demande de confirmation sur le téléphone indiqué. Le candidat valide sur son téléphone ; le statut passe ensuite à `CONFIRME` ou `ECHEC` (consulter `GET /api/paiements/{paiementId}`). Le montant est celui des frais d'inscription du concours, connu du service : il ne se donne pas dans la requête. Erreurs 409 : - `DEJA_PAYE` : un paiement `CONFIRME` existe déjà pour cette candidature ; - `PAIEMENT_EN_COURS` : un paiement `EN_ATTENTE` existe déjà pour cette candidature. Erreur 404 : candidature inconnue, ou qui n'appartient pas au candidat. Si la candidature vient d'être soumise, réessayer dans quelques secondes (l'événement n'est peut-être pas encore arrivé).

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `candidatureId` | string (uuid) | oui | Candidature dont on paie les frais. |
| `operateur` | MTN_MOMO \| ORANGE_MONEY | oui | Opérateur Mobile Money (valeurs provisoires). |
| `telephone` | string | oui | Numéro Mobile Money du payeur, au format international (valeur provisoire : numéro camerounais commençant par +2376). |

**Réponses :**

- **202** : Paiement créé, en attente de la confirmation du candidat.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `candidatureId` | string (uuid) | oui |  |
| `concoursId` | string (uuid) | oui |  |
| `numeroCandidature` | string | non | Numéro lisible de la candidature. |
| `montant` | integer (int64) | oui | Frais payés, en francs CFA (XAF), sans décimales. |
| `operateur` | MTN_MOMO \| ORANGE_MONEY | oui | Opérateur Mobile Money (valeurs provisoires). |
| `telephoneMasque` | string | non | Numéro du payeur, partiellement masqué. Jamais le numéro complet. |
| `statut` | EN_ATTENTE \| CONFIRME \| ECHEC \| EXPIRE | oui | `EN_ATTENTE` : le candidat n'a pas encore confirmé. `CONFIRME`, `ECHEC` et `EXPIRE` sont définitifs. |
| `motifEchec` | string | non | Présent seulement si le statut est `ECHEC`. Valeurs provisoires : `SOLDE_INSUFFISANT`, `REFUSE_PAR_LE_CLIENT`, `REFUSE_PAR_OPERATEUR`. |
| `referenceOperateur` | string | non | Référence de la transaction chez l'opérateur. |
| `dateCreation` | string (date-time) | oui |  |
| `expireLe` | string (date-time) | oui | Au-delà, un paiement resté `EN_ATTENTE` passe à `EXPIRE`. |
| `dateConfirmation` | string (date-time) | non | Présent seulement si le statut est `CONFIRME`. |

- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **503** : L'opérateur Mobile Money ne répond pas. Rien n'a été débité : le candidat peut réessayer plus tard.

### `GET /api/paiements/{paiementId}`

Lire un paiement

**Rôle :** candidat, agent

**Accès : rôles `candidat` (le sien) et `agent` (son établissement).** Sert au suivi : le front peut interroger cette route toutes les quelques secondes tant que le statut est `EN_ATTENTE`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `paiementId` | path | oui | string (uuid) | Identifiant du paiement. |

**Réponses :**

- **200** : Le paiement.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `candidatureId` | string (uuid) | oui |  |
| `concoursId` | string (uuid) | oui |  |
| `numeroCandidature` | string | non | Numéro lisible de la candidature. |
| `montant` | integer (int64) | oui | Frais payés, en francs CFA (XAF), sans décimales. |
| `operateur` | MTN_MOMO \| ORANGE_MONEY | oui | Opérateur Mobile Money (valeurs provisoires). |
| `telephoneMasque` | string | non | Numéro du payeur, partiellement masqué. Jamais le numéro complet. |
| `statut` | EN_ATTENTE \| CONFIRME \| ECHEC \| EXPIRE | oui | `EN_ATTENTE` : le candidat n'a pas encore confirmé. `CONFIRME`, `ECHEC` et `EXPIRE` sont définitifs. |
| `motifEchec` | string | non | Présent seulement si le statut est `ECHEC`. Valeurs provisoires : `SOLDE_INSUFFISANT`, `REFUSE_PAR_LE_CLIENT`, `REFUSE_PAR_OPERATEUR`. |
| `referenceOperateur` | string | non | Référence de la transaction chez l'opérateur. |
| `dateCreation` | string (date-time) | oui |  |
| `expireLe` | string (date-time) | oui | Au-delà, un paiement resté `EN_ATTENTE` passe à `EXPIRE`. |
| `dateConfirmation` | string (date-time) | non | Présent seulement si le statut est `CONFIRME`. |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

### `POST /api/paiements/{paiementId}/verification`

Vérifier l'état d'un paiement auprès de l'opérateur

**Rôle :** candidat, agent

**Accès : rôles `candidat` (le sien) et `agent` (son établissement).** Pas de corps de requête. Interroge l'opérateur et met à jour le statut si besoin. Utile quand la confirmation de l'opérateur n'est pas arrivée (rapprochement). Sur un paiement déjà définitif, renvoie simplement le paiement.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `paiementId` | path | oui | string (uuid) | Identifiant du paiement. |

**Réponses :**

- **200** : Le paiement, avec son statut à jour.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `id` | string (uuid) | oui |  |
| `candidatureId` | string (uuid) | oui |  |
| `concoursId` | string (uuid) | oui |  |
| `numeroCandidature` | string | non | Numéro lisible de la candidature. |
| `montant` | integer (int64) | oui | Frais payés, en francs CFA (XAF), sans décimales. |
| `operateur` | MTN_MOMO \| ORANGE_MONEY | oui | Opérateur Mobile Money (valeurs provisoires). |
| `telephoneMasque` | string | non | Numéro du payeur, partiellement masqué. Jamais le numéro complet. |
| `statut` | EN_ATTENTE \| CONFIRME \| ECHEC \| EXPIRE | oui | `EN_ATTENTE` : le candidat n'a pas encore confirmé. `CONFIRME`, `ECHEC` et `EXPIRE` sont définitifs. |
| `motifEchec` | string | non | Présent seulement si le statut est `ECHEC`. Valeurs provisoires : `SOLDE_INSUFFISANT`, `REFUSE_PAR_LE_CLIENT`, `REFUSE_PAR_OPERATEUR`. |
| `referenceOperateur` | string | non | Référence de la transaction chez l'opérateur. |
| `dateCreation` | string (date-time) | oui |  |
| `expireLe` | string (date-time) | oui | Au-delà, un paiement resté `EN_ATTENTE` passe à `EXPIRE`. |
| `dateConfirmation` | string (date-time) | non | Présent seulement si le statut est `CONFIRME`. |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **503** : L'opérateur Mobile Money ne répond pas. Rien n'a été débité : le candidat peut réessayer plus tard.

### `POST /api/webhooks/paiements/{operateur}`

Recevoir la confirmation d'un paiement

**Réservé aux opérateurs Mobile Money** (signature HMAC dans `X-Signature`) : le front ne l'appelle pas.

**Accès : public, sans jeton Keycloak.** Réservé aux opérateurs. La requête est authentifiée par la signature de l'en-tête `X-Signature` (HMAC-SHA256 du corps, avec un secret partagé par opérateur). Cette route ne fait pas partie de l'API du front. Le traitement est idempotent : une même confirmation reçue deux fois ne change rien et renvoie 204. Si le paiement passe à `CONFIRME`, le service publie `paiement.confirme`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `operateur` | path | oui | MTN_MOMO \| ORANGE_MONEY | Opérateur qui envoie la confirmation. |
| `X-Signature` | header | oui | string | Signature HMAC-SHA256 du corps, en hexadécimal. |

**Corps de la requête (JSON) :**

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `reference` | string | oui | Référence de la transaction chez l'opérateur. |
| `resultat` | SUCCES \| ECHEC | oui |  |
| `montant` | integer (int64) | non | Montant débité, vérifié par le service avant de confirmer. |
| `motif` | string | non | Raison de l'échec, si `resultat` vaut `ECHEC`. |

**Réponses :**

- **204** : Confirmation prise en compte (ou déjà traitée).
- **400** : La requête est mal formée ou une valeur est invalide.
- **401** : Signature absente ou invalide (`SIGNATURE_INVALIDE`).
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).

## resultat-service

ConcoursCam - resultat-service

### `GET /api/resultats/concours/{concoursId}/candidats/{numero}`

Consulter un résultat par numéro de candidature

**Rôle :** voir la description (route publique si aucun jeton n'est exigé).

**Accès : public** (pas de jeton). Renvoie `404 RESULTAT_INTROUVABLE` si le concours n'est pas `PUBLIE` ou si le numéro n'existe pas. Réponse servie par le cache Redis ; l'en-tête `Cache-Control: public, max-age=60` permet aussi de la mettre en cache devant le service.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |
| `numero` | path | oui | string |  |

**Réponses :**

- **200** : Le résultat du candidat.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `numeroCandidature` | string | oui |  |
| `concoursId` | string (uuid) | oui |  |
| `decision` | ADMIS \| LISTE_ATTENTE \| REFUSE | oui |  |
| `filiereId` | string (uuid) | oui |  |
| `rang` | integer | oui | Rang dans la filière. |
| `moyenne` | number | oui |  |
| `rangListeAttente` | integer | non | Présent seulement pour `LISTE_ATTENTE`. |

- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **429** : Limite de débit dépassée (appliquée par la gateway, sur toutes les routes). Attendre le délai indiqué avant de réessayer.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `GET /api/resultats/concours/{concoursId}`

État de la publication

**Rôle :** agent

**Accès : agent.** `NON_DISPONIBLE` tant que la délibération n'est pas clôturée.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |

**Réponses :**

- **200** : L'état courant.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `concoursId` | string (uuid) | oui |  |
| `statut` | NON_DISPONIBLE \| PRET \| PUBLIE | oui |  |
| `nombreResultats` | integer | non | Nombre de lignes chargées. Absent si `NON_DISPONIBLE`. |
| `publieLe` | string (date-time) | non | Présent seulement si `PUBLIE`. |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `POST /api/resultats/concours/{concoursId}/publication`

Publier les résultats

**Rôle :** agent

**Accès : agent.** Rend les résultats visibles du public et publie `resultats.publies` (une seule fois). Erreurs : `409 RESULTATS_NON_PRETS` (statut autre que `PRET`), `409 DEJA_PUBLIES`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |

**Réponses :**

- **200** : Résultats publiés.

| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `concoursId` | string (uuid) | oui |  |
| `statut` | NON_DISPONIBLE \| PRET \| PUBLIE | oui |  |
| `nombreResultats` | integer | non | Nombre de lignes chargées. Absent si `NON_DISPONIBLE`. |
| `publieLe` | string (date-time) | non | Présent seulement si `PUBLIE`. |

- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `GET /api/resultats/concours/{concoursId}/liste-officielle`

Liste officielle (PDF)

**Rôle :** voir la description (route publique si aucun jeton n'est exigé).

**Accès : public**, après la publication seulement (`404 RESULTAT_INTROUVABLE` avant). PDF des admis et de la liste d'attente, par filière : rang, numéro de candidature, moyenne.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |
| `filiereId` | query | non | string (uuid) | Limite la liste à une filière. |

**Réponses :**

- **200** : Le fichier PDF.


- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **429** : Limite de débit dépassée (appliquée par la gateway, sur toutes les routes). Attendre le délai indiqué avant de réessayer.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

### `GET /api/resultats/concours/{concoursId}/export`

Export Excel des résultats

**Rôle :** agent

**Accès : agent.** Toutes les lignes (admis, liste d'attente, refusés), disponible dès que le concours est `PRET`.

| Paramètre | Où | Obligatoire | Type | Description |
|---|---|---|---|---|
| `concoursId` | path | oui | string (uuid) |  |

**Réponses :**

- **200** : Le fichier Excel (.xlsx).


- **401** : Jeton absent, invalide ou expiré. Le client doit se reconnecter.
- **403** : L'utilisateur est connecté, mais son rôle ne permet pas cette action.
- **404** : La ressource demandée n'existe pas (ou n'est pas visible pour ce rôle).
- **409** : L'action est impossible dans l'état actuel de la ressource, ou crée un doublon. Le `code` précise la raison.
- **500** : Erreur inattendue côté serveur. À signaler avec le `correlationId`.

