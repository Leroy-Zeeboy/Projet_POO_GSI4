# Rapport de projet — LogeCampus

> Projet 8 · Plateforme de recherche, de réservation et de gestion des logements étudiants au Cameroun · Équipe de 6 · Rapport du 7 décembre 2026
>
> Ce rapport présente l'application réalisée : besoins, conception, réalisation, tests, organisation et bilan. Les détails font foi dans les documents de référence cités : [cahier-des-charges.md](cahier-des-charges.md), [architecture.md](architecture.md), [interfaces.md](interfaces.md), [evenements.md](evenements.md), [recette.md](recette.md).

## Résumé

Autour des campus camerounais, le logement étudiant fonctionne de façon informelle : annonces non vérifiées, démarcheurs qui encaissent des frais de visite, cautions non restituées. LogeCampus répond par une plateforme qui se place entre l'étudiant et le bailleur :

- seuls des **bailleurs vérifiés** publient ;
- le **catalogue est public**, et les informations complètes sont débloquées par une **inscription étudiante unique de 500 FCFA** ;
- il n'existe **aucun contact direct** : ni téléphone du bailleur, ni messagerie ;
- **LogeCampus encaisse tous les paiements** par Mobile Money, émet une quittance numérotée et crédite un **solde virtuel** au bailleur, qui le retire vers son seul numéro enregistré.

L'application couvre aussi la maintenance (incidents avec photo) et la cité universitaire (candidatures, classement, attribution, états des lieux). Elle est composée de **8 microservices Spring Boot** derrière une passerelle, d'un **site web Vue 3** et d'une **application mobile React Native**. À la date du rapport, **454 tests automatiques** sont verts (299 backend, 100 web, 55 mobile) ; la recette sur l'environnement de test et les contrôles de sécurité restent à exécuter.

## 1. Introduction

### 1.1 Contexte

Les étudiants des campus de Yaoundé I (Ngoa-Ekellé), Douala, Dschang, Buéa et Soa cherchent un logement dans un marché sans garanties : offres diffusées sur WhatsApp, impossibles à vérifier, frais de visite exigés par des intermédiaires, argent versé sans reçu. Côté bailleurs, la visibilité est faible et le suivi des loyers se fait à la main.

### 1.2 Problématique

Comment offrir une plateforme de confiance qui rende les offres visibles et vérifiables, sécurise les paiements et les engagements (caution, loyers, bail) et organise le suivi des pannes, y compris dans les cités universitaires ?

### 1.3 Objectifs

| Objectif | Réponse de l'application |
| --- | --- |
| Fiabiliser l'offre | Vérification des pièces du bailleur par l'administrateur, badge « Vérifié » |
| Simplifier la recherche | Catalogue public filtré par campus, type et budget, en loyer mensuel ou annuel |
| Rendre le contact inutile | Visite, dossier, réservation, bail et paiement entièrement dans l'application |
| Sécuriser l'argent | Encaissement par LogeCampus, quittance numérotée, grand livre non modifiable |
| Formaliser la relation | Dossier accepté par le bailleur, bail numérique signé par OTP |
| Suivre la maintenance | Incident avec photo, réponse du bailleur, confirmation par le locataire |
| Équiper la cité universitaire | Session, critères publiés, classement reproductible, états des lieux |
| Piloter | Validation des bailleurs, modération, compte de collecte, tableau de bord |

## 2. Analyse des besoins

### 2.1 Acteurs

| Acteur | Rôle |
| --- | --- |
| Visiteur | Consulte le catalogue public, sans compte |
| Étudiant inscrit | Après 500 FCFA : fiche complète, visites, dossiers, réservation, bail, loyers, incidents, cité, avis |
| Bailleur | Fait valider ses pièces, publie, décide des dossiers, signe les baux, retire son solde |
| Gestionnaire de cité | Sessions de candidatures, classement, attribution, états des lieux |
| Administrateur | Valide ou refuse les bailleurs, modère annonces et avis, suit le compte de collecte |

### 2.2 Exigences fonctionnelles

Le cahier des charges compte **63 exigences fonctionnelles** (EF-01 à EF-63), classées M (indispensable), S (souhaitable) ou C (facultative), réparties en neuf domaines : comptes et vérification, biens, recherche, visites et réservation, bail et paiements, maintenance, cité, administration, notifications.

### 2.3 Règles de gestion clés

Parmi les **17 règles de gestion**, cinq structurent toute l'application :

- **RG-01** : les informations complètes ne sont visibles qu'après paiement confirmé de l'inscription de 500 FCFA.
- **RG-02** : le téléphone du bailleur n'est jamais affiché ni transmis ; il n'y a aucune messagerie.
- **RG-09** : tout paiement est encaissé par LogeCampus ; seul le rappel signé de l'opérateur le confirme ; un paiement en échec ne réserve, ne débloque et ne crédite rien.
- **RG-10** : un retrait ne part que vers le numéro enregistré du bailleur validé, dans la limite de son solde et des liquidités du compte de collecte.
- **RG-07** : une chambre n'a qu'une réservation active ou un bail actif à la fois.

### 2.4 Exigences non fonctionnelles

- **Performance** : recherche en moins de 1,5 s au 95e centile pour 10 000 annonces ; écrans utilisables en 3G (images optimisées, pagination, cache).
- **Sécurité** : authentification centralisée, rôles, pièces d'identité privées, aucun secret dans le code, scans de dépendances et d'images.
- **Utilisabilité** : interfaces en français, thèmes clair et sombre, zones tactiles d'au moins 44 px, mode économie de données.
- **Maintenabilité** : découpage identique de chaque service, contrats OpenAPI et schémas d'événements versionnés.

## 3. Conception

### 3.1 Architecture logique

![Architecture logique de LogeCampus](images/architecture-logique.png){width=15cm}

Les clients web et mobile passent tous par une **passerelle Spring Cloud Gateway** qui vérifie le jeton **Keycloak**. Les services sont découverts par **Consul**. Chaque service possède **sa propre base**. Les services échangent des **événements métier par Kafka** et des **tâches par RabbitMQ** ; un appel direct (OpenFeign) n'est utilisé que pour un contrôle immédiat, par exemple « ce bailleur est-il validé ? » ou « cet étudiant a-t-il un bail actif ? ».

### 3.2 Découpage en services

| Service | Responsabilité | Base |
| --- | --- | --- |
| utilisateur | Comptes bailleurs, pièces, validation ; profil et statut de l'étudiant ; codes OTP | PostgreSQL |
| logement | Annonces, photos, favoris, modération, avis | PostgreSQL + PostGIS |
| recherche | Catalogue public, en lecture seule, alimenté par les événements | Elasticsearch |
| bail | Visites, dossiers, réservations, baux, états des lieux | PostgreSQL |
| paiement | Paiements, quittances, grand livre, soldes, retraits, échéancier | PostgreSQL |
| maintenance | Incidents | MongoDB |
| cite | Cité universitaire | PostgreSQL |
| notification | SMS, e-mail, push, centre de notifications, alertes | Redis |

Un simulateur Mobile Money (MTN et Orange) reproduit l'encaissement, le décaissement et les rappels signés pour le développement et les tests.

### 3.3 Organisation interne d'un service

Chaque service suit le même découpage : `api` (contrôleurs, DTO), `application` (cas d'utilisation, transactions), `domaine` (entités, états, calculs, sans dépendance au framework) et `infrastructure` (persistance, Kafka, RabbitMQ, stockage, clients externes). Le domaine pur permet de tester les calculs sans base ni serveur.

### 3.4 Cycles de vie : patron State

Toute entité à cycle de vie est modélisée avec le **patron State** : compte bailleur, inscription, annonce, dossier, réservation, paiement, bail, incident, candidature, avis. Chaque état sait quelles actions il autorise ; une transition interdite lève une même exception, traduite en réponse HTTP 409. Il n'existe pas de tests de statut dispersés dans le code.

Exemple, le bail : brouillon → en attente de signatures → signé → actif → terminé, avec les branches « en retard » et « résilié ».

### 3.5 Modèle de l'argent

Le chemin de l'argent est le chemin critique du projet :

1. L'étudiant paie par Mobile Money ; le paiement est « en attente ».
2. L'opérateur rappelle LogeCampus avec une **signature** ; le paiement n'est confirmé qu'à ce moment, jamais sur une action du client.
3. La **référence de l'opérateur est unique** en base : un rappel reçu deux fois ne crédite qu'une fois.
4. Le paiement confirmé produit une **quittance numérotée** et des écritures dans un **grand livre en insertion seule** : un déclencheur PostgreSQL interdit toute modification ; une correction est une écriture inverse.
5. Le **solde virtuel** du bailleur est crédité ; il retire vers son numéro enregistré, dans la limite de son solde et des liquidités de la collecte.

Tous les montants sont des **FCFA entiers** (type `MontantFcfa` en Java, entiers en TypeScript), jamais des nombres à virgule. Le loyer annuel vaut le loyer mensuel × 12.

### 3.6 Événements et contrats

Chacun des 27 événements Kafka (par exemple `paiement.confirme`, `bail.signe`, `annonce.publiee`) a un **schéma JSON** publié dans le registre Apicurio. Un changement doit rester compatible, sinon une nouvelle version est créée. Les consommateurs sont **idempotents** : un événement déjà traité est ignoré. Chaque service expose son contrat HTTP dans un fichier OpenAPI, ce qui a permis au web et au mobile d'avancer sur des données simulées sans attendre le backend.

### 3.7 Sécurité

- **Keycloak** : connexion PKCE pour le web et le mobile, cinq rôles métier et un rôle de service pour les appels internes, qui ne passent jamais par la passerelle.
- **Confidentialité du bailleur (RG-02)** : un test automatique par service vérifie qu'aucune réponse d'API ne contient de champ téléphone ; un avis contenant un numéro est refusé.
- **Pièces d'identité** : espace de stockage MinIO privé, lu uniquement par l'administrateur au moyen d'une URL signée de courte durée.
- **Limitation de débit** à la passerelle sur les codes OTP, les paiements et les retraits.
- **Journal d'audit** en insertion seule pour les validations, suspensions, modérations, paiements et retraits.

## 4. Réalisation

### 4.1 Technologies

| Domaine | Technologies |
| --- | --- |
| Backend | Java 21, Spring Boot 3.5, Spring Cloud 2025.0 (Gateway, OpenFeign, Consul), Flyway |
| Données | PostgreSQL 16 + PostGIS, MongoDB 7, Redis 7, Elasticsearch 8.15, MinIO |
| Messages | Kafka 3.8, RabbitMQ 3.13, registre Apicurio 3 |
| Identité | Keycloak 26 |
| Web | Vue 3, Vite, Pinia, TypeScript |
| Mobile | React Native (Expo), TypeScript |
| Exploitation | Docker Compose (DEV, TEST, PROD), Traefik, Ansible, GitHub Actions, Prometheus, Grafana, ELK |

### 4.2 Fonctionnalités par domaine

| Domaine | Réalisé |
| --- | --- |
| Comptes | Création de compte en libre-service depuis l'application (étudiant ou bailleur), création du dossier bailleur avec pièces, validation, demande de correction, suspension ; un nouvel utilisateur devient bailleur en déposant son dossier ; profil étudiant ; inscription de 500 FCFA |
| Logements | Publication réservée au bailleur validé, 6 photos au plus redimensionnées en tâche de fond, archivage, duplication, loyers modifiés en lot, favoris |
| Recherche | Catalogue public sans champ verrouillé, filtres campus, type, budget mensuel ou annuel, distance, disponibilité, tri, conseils quand rien ne correspond, filtres et carte pour les inscrits, comparaison de 2 à 3 logements |
| Location | Visites gratuites, dossiers, réservation par caution (une seule par logement), expiration paramétrable, bail PDF, signature OTP par SMS et e-mail, états des lieux, résiliation |
| Argent | Caution, loyer d'un mois ou d'un an, pénalité après délai de grâce, relances J-3, J+1, J+7, quittances, historique, solde, retraits, remboursements, restitution de la caution, rapprochement avec l'opérateur |
| Maintenance | Signalement réservé au locataire à bail actif, photo, planification, résolution, confirmation, réouverture, délai de traitement |
| Cité | Sessions et critères publiés, candidatures avec pièces, score pondéré reproductible, attribution avec délai, liste d'attente, états des lieux, caution restituée |
| Administration | Validation des bailleurs, modération des annonces et des avis, journal d'audit, compte de collecte, tableau de bord |
| Notifications | SMS, e-mail et push selon les préférences de chaque utilisateur, centre de notifications, alertes sur les nouvelles annonces |
| Avis | Note et commentaire réservés au locataire ayant signé un bail avec ce bailleur, auteur jamais affiché, signalement et modération |

### 4.3 Interfaces

Les **33 écrans** sont réalisés : C01 pour créer son compte (étudiant ou bailleur, sans intervention de l'administrateur), E01 à E16 pour l'étudiant (mobile, et E01 à E04 aussi sur le web), B01 à B09 pour le bailleur, A01 à A04 pour l'administrateur et G01 à G03 pour le gestionnaire de cité. Chaque écran gère ses états de chargement, de liste vide et d'erreur ; les paiements proposent « Réessayer ». Le site suit la charte (vert `#14764F`, accent `#F3C96B`, thèmes clair et sombre) ; l'application mobile propose un mode économie de données et un cache local.

### 4.4 Infrastructure et intégration continue

- **Docker Compose** par profils : `socle` (infrastructure), `services` (les 9 applications), `observabilite`. Un fichier PROD séparé ajoute Traefik et rend les secrets obligatoires.
- **Intégration continue** : build et tests de chaque module, lint web et mobile, SonarQube, construction des images, scans Trivy et OWASP ZAP, tests Newman et Cypress, déploiement automatique sur TEST.
- **Données de démonstration** : cinq campus, onze logements, cinq bailleurs et des sessions de cité ([donnees-demo.md](donnees-demo.md)).

## 5. Qualité et tests

### 5.1 Stratégie

- **Tests unitaires** du domaine (JUnit 5, AssertJ), sans framework.
- **Tests d'intégration sur de vraies bases** avec Testcontainers (PostgreSQL et PostGIS, MongoDB, Redis, RabbitMQ, Kafka, Elasticsearch) ; aucune base en mémoire de substitution.
- **Développement piloté par les tests (TDD)** obligatoire pour les calculs sensibles : échéances, pénalités, caution restituée, expiration des réservations, classement de la cité, crédit du solde, retraits et paiements en échec.
- **Web** : Vitest ; **mobile** : Jest ; **bout en bout** : Newman (API) et Cypress (web).

### 5.2 Résultats au 7 décembre 2026

| Module | Tests | Module | Tests |
| --- | --- | --- | --- |
| paiement | 62 | logement | 25 |
| notification | 51 | bail | 18 |
| cite | 46 | recherche | 13 |
| maintenance | 32 | passerelle | 10 |
| utilisateur | 30 | commun | 8 |
| simulateur Mobile Money | 4 | **Total backend** | **299** |

S'y ajoutent **100 tests web** et **55 tests mobile**, soit **454 tests, tous verts**, avec un lint sans erreur et une construction du site réussie.

### 5.3 Traçabilité

Une comparaison systématique relie chacune des 63 exigences et des 17 règles de gestion au code et aux tests. Toutes les exigences M et S sont réalisées. Cette comparaison a fait apparaître et corriger deux défauts qui ne se voyaient qu'en conditions réelles : la passerelle refusait l'administrateur sur les écrans de modération et de statistiques, et le service de paiement ne présentait pas de jeton de service pour lire les coordonnées de retrait.

## 6. Gestion du projet

### 6.1 Équipe

| Membre | Rôle | Périmètre |
| --- | --- | --- |
| Gildas | Architecture et conception | Module commun, contrats, paiement, recherche, simulateur |
| Georges | Backend | Utilisateur, logement, bail |
| Abigaël | Coordination | Cité universitaire, écrans G01 à G03, recette |
| Loïc | Web | Site Vue 3 |
| Patricia | Mobile | Application React Native |
| Bertrand | Intégration, DevOps, tests | Passerelle, notification, maintenance, infrastructure, CI/CD |

### 6.2 Méthode

Le projet s'est déroulé en **7 sprints d'une journée**, du 1er au 7 décembre 2026, chacun terminé par un parcours démontrable : préparation (S0), fondations (S1), catalogue (S2), réservation et bail (S3), loyers et retraits (S4), incidents et cité (S5), recette (S6). Chaque service et chaque écran a un seul responsable ; le travail passe par des branches au prénom de l'auteur et des Pull Requests relues.

### 6.3 Assistants IA

Des assistants IA ont été utilisés par toute l'équipe, encadrés par des règles communes (`AGENTS.md`) : sources de vérité, règles métier à ne jamais casser, conventions de code, TDD pour les calculs, interdiction de committer sans demande. Le délai ayant été raccourci, la mise à niveau des sprints a été accélérée par un agent par membre, chacun limité à la zone de son membre ; le suivi en est consigné dans [rapport-rattrapage.md](rapport-rattrapage.md).

## 7. Bilan

### 7.1 Ce qui est atteint

- Toutes les exigences indispensables et souhaitables sont réalisées, ainsi que les exigences facultatives sur les avis (EF-08), la duplication d'annonces (EF-16) et les alertes et la comparaison (EF-24).
- Les règles critiques (confidentialité du bailleur, confirmation des paiements, grand livre immuable, montants entiers) sont protégées par le code et par des tests automatiques.
- L'architecture respecte ses principes : une base par service, échanges asynchrones par défaut, contrats versionnés.

### 7.2 Limites et travaux restants

- **Recette non exécutée** sur l'environnement de test : les dix critères d'acceptation sont vérifiés par les tests automatiques mais pas encore de bout en bout ([recette.md](recette.md)).
- **Non exécutés** : collections Newman et Cypress contre les services démarrés, test de charge de la recherche, scans ZAP et Trivy, analyse SonarQube, APK de démonstration, déploiement PROD.
- **Décisions à prendre par l'équipe** : délai de 48 h et remboursement d'une réservation expirée (RG-06), préavis de résiliation, caution et barème de la cité.
- **Points techniques** : écran de paramétrage (EF-61, les valeurs sont aujourd'hui en configuration) ; garantie d'envoi des événements si Kafka est indisponible au moment de l'enregistrement (motif « outbox ») ; paiement resté en attente quand l'opérateur ne rappelle jamais.

### 7.3 Perspectives

Brancher les API réelles MTN MoMo et Orange Money à la place du simulateur, valider juridiquement la détention des fonds des bailleurs, publier l'application Android, puis étendre la plateforme à d'autres campus (Ebolowa est déjà envisagé).

## 8. Conclusion

LogeCampus remplace un marché informel par un tiers de confiance : des offres vérifiées, de l'argent tracé de bout en bout et aucun contact direct entre étudiant et bailleur. Le projet livre une application complète, du catalogue public à la restitution de la caution, sur une architecture en microservices dont les règles métier sont protégées par la conception et par plus de 450 tests automatiques. La dernière étape avant la mise en service est la recette sur l'environnement de test, suivie des contrôles de sécurité et du déploiement en production.

## Annexes

### A. Documents de référence

| Document | Contenu |
| --- | --- |
| [cahier-des-charges.md](cahier-des-charges.md) | Exigences, règles de gestion, cycles de vie, critères d'acceptation |
| [interfaces.md](interfaces.md) | 33 écrans, parcours, charte graphique |
| [architecture.md](architecture.md) | Services, routes, sécurité, environnements, décisions |
| [evenements.md](evenements.md) | Catalogue des événements Kafka |
| [recette.md](recette.md) | Scénarios de recette et de soutenance |
| [guide-installation.md](guide-installation.md) | Installation DEV, TEST, PROD |
| [guide-utilisateur.md](guide-utilisateur.md) | Utilisation par profil |

### B. Lancer l'application

```bash
# Infrastructure et services (12 à 16 Go de mémoire)
docker compose -f infrastructure/docker-compose.yml --profile socle --profile services up -d

# Site web
cd frontend-web && npm ci && npm run dev            # http://localhost:5173

# Démonstration sans backend (données simulées)
cd frontend-web && VITE_BOUCHONS=true npm run dev
```

### C. Glossaire

| Terme | Sens |
| --- | --- |
| Compte de collecte | Compte de LogeCampus qui reçoit tous les paiements |
| Solde virtuel | Somme due à un bailleur, qu'il peut retirer vers son numéro Mobile Money |
| Grand livre | Journal comptable en insertion seule de tous les mouvements d'argent |
| Quittance | Reçu numéroté émis pour chaque paiement confirmé |
| OTP | Code à usage unique envoyé par SMS et e-mail pour signer le bail |
| Patron State | Modèle de conception où chaque état d'une entité décide des actions autorisées |
| Idempotence | Propriété d'un traitement qui ne change rien s'il est rejoué |
