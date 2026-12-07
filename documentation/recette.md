# Scénarios de recette — LogeCampus

> Version du 7 décembre 2026 · Responsable : Abigaël · Sources : [cahier-des-charges.md](cahier-des-charges.md) (EF, RG, section 12), [interfaces.md](interfaces.md) (écrans et parcours, section 4).
> Ce document décrit **quoi vérifier** à la main sur TEST, parcours par parcours, puis la recette finale sur les 10 critères d'acceptation et le scénario de soutenance. Les tests automatisés (Newman, Cypress, JUnit, Vitest, Jest) couvrent une partie des mêmes étapes ; la colonne « Auto » l'indique.

## 1. Préparation

| Élément | Valeur |
| --- | --- |
| Environnement | TEST (déploiement automatique de `develop`), simulateur Mobile Money MTN et Orange, SMS et e-mails en mode test (Mailpit) |
| Données | Jeu de démonstration décrit dans [donnees-demo.md](donnees-demo.md) |
| Comptes | Un visiteur (sans compte), un étudiant `etudiant.demo`, un bailleur validé `bailleur.valide`, un bailleur en attente `bailleur.attente`, un administrateur `admin.demo`, un gestionnaire de cité `gestionnaire.cite` |
| Numéros simulés | Le simulateur confirme ou fait échouer un paiement selon le numéro payeur (voir `infrastructure/momo-simulateur`) |
| Navigateur et mobile | Site web en thème clair puis sombre ; APK de démonstration sur un téléphone Android en 3G simulée |

Règles de recette :

- Chaque étape est **OK**, **KO** (avec capture et ticket GitHub) ou **Non testée**.
- À chaque écran, vérifier en plus : aucun numéro de téléphone de bailleur, aucun bouton d'appel ou de message (RG-02) ; états chargement, vide et erreur ; libellés de statut identiques partout ; dates affichées à l'heure de Douala.
- Un paiement n'est « Confirmé » qu'après le rappel signé de l'opérateur, jamais au clic (RG-09).

## 2. Parcours 1 — Découvrir, s'inscrire, réserver

Écrans : E01, E02, E03, E04, E05. Exigences : EF-01 à 03, 17 à 19, 21, 30 ; RG-01, 02, 05, 09.

| N° | Acteur | Étape | Résultat attendu | Réf. | Auto |
| --- | --- | --- | --- | --- | --- |
| 1.1 | Visiteur | Ouvrir E01 sans compte | Cartes avec titre, distance en minutes, type, loyer mensuel **et** annuel (= mensuel × 12), badge ; ni adresse, ni équipements, ni photos détaillées, ni caution | EF-01, 18 | Newman |
| 1.2 | Visiteur | Filtrer par campus, type, budget ; basculer mensuel-annuel | Le compteur suit les filtres ; « Aucun résultat » propose un conseil | EF-17 à 19 | Cypress |
| 1.3 | Visiteur | Cliquer « Voir les infos » | Invitation à l'inscription de 500 FCFA (bandeau de verrouillage) | EF-02 | — |
| 1.4 | Étudiant | E02 : payer 500 FCFA avec un numéro **qui échoue** | État « Échec », bouton « Réessayer », aucun reçu, fiche toujours verrouillée | EF-03, RG-09 | Newman |
| 1.5 | Étudiant | E02 : réessayer avec un numéro qui réussit | « En attente » jusqu'au rappel signé, puis « Confirmé » avec reçu numéroté ; statut « Étudiant inscrit » | EF-02, 03, RG-09 | Newman |
| 1.6 | Étudiant inscrit | Ouvrir E03 | Galerie, équipements, adresse, caution, loyers ; **aucun téléphone** du bailleur ; rappel « Aucun appel ni échange direct » | EF-21, RG-02 | Newman |
| 1.7 | Étudiant inscrit | E04 : payer la caution, paiement en échec | Rien n'est réservé, aucun crédit au bailleur, aucun reçu ; retour à E04 avec « Réessayer » | RG-09 | Newman |
| 1.8 | Étudiant inscrit | E04 : payer la caution, paiement confirmé | Réservation confirmée visible dans E05 avec référence ; annonce « Réservée » au catalogue | EF-30, RG-05 | Newman |
| 1.9 | Autre étudiant | Tenter de réserver la même chambre | Refus : une seule réservation active par chambre | RG-05 | JUnit (bail) |
| 1.10 | Opérateur (simulateur) | Rejouer deux fois le même rappel de paiement | Un seul crédit, une seule quittance | RG-09 | JUnit (paiement) |

## 3. Parcours 2 — Louer

Écrans : E06, E07, E08, B05, E09, B07, E10. Exigences : EF-25, 26, 28, 29, 33, 34, 54 ; RG-07.

| N° | Acteur | Étape | Résultat attendu | Réf. | Auto |
| --- | --- | --- | --- | --- | --- |
| 2.1 | Étudiant inscrit | E06 : demander une visite (date passée) | Erreur de date | EF-25 | Jest |
| 2.2 | Étudiant inscrit | E06 : demander une visite valide (créneau parmi 4) | Visite « En attente » dans E07, **sans paiement** | EF-25 | Newman |
| 2.3 | Bailleur | B06 : confirmer la visite | Étudiant notifié, E07 « Confirmée » | EF-26 | Cypress |
| 2.4 | Étudiant inscrit | E08 : déposer un dossier (champ manquant, puis complet) | Erreur du champ, puis dossier « Transmis » dans E09 | EF-28 | Jest |
| 2.5 | Bailleur | B05 : accepter le dossier | E09 « Accepté » ; préparation du bail possible en B07 | EF-29 | Cypress |
| 2.6 | Bailleur | B07 : préparer le bail | Bail « Brouillon » puis « À signer » ; PDF ouvrable | EF-33 | Newman |
| 2.7 | Les deux | Signer par OTP | OTP reçu par SMS **et** par e-mail (Mailpit), signature horodatée ; bail « Signé par les deux parties » | EF-34 | Newman |
| 2.8 | Les deux | État des lieux d'entrée avec photos (E10) | Photos (images seulement, 6 au plus, 5 Mo) ; erreur claire sinon | EF-54, RG-15 | — |
| 2.9 | Bailleur | Préparer un second bail actif sur la même chambre | Refus : un seul bail actif par chambre | RG-07 | JUnit (bail) |

## 4. Parcours 3 — Payer le loyer

Écrans : E11, E04, B08. Exigences : EF-35 à 41 ; RG-09 à 11.

| N° | Acteur | Étape | Résultat attendu | Réf. | Auto |
| --- | --- | --- | --- | --- | --- |
| 3.1 | Locataire | E11 : voir le prochain loyer | Montant et échéance corrects pour le bail signé | EF-35 | JUnit (paiement) |
| 3.2 | Locataire | E04 : payer **un mois** puis **un an** | Montant d'un an = mensuel × 12 ; quittance numérotée après confirmation | EF-36, 37, RG-11 | Newman |
| 3.3 | Locataire | Paiement de loyer en échec | « Échec », rien d'encaissé, aucune quittance, aucun crédit | RG-09 | Newman |
| 3.4 | Bailleur | B08 : voir le solde | Solde virtuel crédité du bon montant ; numéro de retrait **masqué** | EF-41, RG-02 | Cypress |
| 3.5 | Bailleur | B08 : retirer plus que le solde | Refus « Solde insuffisant » | RG-10 | JUnit (paiement) |
| 3.6 | Bailleur | B08 : retirer un montant valide | Versement vers le numéro enregistré uniquement ; mouvement tracé ; A02 cohérent | RG-10, EF-57 | Newman |
| 3.7 | Système | Laisser passer l'échéance et le délai de grâce | Relance, puis pénalité selon le barème paramétré ; bail « En retard », puis « Actif » après paiement | EF-39, 40 | JUnit (paiement, bail) |

## 5. Parcours 4 — Bailleur

Écrans : B01, A01, B02, B03, B04, B08. Exigences : EF-05, 06, 09 à 13, 41, 56 ; RG-02, 03.

| N° | Acteur | Étape | Résultat attendu | Réf. | Auto |
| --- | --- | --- | --- | --- | --- |
| 4.1 | Bailleur | B01 : soumettre sans pièce | Chaque champ manquant signalé | EF-05 | Vitest |
| 4.2 | Bailleur | B01 : soumettre complet (pièce d'identité, preuve de propriété) | Compte « En attente » en B02 ; pièces dans un bucket privé | EF-05, 06 | Vitest, Newman |
| 4.3 | Bailleur | B03 alors que le compte n'est pas validé | Publication bloquée « Compte non validé » | RG-03 | Vitest |
| 4.4 | Administrateur | A01 : demander une correction avec motif | B02 « Correction demandée » avec le message ; nouvelle soumission possible | EF-06, 56 | Vitest |
| 4.5 | Administrateur | A01 : valider | B02 « Validé » ; SMS au bailleur ; pièces lues par URL signée seulement | EF-56 | Newman |
| 4.6 | Bailleur | B03 : publier avec 7 photos, puis un PDF renommé en .jpg | Refus (six photos au plus ; type réel contrôlé côté serveur) | RG-15 | JUnit (logement) |
| 4.7 | Bailleur | B03 : publier (loyer ≥ 1 000 FCFA, 1 à 6 photos) | Annonce « Publiée » dans B04 et au catalogue E01 avec ses photos | EF-09 à 12 | Newman |
| 4.8 | Tous | Rechercher le téléphone du bailleur dans E01, E03, B04, A01 et les réponses d'API | Introuvable partout (sauf champ de saisie B01 et numéro masqué en B08) | RG-02 | `ConfidentialiteRg02Test` |

## 6. Parcours 5 — Incident

Écrans : E13, B09, E12. Exigences : EF-44 à 48 ; RG-13.

| N° | Acteur | Étape | Résultat attendu | Réf. | Auto |
| --- | --- | --- | --- | --- | --- |
| 5.1 | Étudiant sans bail actif | E13 : signaler un incident | Refus : réservé au locataire à bail actif | EF-44, RG-13 | JUnit (maintenance) |
| 5.2 | Locataire | E13 : type, description, photo facultative | Incident « Reçu » dans E12 ; bailleur notifié | EF-44, 47 | Newman |
| 5.3 | Bailleur | B09 : répondre et planifier | E12 « Intervention planifiée » avec la réponse | EF-45, 46 | Cypress |
| 5.4 | Bailleur | B09 : marquer résolu | E12 « Résolu », en attente de confirmation du locataire | EF-46 | — |
| 5.5 | Locataire | E12 : confirmer la résolution (ou rouvrir) | Incident clos (ou rouvert) ; notification | EF-48 | — |

## 7. Parcours 6 — Cité universitaire

Écrans : G01, E14, G02, G03. Exigences : EF-49 à 55 ; RG-14. Test automatique de bout en bout côté API : `ParcoursCiteTest` (cite-service, PostgreSQL Testcontainers).

| N° | Acteur | Étape | Résultat attendu | Réf. | Auto |
| --- | --- | --- | --- | --- | --- |
| 6.1 | Gestionnaire | G01 : créer une session (résidence, année « 2026-2027 », chambres, caution) | Session « Fermée » ; critères et pondérations **publiés dès la création** (inscription active 40, éloignement 35, situation sociale 25 par défaut) | EF-49, RG-14 | JUnit, Vitest |
| 6.2 | Étudiant inscrit | E14 : candidater sur une session fermée | Refus : la session n'est pas ouverte | EF-49 | JUnit |
| 6.3 | Gestionnaire | G01 : ouvrir la session | « Ouverte » | EF-49 | JUnit, Vitest |
| 6.4 | Étudiant inscrit | E14 : saisir matricule, niveau (licence 1 à doctorat), critères | Candidature « À compléter » | EF-50 | JUnit |
| 6.5 | Étudiant inscrit | E14 : déposer sans pièce, puis ajouter un exécutable renommé en .pdf | Refus du dépôt (pièce manquante) ; refus du fichier (type réel) | EF-50 | JUnit |
| 6.6 | Étudiant inscrit | E14 : ajouter un PDF ou une image, déposer | « Déposée » ; rang indicatif « x sur N » affiché avec la mention « indicatif » | EF-51, RG-14 | JUnit |
| 6.7 | Étudiant inscrit | Candidater une seconde fois à la même session | Refus | EF-50 | JUnit |
| 6.8 | Gestionnaire | G01 : clôturer | « En étude » ; les candidatures déposées passent « En étude » | EF-52 | JUnit |
| 6.9 | Gestionnaire | G02 : afficher le classement deux fois, dans des navigateurs différents | Même ordre, mêmes scores (score décroissant, puis date de dépôt, puis identifiant) | EF-52, critère 9 | JUnit (`ClassementTest`) |
| 6.10 | Gestionnaire | G02 : valider la liste | Rangs figés ; au-delà du nombre de chambres, « Liste d'attente » | EF-52, 55 | JUnit, Vitest |
| 6.11 | Gestionnaire | G02 : attribuer une chambre ; réattribuer la même chambre à un autre | Première : « Attribuée », date limite affichée, SMS ou push à l'étudiant (`candidature.attribuee`) ; seconde : refus | EF-53 | JUnit, Vitest |
| 6.12 | Gestionnaire | Attribuer plus de chambres que disponibles | Refus « Toutes les chambres sont déjà attribuées » | EF-53 | JUnit |
| 6.13 | Étudiant | E14 : se désister d'une chambre attribuée | « Désistée » ; la chambre passe **automatiquement** au premier de la liste d'attente, notifié | EF-55 | JUnit |
| 6.14 | Étudiant | Laisser passer le délai d'acceptation (72 h par défaut) | Attribution expirée (« Désistée »), chambre réaffectée ; acceptation tardive refusée | EF-53, 55 | JUnit |
| 6.15 | Étudiant | E14 : accepter dans le délai | Acceptation horodatée ; la chambre apparaît en G03 | EF-53 | JUnit |
| 6.16 | Gestionnaire | G03 : faire la sortie avant l'entrée | Refus | EF-54 | JUnit |
| 6.17 | Gestionnaire | G03 : entrée — checklist incomplète puis complète, photos, signature | Signature refusée tant qu'un élément manque ; ensuite « Signé » horodaté, non modifiable ; un PDF refusé comme photo | EF-54 | JUnit, Vitest |
| 6.18 | Étudiant | Se désister après la remise des clés | Refus : la sortie passe par l'état des lieux de sortie | EF-54 | JUnit |
| 6.19 | Gestionnaire | G03 : sortie avec la porte « Dégradé » (retenue 5 000 FCFA), le reste « Bon » ; caution 20 000 FCFA | Caution restituée **15 000 FCFA** ; une dégradation déjà notée à l'entrée et l'usure normale ne sont jamais retenues ; jamais négative | EF-54 | JUnit (`CautionRestitueeTest`), Vitest |
| 6.20 | Tous | Rechercher un téléphone dans les réponses de `/api/cite/**` | Aucun | RG-02 | `ConfidentialiteRg02Test` |

## 8. Recette finale — 10 critères d'acceptation (CdC 12.2)

| Critère | Vérifié par | Statut au 7 décembre |
| --- | --- | --- |
| 1. Catalogue visiteur sans adresse, équipements, photos détaillées ni caution | 1.1, 1.2 | Non testé sur TEST |
| 2. Déblocage après 500 FCFA confirmés ; rien en cas d'échec | 1.4, 1.5 | Non testé sur TEST |
| 3. Aucun téléphone de bailleur, aucune messagerie | 1.6, 4.8, 6.20 ; `ConfidentialiteRg02Test` de chaque service | Automatique vert pour cite-service |
| 4. Bailleur non validé ne publie pas ; validé, son annonce apparaît | 4.3, 4.5, 4.7 | Non testé sur TEST |
| 5. Visite sans paiement ; dossier accepté → bail signé par les deux | 2.2 à 2.7 | Non testé sur TEST |
| 6. Paiement confirmé → quittance et crédit du bon bailleur ; échec → rien | 1.7, 1.8, 3.2 à 3.4 | Non testé sur TEST |
| 7. Retrait vers le numéro enregistré, refusé au-delà du solde ; collecte cohérente | 3.5, 3.6 | Non testé sur TEST |
| 8. Incident avec photo : reçu, planifié, résolu, confirmé | 5.2 à 5.5 | Non testé sur TEST |
| 9. Candidature en cité : statut et rang indicatif ; classement reproductible | 6.6, 6.9, 6.10 | Automatique vert (cite-service) ; non testé sur TEST |
| 10. Échéances, pénalités, caution restituée correctes | 3.1, 3.7, 6.19 | Caution de cité verte (cite-service) ; le reste dépend de paiement-service |

Le procès-verbal de recette reprend ce tableau avec, pour chaque critère, le statut OK ou KO, le nom du testeur et la date.

## 9. Scénario de soutenance (20 minutes)

| Minute | Démonstration | Écrans | Message clé |
| --- | --- | --- | --- |
| 0–2 | Problème et réponse : confiance, paiements sécurisés, aucun contact direct | — | Problématique du CdC (section 2) |
| 2–5 | Visiteur : catalogue verrouillé, inscription de 500 FCFA **en échec** puis réussie | E01, E02, E03 | RG-09 : seul le rappel signé confirme |
| 5–8 | Bailleur : création, validation par l'administrateur, publication | B01, A01, B02, B03 | RG-02, RG-03 |
| 8–11 | Étudiant : visite, dossier, bail signé par OTP, caution | E06, E08, B05, B07, E10 | EF-34 |
| 11–13 | Loyer d'un an, quittance, solde du bailleur, retrait refusé puis accepté | E11, E04, B08, A02 | RG-10, RG-11 |
| 13–15 | Incident avec photo jusqu'à la confirmation | E13, B09, E12 | EF-44 à 48 |
| 15–18 | Cité : session, candidature, classement reproductible, désistement et liste d'attente, états des lieux et caution restituée | G01, E14, G02, G03 | EF-49 à 55, critère 9 |
| 18–20 | Architecture (microservices, Kafka, patron State), tests et CI, questions | — | architecture.md |

Plan de secours : si TEST est indisponible, démonstration sur le site web avec les bouchons (`VITE_BOUCHONS=true`) et l'APK de démonstration ; captures d'écran prêtes pour chaque étape.
