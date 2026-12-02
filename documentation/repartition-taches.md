# Répartition des tâches par sprint — LogeCampus

> Version du 1er décembre 2026 · Source vivante : [Répartition des tâches par sprint — LogeCampus](https://claude.ai/artifact/Vr5NsdUrALq3P3is8iahWd).

## 1. Cadre

Le projet tient en 7 jours, du mardi 1er au lundi 7 décembre 2026, sans réduction de périmètre : toutes les exigences du cahier des charges v1.1 sont planifiées. Chaque sprint dure une journée (S0 à S6) et se termine par un parcours démontrable sur TEST. L'architecture est décrite dans [architecture.md](architecture.md).

| Sprint | Date | Objectif | Démo du soir |
| --- | --- | --- | --- |
| S0 — Préparation | mar. 1er déc. | Conception figée, socle et squelettes | Le socle démarre ; chaque service répond via la passerelle |
| S1 — Fondations | mer. 2 déc. | Bailleur validé qui publie ; inscription de 500 FCFA | Parcours 4 jusqu'à B03 ; inscription confirmée puis échouée |
| S2 — Catalogue, visites, dossiers | jeu. 3 déc. | Catalogue public, fiche, favoris, visites, dossiers | Parcours 1 jusqu'à E03, visite confirmée |
| S3 — Réservation et bail | ven. 4 déc. | Dossier accepté → bail signé et caution payée | Parcours 2 complet |
| S4 — Loyers, quittances, retraits | sam. 5 déc. | L'argent circule de l'étudiant au bailleur | Parcours 3, retrait accepté et refusé |
| S5 — Incidents et cité | dim. 6 déc. | Maintenance et cité de bout en bout | Parcours 5 et 6 |
| S6 — Administration, durcissement, recette | lun. 7 déc. | Version 1 déployée, testée, documentée | Soutenance |

### Rythme d'une journée de sprint

- **8 h — Planification** (15 min) : chacun prend ses tickets du jour sur GitHub Projects.
- **13 h — Point de mi-journée** (10 min) : blocages, contrats à ajuster.
- **17 h — Gel des fusions du jour** dans `develop`, déploiement automatique sur TEST.
- **18 h — Revue** (30 min) : démo du parcours du jour, puis report éventuel au sprint suivant.

### Hypothèses

- Environ 10 h de travail par membre et par jour, week-end compris.
- Paiements sur simulateur MTN / Orange ; SMS et e-mails en mode test.
- Les assistants IA sont utilisés par tous, avec les règles communes (AGENTS.md, CLAUDE.md, .cursorrules).
- Web et mobile avancent avec des bouchons sur les contrats OpenAPI, sans attendre le backend.

### Définition de « Terminé »

1. Code sur une branche `<prenom>/<sujet>` (par exemple `gildas/paiement-rappel`), fusionné dans `develop` par Pull Request relue par un autre membre.
2. CI verte : build, lint, tests du module, SonarQube sans anomalie bloquante.
3. Endpoints dans l'OpenAPI du service ; schéma de chaque nouvel événement dans le registre.
4. Démontrable sur TEST.
5. Exigence EF-xx cochée dans le tableau de suivi.

## 2. Responsabilités

Chaque service et chaque écran a un seul propriétaire, qui en répond en revue. Pour tenir 7 jours, Georges garde 3 services et maintenance-service passe à Bertrand.

| Membre | Rôle (charte) | Services backend | Écrans | Transversal |
| --- | --- | --- | --- | --- |
| Abigaël | Coordination | cite-service | G01 à G03 (web) | Tableau GitHub Projects, revues du soir, scénarios de recette, guide utilisateur |
| Gildas | Architecture et conception | paiement-service, recherche-service, simulateur Mobile Money | — | Module `commun`, contrats et schémas d'événements, UML, revue des PR multi-services |
| Georges | Backend | utilisateur-service, logement-service, bail-service | — | OTP (SMS et e-mail), bail PDF, patron State |
| Loïc | Web | — | B01 à B09, A01 à A04, E01 à E04 en version web | Bibliothèque de composants Vue |
| Patricia | Mobile | — | E01 à E16 (React Native) | Composants mobiles, cache local, mode économie de données |
| Bertrand | Intégration, DevOps et tests | gateway, notification-service, maintenance-service | — | Docker Compose, Keycloak, Apicurio, CI/CD, TEST et PROD, observabilité, tests de bout en bout, charge et sécurité |

## 3. Tâches par sprint

Un sprint = une journée. Ce qui n'est pas terminé à 18 h passe en tête du sprint suivant, sans décaler les autres. Les numéros de parcours renvoient à la section 4 de [interfaces.md](interfaces.md).

### S0 — Préparation (mardi 1er décembre)

| Membre | Tâches | Références |
| --- | --- | --- |
| Abigaël | Tableau GitHub Projects avec un ticket par exigence ; affectation selon ce plan ; jeu de données de démo (5 campus, logements, bailleurs) | Charte 5 |
| Gildas | Architecture, répartition, règles IA ; module `commun` (enveloppe d'événements, état de base) ; OpenAPI et schémas d'événements ; diagrammes UML | architecture.md |
| Georges | Schémas Flyway et squelettes Spring Boot de utilisateur, logement et bail | CdC 7.2 |
| Loïc | Maquettes B05, B06, B07, B09, A03, A04 ; projet Vue (Vite, Pinia, thème #14764F, Inter, clair et sombre) ; composants carte logement, pastille, fenêtre de flux | Interfaces 5 et 7 |
| Patricia | Maquette E16 ; projet React Native (Expo), barre d'onglets, thème, mêmes composants | Interfaces 5 |
| Bertrand | Docker Compose du socle (PostgreSQL + PostGIS, MongoDB, Redis, Kafka, Apicurio, RabbitMQ, Keycloak, MinIO, Consul, Elasticsearch) ; protection des branches ; CI ; serveur TEST | architecture.md |

### S1 — Fondations (mercredi 2 décembre)

| Membre | Tâches | Références |
| --- | --- | --- |
| Abigaël | Squelette de cite-service ; scénarios de recette des parcours 1 à 6 | Jalon 1 |
| Gildas | paiement-service : inscription de 500 FCFA, simulateur MTN et Orange, rappel signé et idempotent, reçu numéroté, `paiement.confirme` et `paiement.echoue` | EF-02, 03 ; RG-01, 09 |
| Georges | utilisateur-service : inscription bailleur, pièces MinIO, états du compte, file de validation, `bailleur.valide`, OTP, statut inscrit et rôle Keycloak ; logement-service : publication réservée au bailleur validé, photos | EF-04 à 06, 09, 10, 13, 56 ; RG-03 |
| Loïc | B01, B02, A01, B03 | Parcours 4 |
| Patricia | Connexion Keycloak (PKCE) ; E02 inscription avec états en attente, échec, confirmé | EF-02, 03 |
| Bertrand | Royaume Keycloak et rôles ; routes et JWT de la passerelle ; SonarQube, images Docker, déploiement automatique sur TEST | architecture.md |

### S2 — Catalogue, visites et dossiers (jeudi 3 décembre)

| Membre | Tâches | Références |
| --- | --- | --- |
| Abigaël | cite-service : session de candidatures, critères publiés ; G01 ; recette du parcours 4 | EF-49 ; RG-14 |
| Gildas | recherche-service : index Elasticsearch alimenté par Kafka, catalogue public avec champs verrouillés, filtres campus, type, budget, bascule mensuel-annuel, compteur ; tests Testcontainers | EF-01, 17 à 19, 22, 23 |
| Georges | logement : cycle de vie de l'annonce, fiche réservée aux inscrits, favoris, « Mes annonces », redimensionnement des photos ; bail-service : visites et dossiers | EF-11, 12, 14, 20, 21, 25, 26, 28, 29 |
| Loïc | B04, B06 ; E01 à E03 en version web | Parcours 1 et 4 |
| Patricia | E01, E03, E15, E06, E07 | Parcours 1 et 2 |
| Bertrand | notification-service : SMS, e-mail, push ; abonnement aux événements ; file `notifications.envoi` avec file d'erreurs | EF-62 |

### S3 — Réservation et bail (vendredi 4 décembre)

| Membre | Tâches | Références |
| --- | --- | --- |
| Abigaël | cite-service : candidature de l'étudiant, statuts ; recette des parcours 1 et 2 | EF-50, 51 |
| Gildas | Paiement de la caution ; grand livre en insertion seule ; crédit du solde virtuel ; remboursement si refus ou annulation | EF-30, 31, 40 ; RG-09 |
| Georges | Réservation (une seule active par chambre), `chambre.reservee`, expiration à 48 h si retenue ; bail en brouillon, PDF, signature OTP par SMS et e-mail, `bail.signe` | EF-30, 33, 34 ; RG-05 à 08 |
| Loïc | B05, B07 ; E04 en version web | Parcours 2 |
| Patricia | E08, E09, E04 (caution), E05, E10 (consultation et signature) | Parcours 2 |
| Bertrand | Collections Newman des parcours 1 et 2 dans la CI ; Cypress sur le parcours bailleur | CdC 9 |

### S4 — Loyers, quittances et retraits (samedi 5 décembre)

| Membre | Tâches | Références |
| --- | --- | --- |
| Abigaël | cite-service : score pondéré et classement reproductible (TDD, appui de Gildas) ; G02 | EF-52 |
| Gildas | Échéancier sur `bail.signe` ; loyer d'un mois ou d'un an ; quittance PDF ; historique ; solde, mouvements, retraits ; compte de collecte ; relances et pénalités (TDD) | EF-35 à 41, 57 ; RG-10, 11 |
| Georges | Bail : passage en retard et retour à actif sur `loyer.paye` ; état des lieux d'entrée avec photos ; résiliation anticipée | EF-43, 54 |
| Loïc | B08, A02 | Parcours 3 et 4 |
| Patricia | E11, E04 en mode loyer, état des lieux dans E10 | Parcours 3 |
| Bertrand | maintenance-service (MongoDB) : signalement réservé au locataire à bail actif, photo, statuts, réponse du bailleur | EF-44, 45 ; RG-13 |

### S5 — Incidents et cité universitaire (dimanche 6 décembre)

| Membre | Tâches | Références |
| --- | --- | --- |
| Abigaël | cite-service : attribution avec délai, états des lieux, liste d'attente ; G03 | EF-53 à 55 |
| Gildas | Restitution de la caution sur `bail.termine` ; rapprochement grand livre et simulateur ; export de l'historique | EF-42 ; RG-12 |
| Georges | Modération (suspension d'un bailleur, annonces signalées) ; journal d'audit des validations et suspensions | EF-32, 58, 60 ; RG-16 |
| Loïc | B09, A03 | Parcours 5 |
| Patricia | E12, E13, E14 | Parcours 5 et 6 |
| Bertrand | maintenance-service : confirmation du locataire, délai, réouverture, notifications ; Prometheus, Grafana, ELK ; PROD à blanc en Docker Compose | EF-46 à 48 ; CdC 6.2 |

### S6 — Administration, durcissement et recette (lundi 7 décembre)

| Membre | Tâches | Références |
| --- | --- | --- |
| Abigaël | Recette finale sur les 10 critères d'acceptation ; guide utilisateur ; scénario de soutenance | CdC 12 |
| Gildas | Test de charge JMeter de la recherche ; journal d'audit des paiements et retraits ; dossier d'architecture final | CdC 6.1 ; EF-60 |
| Georges | Corrections issues de la recette ; endpoints `/stats` de ses services | EF-59 |
| Loïc | A04 tableau de bord ; finitions responsive et accessibilité | EF-59 |
| Patricia | E16 profil et centre de notifications ; cache local, mode économie de données ; APK de démonstration | EF-62, 63 |
| Bertrand | OWASP ZAP, Trivy ; déploiement PROD final ; guide d'installation | CdC 6.3, 12.1 |

## 4. Dépendances, risques et décisions

Le chemin critique passe par l'argent : contrats (S0), inscription de 500 FCFA (S1), catalogue (S2), réservation et bail (S3), loyers et retraits (S4). Avec des sprints d'une journée, un contrat qui bouge coûte une journée à tous ceux qui en dépendent.

### 4.1 Dépendances à surveiller

- Web et mobile travaillent contre les contrats OpenAPI avec des bouchons dès S0, sans attendre le backend.
- Le déblocage de l'étudiant (S1) dépend de paiement-service et de utilisateur-service : à intégrer avant 13 h.
- L'échéancier des loyers (S4) dépend de `bail.signe`, publié et testé le 4 décembre au soir.
- Le signalement d'incident (S4) appelle bail-service pour vérifier le bail actif.

### 4.2 Risques

| Risque | Signal | Parade |
| --- | --- | --- |
| S0 tient sur une seule soirée | Socle ou squelettes absents le 2 décembre à 8 h | Bertrand et Georges terminent S0 avant 10 h le 2 ; les autres démarrent sur bouchons |
| Retard qui s'accumule d'un jour sur l'autre | Plus de 2 tickets reportés à la revue de 18 h | Réaffectation immédiate à un membre en avance, décidée par Abigaël |
| Contrats modifiés en cours de route | Front cassé après une fusion | Schémas dans le registre, PR relue par Gildas, Newman en CI |
| Postes trop faibles pour tout le socle | Docker qui échoue faute de mémoire | Profils Docker Compose ; services des autres appelés sur TEST |
| Charge de Bertrand (DevOps + 3 services) | Maintenance non démontrable le 6 au soir | Georges reprend la maintenance dès qu'il a fini la modération |

### 4.3 Décisions

- [x] Dates : du 1er au 7 décembre 2026, périmètre complet
- [x] Validité de l'inscription de 500 FCFA (tranchée par l'équipe, valeur à reporter ici)
- [ ] Fenêtre de 48 h et remboursement automatique de la caution (RG-06), avant le 4 décembre
- [ ] Ebolowa dans la liste des campus, avant le 3 décembre

Les décisions techniques figurent dans [architecture.md](architecture.md).
