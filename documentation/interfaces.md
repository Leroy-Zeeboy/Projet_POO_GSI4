# Modélisation des interfaces — LogeCampus

> 27 novembre 2026 · Source : `Modélisation des interfaces — LogeCampus.docx`. Version Markdown de référence.

Le projet compte 32 écrans répartis en 4 espaces (étudiant, bailleur, administration, gestionnaire de cité) ; 21 existent déjà dans le prototype validé et 11 sont à concevoir en entier ou en partie.

## 1. Principes d'interface

Le prototype validé fixe la charte et les règles de comportement à reproduire sur le site Vue.js et l'application React Native.

- **Charte** : vert LogeCampus `#14764F` (action principale), vert foncé `#0D573A`, fond doux `#EAF5EE`, accent or `#F3C96B`, texte `#152A22` ; police Inter ; cartes à angles arrondis ; thèmes clair et sombre.
- **Catalogue verrouillé** : le visiteur voit titre, distance en minutes, prix mensuel et annuel ; équipements, adresse, photos détaillées et caution apparaissent après l'inscription de 500 FCFA.
- **Aucun contact direct** : aucun numéro de bailleur, aucun bouton d'appel ou de message ; un rappel « Aucun appel ni échange direct » accompagne les actions de réservation et de paiement.
- **Flux dans des fenêtres modales** : inscription, paiement, visite, dossier, incident ; chaque flux a ses états en attente, échec et confirmé.
- **Statuts en pastilles** : une pastille de statut sur chaque ligne de liste ; le même mot dans toute l'application.
- **Retours** : message bref après chaque action ; message d'erreur lisible avec bouton « Réessayer » pour les paiements.
- **Accessibilité** : champs étiquetés, fenêtres modales fermables au clavier (Échap), messages annoncés aux lecteurs d'écran, zones tactiles d'au moins 44 px sur mobile.
- **Gabarits** : web = barre supérieure (logo, navigation, statut du profil) et contenu centré de 1 160 px au plus ; mobile = barre d'onglets en bas.

## 2. Espaces et navigation

| Espace | Plateforme | Acteur | Navigation principale |
| --- | --- | --- | --- |
| Étudiant | React Native (priorité) et site responsive | Visiteur, étudiant inscrit | Catalogue, Visites, Dossier, Paiements, Plus (bail, incidents, cité, favoris, profil) |
| Bailleur | Site Vue.js | Bailleur | Compte et vérification, Mes annonces, Dossiers reçus, Baux, Solde et retraits, Incidents |
| Administration | Site Vue.js | Administrateur | Validation des bailleurs, Compte de collecte, Modération, Tableau de bord |
| Cité universitaire | Site Vue.js | Gestionnaire de cité | Session de candidatures, Classement et attribution, États des lieux |

## 3. Inventaire des écrans

La colonne « Prototype » indique si l'écran existe déjà dans la maquette validée (oui, partiel ou non).

### 3.0 Compte (commun à tous)

| ID | Écran | Contenu et actions | États clés | Prototype | Exigences |
| --- | --- | --- | --- | --- | --- |
| C01 | Créer un compte | Choix « Je suis étudiant » ou « Je suis bailleur », nom complet, e-mail (identifiant), téléphone, mot de passe et confirmation ; aucun administrateur n'intervient. Ensuite : connexion Keycloak puis catalogue (étudiant) ou dépôt des pièces B01 (bailleur, sur le web). Liens depuis « Connexion », l'en-tête web et la garde de connexion mobile | Saisie, champ invalide, e-mail déjà utilisé, création en cours, compte créé | Non | EF-04, 05 ; RG-02, 03 |

### 3.1 Espace étudiant

| ID | Écran | Contenu et actions | États clés | Prototype | Exigences |
| --- | --- | --- | --- | --- | --- |
| E01 | Catalogue | Titre, filtres campus, type, budget, bascule mensuel-annuel, compteur, cartes logement ; comparaison de 2 à 3 logements (champs publics) ; « Créer une alerte avec ces filtres » (étudiant connecté) | Chargement, résultats, aucun résultat avec conseil | Oui | EF-01, 17 à 19, 24 |
| E02 | Inscription 500 FCFA | Nom, numéro Mobile Money, opérateur ; confirmation du paiement | Saisie, en attente, échec avec réessai, confirmé avec reçu | Oui | EF-02, 03 |
| E03 | Fiche détaillée | Galerie, équipements, adresse, caution, loyer mensuel et annuel ; actions réserver, visite, dossier ; avis des locataires (moyennes du logement et du bailleur, auteur jamais affiché, dépôt réservé au locataire du bailleur, signalement) | Verrouillée (visiteur), complète (inscrit), sans caution configurée | Oui | EF-08, 21 ; RG-17 |
| E04 | Paiement | Montant, période (un mois ou un an) pour le loyer, opérateur, numéro payeur | En attente, confirmé, échec non encaissé | Oui | EF-30, 35, 36 |
| E05 | Mes paiements et réservations | Liste des transactions avec référence et statut | Vide, liste | Oui | EF-38 |
| E06 | Demande de visite | Date, créneau (4 plages) | Saisie, erreur de date | Oui | EF-25 |
| E07 | Mes visites | Visites à venir avec statut | Vide, en attente, confirmée | Oui | EF-25, 26 |
| E08 | Dépôt de dossier | Téléphone, date d'entrée, message au bailleur | Saisie, erreur de champ | Oui | EF-28 |
| E09 | Mon dossier | Candidatures, trois étapes (visite et dossier, validation du bailleur, bail-caution-état des lieux) | Aucune candidature, transmis, accepté, refusé | Oui | EF-29 |
| E10 | Mon bail | Résumé, ouverture du PDF, signature OTP, état des lieux d'entrée avec photos | Brouillon, à signer, signé | Oui | EF-33, 34, 54 |
| E11 | Paiements et quittances | Prochain loyer et échéance, bouton payer, dernière quittance, historique | À payer, payé, échec | Oui | EF-35 à 37 |
| E12 | Incidents | Liste avec statut et réponse du bailleur | Vide, reçu, intervention planifiée, résolu | Oui | EF-45, 46 |
| E13 | Signaler un incident | Type, description, photo facultative | Saisie, envoi confirmé | Oui | EF-44 |
| E14 | Cité universitaire | Résidence, année, chambres disponibles, critères, matricule, niveau, statut et rang indicatif | À compléter, en étude, attribuée, rejetée | Oui | EF-49 à 51 |
| E15 | Favoris | Liste des logements marqués d'un cœur | Vide, liste | Partiel | EF-20 |
| E16 | Profil et notifications | Informations du compte, préférences, centre de notifications, mes alertes (suppression) | Vide, liste | Non | EF-24, 62, 63 |

### 3.2 Espace bailleur

| ID | Écran | Contenu et actions | États clés | Prototype | Exigences |
| --- | --- | --- | --- | --- | --- |
| B01 | Création du compte | Nom, téléphone de retrait, CNI ou passeport, adresse, pièce d'identité, preuve de propriété ou mandat | Saisie, champ manquant | Oui | EF-05 |
| B02 | Statut de vérification | Statut et message de l'administrateur ; nouvelle soumission | En attente, correction demandée, refusé, validé | Oui | EF-06 |
| B03 | Publier un logement | Nom, loyer, caution, type, campus, une à six photos avec aperçu | Compte non validé, saisie, publié | Oui | EF-09 à 11 |
| B04 | Mes annonces | Liste avec campus, loyer, statut ; dupliquer une annonce ; modifier les loyers en lot (loyer annuel recalculé) | Vide, publiée, réservée, louée | Oui | EF-12, 16 |
| B05 | Dossiers reçus | Dossier de l'étudiant ; accepter ou refuser | À traiter, accepté, refusé | Partiel | EF-29 |
| B06 | Visites | Demandes de visite ; confirmer, reporter, refuser | En attente, confirmée | Non | EF-26 |
| B07 | Baux | Préparation du bail après acceptation, signature, suivi | Brouillon, à signer, signé | Partiel | EF-33, 34 |
| B08 | Solde et retraits | Solde virtuel, numéro de retrait masqué, mouvements, montant à retirer | Solde nul, solde insuffisant, versé | Oui | EF-41 |
| B09 | Incidents | Incidents des locataires ; répondre, planifier, marquer résolu | Reçu, planifié, résolu | Non | EF-45 à 47 |

### 3.3 Administration

| ID | Écran | Contenu et actions | États clés | Prototype | Exigences |
| --- | --- | --- | --- | --- | --- |
| A01 | Validation des bailleurs | Identité, pièces reçues, mise en garde de contrôle ; valider, demander une correction, refuser | Aucun dossier, à vérifier, terminé | Oui | EF-56 |
| A02 | Compte de collecte | Encaissements nets, soldes dus aux bailleurs, transactions détaillées | Aucune transaction, liste | Oui | EF-57 |
| A03 | Modération | Annonces et avis signalés (masquer ou conserver, tracé au journal) ; suspendre un bailleur | Vide, à modérer | Non | EF-08, 58, 60 |
| A04 | Tableau de bord | Taux d'occupation, loyers moyens par campus, incidents ouverts, délai moyen | Chargement, données | Non | EF-59 |

### 3.4 Gestionnaire de cité

| ID | Écran | Contenu et actions | États clés | Prototype | Exigences |
| --- | --- | --- | --- | --- | --- |
| G01 | Session de candidatures | Ouverture et clôture, critères publiés, chambres disponibles | Fermée, ouverte | Non | EF-49 |
| G02 | Classement et attribution | Classement par score, validation de la liste, attribution, liste d'attente | En étude, validée | Non | EF-52, 53, 55 |
| G03 | États des lieux | Checklist d'entrée et de sortie, photos, restitution de la caution | À faire, signé | Non | EF-54 |

## 4. Parcours clés

1. **Découvrir, s'inscrire, réserver** : E01 catalogue, clic sur « Voir les infos », E02 inscription (500 FCFA), E03 fiche complète, E04 paiement de la caution, E05 réservation confirmée. Si le paiement échoue, retour à E02 ou E04 avec « Réessayer », sans accès ni réservation.
2. **Louer** : E06 demande de visite, E07 suivi, E08 dépôt du dossier, B05 décision du bailleur, E09 dossier accepté, B07 puis E10 bail, signature OTP, paiement de la caution, état des lieux d'entrée.
3. **Payer le loyer** : E11 prochain loyer, E04 choix de la période et de l'opérateur, confirmation, quittance, crédit du solde du bailleur visible en B08.
4. **Bailleur** : B01 création, A01 validation, B02 compte validé, B03 publication, B04 suivi, B08 retrait vers le numéro enregistré.
5. **Incident** : E13 signalement avec photo, B09 réponse et planification, E12 suivi, confirmation de résolution par le locataire.
6. **Cité universitaire** : G01 ouverture, E14 candidature, G02 classement et attribution, G03 états des lieux et restitution de la caution.

## 5. Composants réutilisables

| Composant | Usage | Variantes et états |
| --- | --- | --- |
| Carte logement | E01, E15, B04 | Visiteur (sans équipements), inscrit, badge Vérifié, Visite disponible, places restantes, favori actif |
| Pastille de statut | Toutes les listes | En attente, confirmé, échec, résolu, validé, refusé |
| Ligne de liste | Visites, paiements, incidents, annonces | Titre, ligne de détails, pastille, action facultative |
| Fenêtre de flux | Inscription, paiement, visite, dossier, incident | Saisie, en attente, échec, confirmé |
| Carte montant | Paiements, soldes, compte de collecte | Montant mensuel, annuel, solde |
| Téléversement de photo | B03, E13, G03 | Aperçu, limite de six, erreur de type ou de taille |
| Champ avec validation | Tous les formulaires | Normal, obligatoire manquant, erreur serveur |
| Message de retour | Après chaque action | Succès, erreur, information |
| Bandeau de verrouillage | Catalogue visiteur | Invitation à s'inscrire pour 500 FCFA |

## 6. Points à trancher avant les maquettes

- **Message d'accueil du prototype** : il annonce que l'inscription débloque le téléphone du bailleur, ce qui contredit les autres écrans ; à corriger.
- **Campus** : Ebolowa est absent de la liste du prototype ; à ajouter ou non dans le filtre de E01.
- **Réservation** : conserver ou non la fenêtre de 48 h et le remboursement automatique, qui changent les états de E04 et E05.
- **Dossier** : le téléphone de l'étudiant est transmis au bailleur ; confirmer le comportement de E08 et B05.

La liste complète des hypothèses figure dans la section 13 du [cahier des charges](cahier-des-charges.md).

## 7. Étape suivante

Les 11 écrans absents du prototype sont à concevoir d'abord (E16, B05 à B07, B09, A03, A04, G01 à G03), puis les maquettes détaillées des écrans existants peuvent être reprises espace par espace, en commençant par l'application mobile étudiante.
