# Rapport de rattrapage des sprints — LogeCampus

> Ouvert le 7 décembre 2026. Délai raccourci : le travail des sprints S0 à S6 est remis à niveau par **un agent IA par membre**, lancés en parallèle sur des zones séparées (voir documentation/repartition-taches.md, section 2).
> Un premier agent « sprint S0 » a été arrêté en cours de route. Il a laissé des modifications non vérifiées : migrations V2 et OpenAPI de utilisateur, logement et bail ; thème et composants web et mobile ; renommage des vues web avec accents ; `.cursorrules` et `.github/`.
> **Interruption :** les 6 agents se sont arrêtés en même temps parce que la limite d'usage a été atteinte. Leur travail partiel reste dans l'arbre de travail et n'est pas vérifié dans son ensemble. Où chacun en était :
> - **Gildas :** paiement-service en cours, au début des tests Testcontainers.
> - **Georges :** utilisateur-service vert (27 tests annoncés) ; il commençait logement-service, bail-service n'est pas commencé.
> - **Abigaël :** cite-service en cours ; il lui restait le contrat OpenAPI.
> - **Loïc :** il commençait E01 en web.
> - **Patricia :** elle commençait les écrans mobiles, à partir de E01.
> - **Bertrand :** notification-service et maintenance-service en cours ; restaient l'infrastructure et les tests.
>
> Aucun rapport par membre n'est encore rempli.
> Aucun commit ni push n'est fait par les agents. Branche de travail : `gildas`.

Légende : ✅ fait et vérifié · ⚠️ fait, non vérifié ou partiel · ❌ non fait

## Contrats et zones partagées modifiés (relecture de Gildas)

_Liste tenue à jour par chaque agent : `backend/commun/`, `openapi.yaml`, schémas d'événements, `documentation/evenements.md`._

- `backend/cite-service/src/main/resources/static/openapi.yaml` (Abigaël) : contrat complet de `/api/cite/**` (sessions, candidatures, classement, attribution, liste d'attente, états des lieux) ; v0.2.0. Aucun schéma, topic ni fichier de `commun` modifié : publication du `candidature.attribuee` v1 existant.

- `backend/maintenance-service/src/main/resources/static/openapi.yaml` (Bertrand) : contrat complet de `/api/incidents/**` (signalement multipart, suivi, planification, résolution, confirmation, réouverture, indicateurs) ; v0.2.0. Événements `panne.signalee` et `incident.statut-change` v1 publiés avec en plus `bailleurId`, `etudiantId` (et `logementId`) facultatifs, permis par `additionalProperties: true` mais non documentés dans `evenements.md`.
- `backend/notification-service/src/main/resources/static/openapi.yaml` (Bertrand) : centre de notifications, préférences, appareils push ; v0.2.0. Aucun schéma, topic, fichier de `commun` ni `backend/pom.xml` modifié (seul `backend/gateway/pom.xml` reçoit `spring-security-test` en test).
- `backend/commun/.../evenement/Topics.java` (Gildas) : ajout de `RESERVATION_ANNULEE`, `PAIEMENT_REMBOURSE`, `LOYER_RELANCE`, `LOYER_EN_RETARD`, `CAUTION_RESTITUEE`, `CITE_CAUTION_RESTITUEE` ; `securite/Roles.java` : ajout de `SERVICE` (demande de Bertrand).
- `backend/commun/src/main/resources/schemas/` (Gildas) : 6 nouveaux schémas v1 (`reservation.annulee`, `paiement.rembourse`, `loyer.relance`, `loyer.en-retard`, `caution.restituee`, `cite.caution-restituee` pour Abigaël) ; champs facultatifs ajoutés, compatibles : `bail.signe.penaliteRetardFcfa`, `paiement.confirme.quittanceNumero`, `paiement.echoue.etudiantId`, `loyer.paye.moisCouverts`, `panne.signalee` et `incident.statut-change` : `bailleurId`, `etudiantId`, `logementId` (écart signalé par Bertrand, maintenant documenté).
- `documentation/evenements.md` (Gildas) : les mêmes topics et champs ; `infrastructure/kafka/create-topics.sh` : les 6 nouveaux topics.
- `backend/paiement-service/src/main/resources/static/openapi.yaml` (Gildas) : v0.3.0, ajout de `GET /api/soldes/collecte/rapprochement` et `GET /api/soldes/collecte/audit`.
- `backend/paiement-service/pom.xml` : `spring-cloud-starter-openfeign` ; `infrastructure/docker-compose.yml` : `MOMO_URL` et `MOMO_URL_RAPPEL` pour paiement-service ; `documentation/architecture.md` : sections 2.3 et 2.4.
- `backend/utilisateur-service/src/main/resources/static/openapi.yaml` (Georges) : v0.3.0, `GET /api/comptes/audit`, `GET /api/comptes/stats`, `GET /interne/bailleurs/{id}/coordonnees-retrait` (SERVICE, RG-10).
- `backend/logement-service/src/main/resources/static/openapi.yaml` (Georges) : v0.3.0, modération (signalements, `GET /api/logements/signalees`, suspension, rétablissement, classement), audit, stats ; `titre` et `visiteDisponible` facultatifs dans les conditions internes.
- `backend/bail-service/src/main/resources/static/openapi.yaml` (Georges) : v0.3.0, annulation de réservation, `GET /api/baux/{id}/etats-des-lieux`, résiliation, `/api/baux/stats`, `/interne/visites/effectuee` ; champs `motifAnnulation`, `cautionPayee`, `dateEffetResiliation`. Événements publiés selon les schémas existants (`reservation.annulee`, `bail.signe.penaliteRetardFcfa`), aucun schéma ni fichier de `commun` modifié.
- `backend/utilisateur-service/pom.xml` : `spring-boot-starter-mail` (e-mail OTP, EF-34) ; `backend/bail-service/pom.xml` : `spring-cloud-starter-openfeign` (contrôles immédiats vers logement et utilisateur). `backend/pom.xml` non modifié.

- Finitions du 7 décembre (Gildas) : `Topics.BAILLEUR_A_CORRIGER` et nouveau schéma `bailleur.a-corriger.v1` (EF-62) ; champs facultatifs compatibles `etudiantId`, `bailleurId` (et `logementId`) dans `visite.demandee`, `visite.decidee`, `dossier.depose`, `dossier.decide`, `loyer.paye` ; `documentation/evenements.md` et `infrastructure/kafka/create-topics.sh` mis à jour.
- `infrastructure/docker-compose.yml` : `MINIO_URL` pour utilisateur, logement, bail et cite ; compte de service de paiement-service ; attribution Keycloak d'utilisateur-service activée. `docker-compose.prod.yml` : secrets de service de paiement et d'utilisateur obligatoires. `.env.example` : `MINIO_URL`.

- Comparaison du 7 décembre : `utilisateur-service/openapi.yaml` v0.4.0 (création du compte bailleur ouverte à ETUDIANT, EF-05) ; `logement-service/openapi.yaml` v0.4.0 (duplication et loyers en lot EF-16, avis EF-08) ; migration `logement-service` V4 (avis, locataire et bailleur dans `bail_connu`) ; `notification-service/openapi.yaml` v0.3.0 (alertes EF-24, type ALERTE) ; passerelle : ADMIN sur `/api/logements/**` et `/api/baux/stats` ; `documentation/evenements.md` (notification abonnée à `annonce.publiee`), `architecture.md`, `interfaces.md` (E01, E03, E16, B04, A03).

## Rapports par membre


### Gildas

- S0 ✅ commun : 6 topics et schémas ajoutés (`reservation.annulee`, `paiement.rembourse`, `loyer.relance`, `loyer.en-retard`, `caution.restituee`, `cite.caution-restituee`), rôle `SERVICE`, test `SchemasTopicsTest` (chaque topic a son schéma, aucun champ téléphone, RG-02) ; ❌ UML, GitHub Projects (tâche humaine).
- S1 ✅ paiement-service : inscription de 500 FCFA, rappel signé HMAC et idempotent (référence unique, ligne verrouillée), reçu numéroté Q-AAAA-NNNNNN, `paiement.confirme` et `paiement.echoue`, échec sans effet, clé `Idempotency-Key`, patron State ; simulateur : opérateurs limités à mtn et orange (EF-02, EF-03, RG-01, RG-09).
- S2 ✅ recherche-service : index Elasticsearch alimenté par `annonce.*` et `bailleur.suspendu` (idempotent), catalogue public sans champ verrouillé, filtres campus, type, budget mensuel ou annuel, distance, disponibilité, tri, compteur, conseils, campus, recherche des inscrits par équipements, carte (EF-01, 17 à 19, 22, 23, RG-16).
- S3 ✅ caution calculée par le serveur (Feign vers logement), grand livre à deux comptes en insertion seule, crédit du solde virtuel, remboursement sur `reservation.annulee` (refus ou annulation du bailleur) (EF-30, 31, 40, RG-09) — TDD.
- S4 ✅ échéancier sur `bail.signe`, loyer d'un mois ou d'un an avec pénalité après délai de grâce, `loyer.paye`, quittance PDF, historique, solde, mouvements, retraits (≤ solde et ≤ liquidités disponibles, verrou), compte de collecte, relances J-3, J+1, J+7 (EF-35 à 41, 57, RG-10, 11) — TDD.
- S5 ✅ décompte RG-12 sur `bail.termine` et versement, `caution.restituee` ; rapprochement grand livre et simulateur (`GET /{op}/operations`) ; export CSV (EF-42, RG-12).
- S6 ⚠️ journal d'audit en insertion seule et `GET /api/soldes/collecte/audit` ✅ (EF-60) ; plan `tests/jmeter/recherche.jmx` et générateur de 10 000 annonces écrits mais **non lancés** (JMeter absent du poste) ; dossier d'architecture complété (section 2.3 et 2.4), sans nouveaux diagrammes.

**Vérification** : `mvn -f backend/pom.xml -pl commun,paiement-service,../infrastructure/momo-simulateur -am verify` → 8 + 57 + 4 tests, 0 échec ; `mvn -f backend/pom.xml -pl recherche-service -am verify` → 13 tests, 0 échec (Testcontainers PostgreSQL/PostGIS et Elasticsearch 8.15.3). Recherche RG-02 sur les DTO et schémas touchés : aucun champ interdit ; `ConfidentialiteRg02Test` vert dans les deux services.

**Reporté / questions ouvertes** :
- **Pour Georges** : paiement-service appelle `GET /interne/bailleurs/{id}/coordonnees-retrait` (`statut`, `operateurRetrait`, `numeroRetrait`) sur utilisateur-service ; cet endpoint n'existe pas encore. bail-service doit publier `reservation.annulee` et ajouter `penaliteRetardFcfa` dans `bail.signe`.
- RG-06 à arbitrer : pas de remboursement automatique pour EXPIREE ni ANNULATION_ETUDIANT. Remboursement ou restitution bloqué (tracé `…_BLOQUE`) si le bailleur a déjà retiré l'argent : à régulariser par l'administrateur.
- Sans outbox : un événement est perdu si Kafka est indisponible au moment du commit. Les appels Feign internes n'ont pas encore de jeton de service. Une inscription restée « En attente » sans rappel bloque une nouvelle tentative (contrat 409).
- Échéance au même jour que le début du bail ; pénalité appliquée une fois par échéance. Relances par tâche planifiée et non par RabbitMQ ; PDF généré à la demande (écart noté dans architecture.md).
- Nouvelle dépendance : `spring-cloud-starter-openfeign` dans paiement-service (version gérée par le BOM Spring Cloud, déjà utilisée par logement et maintenance ; prévue par architecture.md).

### Georges

- S0 ✅ Flyway des trois services, découpage domaine/application/infrastructure/api, patron State partout (bailleur, inscription, annonce, visite, dossier, réservation, bail), `ConfidentialiteRg02Test` vert.
- S1 ✅ utilisateur : compte bailleur multipart (pièces MinIO privées, URL signée admin, type réel et 5 Mo), validation/correction/refus/suspension, profil étudiant, inscription sur `paiement.confirme` (idempotent), OTP SMS simulé + e-mail SMTP (Mailpit) haché et horodaté ; logement : publication réservée au bailleur validé (Feign), photos ≤ 6 et 5 Mo, redimensionnement RabbitMQ (EF-04 à 16, 34, RG-02, 03, 15, 16).
- S2 ✅ logement : modification, archivage, favoris, occupation sur événements ; bail : visites gratuites (créneau converti `9H_11H` pour l'événement), dossiers avec étape E09 (EF-20, 21, 25, 26, 28, 29, RG-04).
- S3 ✅ réservation par caution reprise du logement, confirmée seulement sur `paiement.confirme` CAUTION, une seule par logement (+ index unique), expiration paramétrable 48 h par tâche planifiée — **TDD** (`ExpirationReservationTest`, rouge 9/9 puis vert) ; annulation étudiant/bailleur/refus → `reservation.annulee` ; bail brouillon, PDF PDFBox, signature OTP via utilisateur-service, `bail.signe` avec `penaliteRetardFcfa`, actif seulement avec caution (EF-30, 31, 33, 34, RG-05 à 09).
- S4 ✅ `loyer.en-retard` → EN_RETARD, `loyer.paye` → ACTIF ; états des lieux entrée/sortie avec photos (images seulement) et `GET /api/baux/{id}/etats-des-lieux` (demande mobile E10) ; résiliation avec préavis en configuration ; fin → `bail.termine` (EF-39, 42, 43, 54, RG-12).
- S5 ✅ logement : signalement après visite effectuée (Feign `/interne/visites/effectuee`), suspension/rétablissement/classement, `GET /api/logements/signalees` (vue A03 attendue par le web), suspension des annonces sur `bailleur.suspendu` ; journal d'audit en insertion seule dans utilisateur et logement (EF-32, 58, 60).
- S6 ✅ `/api/comptes/stats`, `/api/logements/stats` (taux d'occupation, loyer moyen par campus), `/api/baux/stats` (EF-59) ; `GET /interne/bailleurs/{id}/coordonnees-retrait` (rôle SERVICE, hors paquet `api`, demande de Gildas, RG-10).

**Vérification** : `mvn -o -f backend/pom.xml -pl utilisateur-service,logement-service,bail-service -am verify` → EXIT 0 ; 27 + 19 + 18 tests, 0 échec (Testcontainers PostGIS). Recherche `telephone|numeroMobileMoney|numeroRetrait` dans les DTO, réponses et événements touchés : seules sorties = saisie d'inscription et l'endpoint interne de retrait.

**Reporté / questions ouvertes** :
- paiement-service n'envoie pas encore de jeton `SERVICE` (pas d'intercepteur client_credentials) : sans lui, `coordonnees-retrait` répond 403. Les autres `/interne/**` acceptent tout jeton relayé.
- `paiement.echoue` ne porte ni `logementId` ni réservation : la réservation reste en attente (rien n'est réservé, RG-09). Le passage étudiant à PAIEMENT_EN_ATTENTE n'est déclenché par aucun événement.
- RG-06 : 48 h et préavis de 30 jours à arbitrer ; le logement est une seule unité pour RG-07. Nom du bailleur absent de `/signalees` (donnée d'utilisateur-service). Avis (EF-08) sans contrat : non faits. Rôle Keycloak ETUDIANT_INSCRIT attribué seulement si `KEYCLOAK_ADMIN_ACTIF=true`. `MINIO_URL` à ajouter à `.env.example` et au docker-compose (Bertrand).

### Abigaël

- S0 ❌ tableau GitHub Projects et affectation (tâche humaine) ; ✅ jeu de démo décrit dans `documentation/donnees-demo.md` (5 campus, 11 logements, 5 bailleurs, sessions de cité) — chargement par API non fait.
- S1 ✅ squelette cite-service complété (domaine/application/api/infrastructure, Flyway V2) ; ✅ scénarios de recette des parcours 1 à 6 (`documentation/recette.md`).
- S2 ✅ sessions et critères publiés à la création, figés (EF-49, RG-14) ; ✅ G01 ; ⚠️ recette du parcours 4 rédigée, non exécutée sur TEST.
- S3 ✅ candidature (matricule, niveau, pièces au type réel contrôlé, MinIO privé), statuts en patron State, rang indicatif (EF-50, 51) ; ⚠️ recette parcours 1 et 2 non exécutée.
- S4 ✅ score pondéré entier et classement reproductible en TDD, pondérations en configuration (EF-52, EF-61) ; ✅ G02.
- S5 ✅ attribution avec délai (72 h paramétrable) et `candidature.attribuee` après commit, expiration planifiée, désistement et réaffectation automatique à la liste d'attente, états des lieux entrée/sortie avec photos, caution restituée en TDD (EF-53 à 55) ; ✅ G03.
- S6 ✅ recette finale sur les 10 critères, scénario de soutenance (`recette.md`), guide utilisateur (`guide-utilisateur.md`) ; ⚠️ critères non exécutés sur TEST.

Vérification :
- `mvn -f backend/pom.xml -pl cite-service -am verify` : BUILD SUCCESS, 46 tests (dont `ParcoursCiteTest` de bout en bout sur PostgreSQL Testcontainers, `ClassementTest` et `CautionRestitueeTest` vus en échec avant le code, `ConfidentialiteRg02Test`).
- `frontend-web` : `npm run lint` sans erreur ; `npm run test` 86 tests verts (dont 9 pour G01 à G03) ; `vue-tsc` sans erreur dans `views/cite`.
- RG-02 : aucun `telephone`, `numeroMobileMoney`, `numeroRetrait` dans cite-service ni `views/cite`.

Reporté / questions ouvertes :
- Choix prudents à faire valider : caution de cité saisie par session (absente d'EF-49) ; situation sociale notée 0/50/100 sur trois niveaux ; délai d'acceptation de 72 h ; seules les dégradations absentes à l'entrée sont retenues (l'usure normale jamais) ; un seul candidat par étudiant et par session ; le désistement est refusé après l'ouverture de l'état des lieux d'entrée.
- La restitution de la caution n'est que calculée : aucun événement ni paiement n'est émis (pas de schéma pour la cité ; à voir avec Gildas).
- Pour Loïc : `PastilleStatut` n'a pas de domaine « cité » ; G01 à G03 passent le libellé français (ton neutre). Les bouchons de la cité sont dans `views/cite/bouchonsCite.ts`, branchés via `bouchonsActifs()`.
- Pour Bertrand : passer `MINIO_URL` à cite-service dans docker-compose ; créer les comptes de démo dans Keycloak.
- E14 (mobile, Patricia) : l'API est prête (`/api/cite/candidatures/moi`, pièces, dépôt, acceptation, désistement).

### Loïc

- ✅ **S0** — Projet Vue repris (thème `#14764F`, Inter, clair/sombre, variables de pastilles) ; bibliothèque : carte logement, pastille par domaine, ligne de liste, fenêtre de flux, carte montant, téléversement de photos, champ validé, message de retour, bandeau de verrouillage, état chargement/vide/erreur ; client HTTP (ProblemDetail, Idempotency-Key, multipart), types des contrats, bouchons en mémoire (`VITE_BOUCHONS=true`), stores Pinia (session, catalogue, favoris, compte bailleur), routeur avec rôles, connexion Keycloak PKCE. Maquettes : ❌ tâche humaine.
- ✅ **S1** — B01, B02 (correction et nouvelle soumission), A01 (motif obligatoire), B03 (bloqué si non validé, 1 à 6 photos). EF-05, 06, 09, 13, 56 ; RG-02, 03, 15.
- ✅ **S2** — E01 (filtres, bascule mensuel/annuel, compteur, conseils, favoris, équipements pour inscrits), E03 (verrouillée/complète, visite et dossier en fenêtre), B04, B06. EF-01, 10, 17 à 22, 25, 26, 28 ; RG-04, 05.
- ✅ **S3** — E02 et E04 (confirmation moyen/numéro masqué/montant, suivi jusqu'au rappel opérateur, « Réessayer » avec nouvelle clé), B05, B07 (brouillon, PDF, signature OTP SMS+e-mail, états des lieux, fin). EF-02, 03, 29, 30, 33 à 36, 54 ; RG-08, 09, 11.
- ✅ **S4** — B08 (solde, numéro masqué, mouvements, retraits ≤ solde, refus liquidités), A02. EF-40, 41, 57 ; RG-10.
- ✅ **S5** — B09 aligné sur l'openapi de maintenance-service (planifier, résoudre), A03 (suspension annonce/bailleur). EF-45 à 47, 58 ; RG-13, 16.
- ⚠️ **S6** — A04 fait (EF-59) ; responsive et accessibilité appliqués (≥ 44 px, Échap, `aria-live`, lien d'évitement) mais non audités sur appareil réel.
- **Vérification** — `npm run lint` : 0 erreur ; `npm run test` : 18 fichiers, 86 tests verts (dont RG-02 sur les bouchons, champs publics d'EF-01, paiement en échec sans effet, idempotence) ; `npm run build` (vue-tsc + vite) : OK. Grep RG-02 : `telephoneRetrait` seulement dans l'envoi de B01, aucun numéro en clair affiché. Aucun test contre le backend réel ni Keycloak réel.
- **Reporté / questions ouvertes** — (1) Contrats provisoires absents des openapi.yaml de logement-service (Georges) : `GET /api/logements/signalees`, `POST /api/logements/{id}/suspension`, `GET /api/logements/stats`. (2) Avis signalés (EF-08/58) : aucun contrat, non affichés en A03. (3) Les routes `/cite/**` exigent maintenant le rôle GESTIONNAIRE_CITE. (4) B05 : motif exigé côté web pour refuser un dossier ou demander des pièces (choix prudent, facultatif dans le contrat). (5) Après l'inscription, le rôle ETUDIANT_INSCRIT n'arrive qu'avec un nouveau jeton : reconnexion nécessaire hors bouchons. Aucune dépendance ajoutée, aucun contrat partagé modifié.

### Patricia

- S0 ✅ Projet Expo, barre d'onglets Catalogue/Visites/Dossier/Paiements/Plus, thème clair/sombre, composants (carte logement, pastille, fenêtre de flux, carte montant, champ, ligne de liste, bandeau, téléversement), zones ≥ 44 px. ⚠️ maquette E16 : tâche humaine.
- S1 ✅ Connexion Keycloak PKCE S256 (`expo-auth-session`, jetons en mémoire, rafraîchissement après inscription) ; E02 saisie/en attente/échec + Réessayer/confirmé avec reçu (EF-02, EF-03, RG-01, RG-09).
- S2 ✅ E01 (filtres, bascule mensuel/annuel, compteur, conseils, pagination ; EF-01, 17-19), E03 verrouillée/complète/sans caution (EF-21, RG-05), E15 (EF-20), E06 (EF-25), E07 (EF-26).
- S3 ✅ E08 (EF-28), E09 trois étapes (EF-29), E04 caution avec Idempotency-Key, sans montant envoyé (EF-30, EF-35), E05 (EF-38), E10 PDF + signature OTP horodatée (EF-33, EF-34).
- S4 ⚠️ E11 prochain loyer, échéance, quittance, historique ; E04 mois/année (EF-36, EF-37, RG-11) ✅. État des lieux dans E10 : affiché si lisible, mais aucun GET dans le contrat bail-service.
- S5 ✅ E12/E13 alignés sur le contrat maintenance (EF-44 à 48, RG-13), E14 aligné sur le contrat cité (création, pièces, dépôt, rang indicatif, acceptation, désistement ; EF-49 à 51, 53, RG-14).
- S6 ⚠️ E16 profil, centre et préférences de notification (contrat notification-service), cache local hors ligne, mode économie de données (EF-62, 63) ✅ ; APK : ❌ tâche humaine (build EAS en ligne, compte Expo).
- Dépendances ajoutées (mobile) : expo-auth-session, expo-crypto, expo-web-browser (PKCE), @react-native-async-storage/async-storage (cache), expo-constants, expo-file-system, expo-sharing (PDF), expo-image-picker (photos E13/E14) ; dev : @testing-library/react-native, react-test-renderer 19.0.0.
- Vérification : `cd mobile && npm run lint` (tsc strict) → 0 erreur ; `npm test` → 14 suites, 52 tests verts (bouchon RG-01/02/09, idempotence, flux E02/E03/E06/E09/E10/E14/E16). RG-02 : grep `telephone|numeroMobileMoney|numeroRetrait` sans résultat dans les types et réponses ; test dédié dans `bouchon.test.ts`. Non vérifié : exécution sur appareil/émulateur, connexion à un vrai Keycloak, appels HTTP réels.
- TDD : les tests de suivi de paiement et d'échec ont été écrits en même temps que le code, pas avant (calcul fait côté serveur).
- Questions ouvertes : (1) bail-service n'expose pas la lecture des états des lieux (E10 appelle `GET /api/baux/{id}/etats-des-lieux`, absent du contrat) ; (2) PDF bail/quittance téléchargés avec le jeton puis partagés (`expo-sharing`) — une URL signée serait plus simple ; (3) jetons non conservés au redémarrage (choix prudent, pas de stockage sécurisé ajouté) ; (4) limite photo 5 Mo vérifiée aussi côté client, en dur (le serveur reste l'autorité) ; (5) l'en-tête « Étudiant inscrit » suit `statutInscription` du profil.

### Bertrand

- S0 ✅ Compose du socle corrigé (émetteur Keycloak unique `localhost:8180` + clés lues en interne, `.env` facultatif, Mongo/MinIO/Mailpit branchés sur mes services), validé par `docker compose config` ; ✅ CI `depot` étendue (Compose PROD, royaume, JSON) ; ❌ protection des branches et serveur TEST (tâches humaines).
- S1 ✅ royaume Keycloak (rôle SERVICE, clients confidentiels par service, `tests-e2e` DEV/TEST, comptes de démo par script sans mot de passe versionné) ; ✅ passerelle : filtrage par rôle selon architecture.md 2.1, `/interne/**` refusé, limitation de débit Redis (OTP, paiements, retraits), en-têtes CSP/Referrer (9 tests) ; ⚠️ workflows `images` (GHCR + déploiement TEST par SSH) et `qualite` (SonarQube) prêts, non exécutés (secrets absents).
- S2 ✅ notification-service (EF-62, EF-63, RG-02) : abonnement à 16 topics, idempotence par eventId (Redis), centre de notifications, préférences par type, jetons push, file `notifications.envoi` 3 tentatives puis `notifications.envoi.erreurs` (testé sur RabbitMQ réel), SMS/push simulés, e-mail SMTP (Mailpit), annuaire simulé ou Keycloak ; OpenAPI v0.2.0 (37 tests).
- S3 ⚠️ Newman : socle, parcours 1 et 2, incident (polling des paiements, OTP lu dans Mailpit) ; Cypress : parcours bailleur B02-B04, A01, B09 + RG-02 ; workflow `e2e` contre TEST. Collection exécutée à vide (syntaxe OK), jamais contre un socle complet.
- S4 ✅ maintenance-service (EF-44, EF-45, RG-13) : MongoDB, signalement réservé au locataire à bail actif via Feign `GET /interne/baux/actif` (jeton de service ou jeton relayé, 503 si bail-service tombe), photo facultative (type réel, 5 Mo configurables, MinIO privé), patron State RECU→PLANIFIE→RESOLU, réponse du bailleur, OpenAPI v0.2.0.
- S5 ✅ confirmation, délai de traitement, réouverture (EF-46 à 48), `panne.signalee` / `incident.statut-change`, indicateurs A04 (EF-59) — 32 tests dont Mongo Testcontainers ; ✅ Prometheus (alertes), Grafana provisionné, ELK (Filebeat + Kibana) ; ✅ PROD à blanc : `docker-compose.prod.yml` complet (socle sans port, Traefik, Keycloak `auth.`), validé par `config` ; Ansible mis à jour.
- S6 ⚠️ OWASP ZAP (nuit, contre TEST) et Trivy (dépôt à chaque PR, images à chaque build) configurés, non exécutés ; ✅ `documentation/guide-installation.md` ; ❌ déploiement PROD final (tâche humaine, VM absente).

**Vérification** : `mvn -f backend/pom.xml -pl gateway,maintenance-service,notification-service -am verify` → BUILD SUCCESS (gateway 9, maintenance 32, notification 37 tests, Testcontainers Mongo/Redis/RabbitMQ sur Docker local) ; `docker compose ... --profile socle --profile services --profile observabilite config -q` → OK ; Compose PROD avec `.env` factice → OK ; grep RG-02 : seul le nom d'attribut Keycloak `telephone` en configuration interne.

**Reporté / questions ouvertes** : (1) les payloads `visite.decidee`, `dossier.decide`, `visite.demandee`, `dossier.depose`, `paiement.echoue`, `loyer.paye` n'ont pas de destinataire : notification-service lit `etudiantId`/`bailleurId` facultatifs s'ils sont présents, sinon n'envoie rien — à ajouter par Gildas (champs facultatifs compatibles) ; la maintenance les envoie déjà (`additionalProperties: true`). (2) Aucun événement pour « compte à corriger » (EF-62). (3) Numéro et e-mail lus dans Keycloak (attribut `telephone`) : à confirmer avec Georges. (4) `Roles` de commun n'a pas SERVICE. (5) Idempotence de notification en Redis et non en table `evenement_traite`. (6) Rôle par défaut ETUDIANT donné aussi aux bailleurs. (7) Bailleur averti aussi à la réouverture d'un incident (choix prudent, EF-47). (8) Photos d'incident non envoyées à `photos.redimensionnement` (format du message non défini).

## Bilan de la vérification d'ensemble (7 décembre 2026)

- `mvn -o -f backend/pom.xml verify` (tous les modules) : EXIT 0, 266 tests, 0 échec, 0 ignoré.
- `frontend-web` : `npm run lint` OK, `npm run test` 86/86. `mobile` : `npm run lint` OK, `npm test` 52/52.
- Points transverses encore ouverts :
  - paiement-service n'envoie pas de jeton SERVICE vers `/interne/bailleurs/{id}/coordonnees-retrait` (403 hors tests ; RG-10).
  - `MINIO_URL` absent pour cite-service et dans `.env.example`.
  - À arbitrer par l'équipe : RG-06 (48 h et remboursement), préavis de 30 jours, caution et barème de la cité, contrat des avis (EF-08), perte d'événements si Kafka tombe (pas d'outbox).
  - Jamais exécutés : recette sur TEST, Newman/Cypress contre les services, JMeter, ZAP, Trivy, SonarQube, APK, déploiement PROD.

## Finitions après les agents (7 décembre 2026)

- ✅ **RG-10** : paiement-service obtient un jeton « client credentials » (rôle SERVICE) pour lire les coordonnées de retrait ; jeton relayé seulement sans compte de service (DEV). `FournisseurJetonServiceTest` : 5 tests vus en échec puis verts.
- ✅ **MinIO** : `MINIO_URL` passé à tous les services qui l'utilisent (Compose DEV ; déjà présent en PROD).
- ✅ **ETUDIANT_INSCRIT** : attribution Keycloak activée dans Compose (secret du royaume en DEV, obligatoire en PROD).
- ✅ **EF-62** : nouvel événement `bailleur.a-corriger` publié par utilisateur-service ; notification-service écoute aussi `bailleur.a-corriger`, `reservation.annulee`, `paiement.rembourse`, `loyer.relance`, `loyer.en-retard`, `caution.restituee`, `cite.caution-restituee` (6 nouveaux tests de rédaction vus en échec puis verts).
- ✅ **Destinataires** : bail-service et paiement-service publient `etudiantId` et `bailleurId` dans `visite.*`, `dossier.*` et `loyer.paye` ; tests de parcours étendus.
- ✅ **EF-54** : cite-service publie `cite.caution-restituee` après signature de la sortie (assertion ajoutée au parcours de la cité, non montrée en échec avant le code).
- ✅ **Web** : statuts de la cité colorés dans les pastilles de G01 à G03 (test vu en échec puis vert).
- ✅ Vérification : `mvn -o -f backend/pom.xml verify` EXIT 0 (tous modules, 0 échec) ; web lint + 87/87 + build ; mobile 52/52.
- ✅ Vérification croisée : tous les chemins `/api/**` appelés par le web et le mobile existent dans les contrats OpenAPI.

**Restent à trancher (équipe)** : création du compte bailleur (comment un utilisateur obtient le rôle BAILLEUR, alors que l'inscription Keycloak donne ETUDIANT par défaut ; EF-05) ; RG-06 (48 h et remboursement) ; préavis de 30 jours ; caution et barème de la cité ; contrat des avis (EF-08) ; outbox Kafka ; paiement resté « En attente » sans rappel ; redimensionnement des photos d'incident.
**Restent humains ou hors poste** : GitHub Projects, maquettes, UML, protection des branches, serveur TEST, recette sur TEST, Newman/Cypress contre les services, JMeter, ZAP, Trivy, SonarQube, APK, déploiement PROD.

## Comparaison avec le cahier des charges et compléments (7 décembre 2026)

Traçabilité exigence → code et tests sur les 63 EF et 17 RG : toutes les exigences M et S ont du code et, sauf EF-11, 27, 37, 38, 46, des tests qui les citent. Les exigences C (Could) EF-08, EF-16, EF-24 et RG-17 n'étaient pas faites ; EF-61 reste en configuration (pas d'écran de paramétrage).

- ✅ **EF-05** (décision de l'équipe : bascule à la création) : un compte ETUDIANT dépose son dossier bailleur et Keycloak remplace ETUDIANT par BAILLEUR ; refusé à un étudiant inscrit ; le web se reconnecte pour obtenir le nouveau rôle.
- ✅ **EF-16** : dupliquer une annonce (sans photos, catalogue à la première photo) ; loyers de plusieurs annonces en lot, tout ou rien (B04).
- ✅ **EF-08, RG-17** : avis 1 à 5 sur un logement et son bailleur, réservés au locataire ayant signé un bail avec ce bailleur (connu par `bail.signe`, sans appel synchrone) ; auteur jamais exposé ; commentaire contenant un numéro refusé (RG-02) ; signalement et modération en A03, tracés au journal (EF-58, EF-60) ; E03 web et mobile.
- ✅ **EF-24** : alertes (campus, type, loyer maximal ; 5 au plus, valeur configurable) dans notification-service, déclenchées par `annonce.publiee` ; comparaison de 2 à 3 logements sur les champs publics (E01 web et mobile) ; alertes listées dans E16.
- ✅ **Correction passerelle** : l'administrateur était refusé sur `/api/logements/**` et `/api/baux/stats`, donc A03 et A04 étaient inaccessibles en dehors des bouchons.
- **Vérification** : `mvn -o -f backend/pom.xml verify` EXIT 0, 299 tests, 0 échec ; web : lint, 100/100, build ; mobile : lint, 55/55. Chaque nouveau test a été vu en échec avant le code.
- **Reste** : EF-61 sans écran (paramètres en configuration) ; tests nommés manquants pour EF-11, 27, 37, 38, 46 (fonctions présentes) ; recette, Newman, Cypress, JMeter, ZAP, Trivy, SonarQube, APK, PROD toujours non exécutés.
