# Cahier des charges — LogeCampus

> Projet 8 · Recherche, location et gestion des logements étudiants · Équipe de 6 · Version 1.1 · 27 novembre 2026 · alignée sur le prototype validé
>
> Source : `Cahier des charges — LogeCampus.docx` (projet LogeCampus). Ce fichier en est la version Markdown de référence pour l'équipe et les assistants IA.

## Évolutions par rapport à la version 1.0

Le prototype interactif validé par l'équipe (logecampus.html) prime sur la version 1.0. Ce tableau liste les points où le cahier des charges a changé.

| Sujet | Version 1.0 | Prototype validé (v1.1) |
| --- | --- | --- |
| Accès au catalogue | Recherche réservée aux comptes | Catalogue public : prix mensuel et annuel visibles sans compte ; détails complets après une inscription étudiante unique de 500 FCFA |
| Contact avec le bailleur | Non précisé | Aucun contact direct : téléphone du bailleur jamais affiché, pas de messagerie, tout passe par l'application |
| Réservation | Acompte bloqué 48 h | Réservation par versement de la caution fixée par le bailleur ; fenêtre de 48 h non illustrée, à arbitrer |
| Flux d'argent | Paiement au bailleur | Encaissement par LogeCampus (compte de collecte), crédit d'un solde virtuel au bailleur, retrait vers son seul numéro Mobile Money |
| Loyer | Mensuel ou trimestriel | Paiement d'un mois ou d'une année ; affichage mensuel et annuel (× 12) |
| Location | Visite, réservation, bail | Dépôt d'un dossier (téléphone, date d'entrée, message) accepté ou refusé par le bailleur avant le bail |
| Types de logement | Chambre, studio, mini-cité | Chambre, studio, appartement, mini-cité |
| Campus | Ebolowa, Soa, Ngoa-Ekellé, Dschang, Buea | Yaoundé I (Ngoa-Ekellé), Douala, Dschang, Buéa, Soa ; Ebolowa absent, à confirmer |
| Distance | Distance au campus | Minutes de trajet (ex. 8 min du campus) |
| Pannes | Eau, électricité, serrure ; signalé, pris en charge, résolu | Plomberie, électricité, sécurité, autre ; reçu, intervention planifiée, résolu avec confirmation du locataire |
| Cité universitaire | Niveau, éloignement, revenus | Inscription active, éloignement, situation sociale ; matricule et niveau ; rang indicatif visible |
| Bailleur | CNI et titre de propriété | Téléphone Mobile Money, adresse, pièce d'identité, preuve de propriété ou mandat ; statuts en attente, validé, correction demandée, refusé |
| Recherche | Carte, distance, équipements, alertes | Filtres campus, type, budget et période ; carte, distance et alertes non illustrées, conservées en priorité S ou C |

## 1. Présentation du projet

### 1.1 Contexte

Autour des universités camerounaises (Ebolowa, Soa, Ngoa-Ekellé, Dschang, Buea, et même pour notre école ESTLC), le marché du logement étudiant fonctionne de façon informelle : annonces diffusées sur WhatsApp, démarcheurs qui encaissent des frais de visite sans suite, cautions non restituées, absence de reçus et de contrats écrits. Les étudiants, souvent nouveaux dans la ville, n'ont ni moyen fiable de comparer les offres ni recours en cas de litige. Les bailleurs, eux, peinent à trouver des locataires solvables et à suivre leurs loyers.

### 1.2 Problématique

Comment offrir une plateforme de confiance qui rende les offres de logement visibles et vérifiables, sécurise les paiements et les engagements (caution, loyers, bail) et organise le suivi des pannes, y compris dans les cités universitaires ?

### 1.3 Objectifs

- **Fiabiliser l'offre** : seuls des bailleurs vérifiés (identité, preuve de propriété ou mandat) publient ; badge « Vérifié » sur les annonces.
- **Simplifier la recherche** : catalogue public filtré par campus, type de logement et budget, en loyer mensuel ou annuel.
- **Rendre le contact inutile** : aucun appel ni messagerie entre étudiant et bailleur ; visite, dossier, réservation et paiement se font dans l'application.
- **Sécuriser l'argent** : inscription étudiante unique de 500 FCFA, caution et loyers par Mobile Money, quittance numérotée pour chaque paiement.
- **Formaliser la relation** : dossier de location validé par le bailleur, bail numérique signé par les deux parties.
- **Suivre la maintenance** : incidents avec photo, réponse du bailleur et confirmation de résolution par le locataire.
- **Équiper la cité universitaire** : candidatures, critères publiés, rang indicatif, états des lieux et restitution de la caution.
- **Piloter** : validation des bailleurs, suivi du compte de collecte et tableau de bord pour l'administration.

### 1.4 Périmètre

**Inclus** : catalogue public, inscription étudiante payante, gestion des bailleurs et des biens, recherche, visites, dossiers de location, réservation par caution, baux, paiements, compte de collecte et soldes virtuels des bailleurs avec retraits, maintenance, cité universitaire, administration, notifications (SMS, push, e-mail), site web et application mobile.

**Exclus (version 1)** : paiement par carte bancaire, toute messagerie ou appel entre étudiants et bailleurs (exclusion voulue), assurance habitation, colocation avec répartition automatique des loyers, visite virtuelle à 360°, comptabilité avancée des bailleurs.

## 2. Acteurs et rôles

- **Visiteur** : consulte le catalogue public (titre, distance, type, loyer mensuel et annuel) sans compte.
- **Étudiant inscrit** : après paiement de 500 FCFA, voit les informations complètes, réserve, demande des visites, dépose des dossiers, signe le bail, paie, signale les pannes et candidate à la cité.
- **Bailleur** : crée son compte, fait valider ses pièces, publie ses biens, décide des dossiers, signe les baux, suit son solde virtuel et retire ses fonds. Son téléphone n'est jamais communiqué.
- **Gestionnaire de cité** : administre la cité universitaire (session de candidatures, classement, attribution, états des lieux).
- **Administrateur de la plateforme** : valide ou refuse les bailleurs, suit le compte de collecte, modère annonces et avis, consulte le tableau de bord.
- **Systèmes externes** : MTN MoMo, Orange Money, passerelle SMS, OpenStreetMap, serveur d'authentification.

## 3. Exigences fonctionnelles

Priorités : **M** = indispensable (Must), **S** = important (Should), **C** = souhaitable (Could).

### 3.1 Comptes, accès et vérification des bailleurs

- **EF-01 (M)** Catalogue public : un visiteur sans compte voit, par campus, le titre, la distance en minutes, le type, les loyers mensuel et annuel et le badge de vérification. Équipements, adresse, photos détaillées et caution restent verrouillés.
- **EF-02 (M)** Inscription étudiante unique de 500 FCFA par MTN MoMo ou Orange Money (nom complet, numéro Mobile Money, opérateur). L'accès aux informations complètes n'est ouvert qu'après confirmation de l'opérateur ; en cas d'échec, il reste verrouillé et aucun reçu n'est émis.
- **EF-03 (M)** Reçu d'inscription numéroté et statut « Étudiant inscrit » affiché dans l'en-tête.
- **EF-04 (S)** Vérification du numéro par OTP à l'inscription et à la connexion ; rôles : visiteur, étudiant inscrit, bailleur, gestionnaire de cité, administrateur.
- **EF-05 (M)** Inscription du bailleur : nom complet, téléphone d'inscription et de retrait Mobile Money, numéro de CNI ou passeport, adresse, pièce d'identité (image ou PDF), preuve de propriété ou mandat.
- **EF-06 (M)** Statuts du compte bailleur : en attente, validé, correction demandée, refusé. Aucune publication avant validation ; après une correction demandée, le bailleur peut corriger et soumettre à nouveau.
- **EF-07 (S)** Profil étudiant : campus, préférences de logement.
- **EF-08 (C)** Notes et avis sur un logement ou un bailleur, réservés aux locataires.

### 3.2 Biens et logements

- **EF-09 (M)** Publication par un bailleur validé : titre, loyer mensuel (minimum 1 000 FCFA), caution ou montant de réservation, type (chambre, studio, appartement, mini-cité), campus proche, une à six photos (au moins une).
- **EF-10 (M)** Fiche logement : adresse, distance en minutes du campus, nombre de pièces, équipements normalisés (eau incluse, eau courante, forage, électricité prépayée, compteur individuel, douche interne, espace cuisine, gardien, sécurité 24 h/24, parking).
- **EF-11 (M)** Badges d'annonce : Vérifié, Visite disponible, nombre de places restantes.
- **EF-12 (M)** Espace « Mes annonces » du bailleur : liste avec campus, loyer et statut ; chaque annonce est rattachée à son bailleur.
- **EF-13 (M)** Photos stockées sur un espace objet, avec contrôle du type (images) et de la taille, et redimensionnement automatique.
- **EF-14 (M)** Cycle de vie de l'annonce : publiée, réservée, louée, archivée ; suspendue en cas de signalement.
- **EF-15 (S)** Position GPS du bien pour calculer la distance en minutes ; le prototype utilise une valeur fixe.
- **EF-16 (C)** Duplication d'une annonce et mise à jour en lot des loyers.

### 3.3 Recherche et catalogue

- **EF-17 (M)** Filtres : campus (Yaoundé I Ngoa-Ekellé, Douala, Dschang, Buéa, Soa), type de logement, budget maximum.
- **EF-18 (M)** Bascule loyer mensuel ou annuel : le libellé du budget s'adapte et le prix annuel est égal au prix mensuel × 12.
- **EF-19 (M)** Titre et compteur de résultats ; message d'aide quand aucun logement ne correspond (augmenter le budget ou changer de type).
- **EF-20 (M)** Favoris : cœur sur chaque carte de logement.
- **EF-21 (M)** Fiche détaillée réservée aux inscrits : galerie de photos, équipements, adresse, caution, loyer mensuel et annuel, actions réserver, demander une visite et déposer un dossier.
- **EF-22 (S)** Filtres complémentaires : équipements, distance maximale, disponibilité ; tri par prix ou distance.
- **EF-23 (S)** Affichage sur carte (OpenStreetMap) en plus de la liste.
- **EF-24 (C)** Alertes sur nouvelle annonce correspondante ; comparaison de 2 à 3 logements.

### 3.4 Visites, dossier et réservation

- **EF-25 (M)** Demande de visite gratuite : date (à partir d'aujourd'hui) et créneau (9 h-11 h, 11 h-13 h, 14 h-16 h, 16 h-18 h) ; suivi dans « Mes visites » avec statut (en attente, confirmée).
- **EF-26 (M)** Confirmation, report ou refus de la visite par le bailleur ; rappels automatiques.
- **EF-27 (M)** Aucun frais de visite : tout paiement passe par l'application et donne un reçu.
- **EF-28 (M)** Dépôt d'un dossier de location : téléphone de contact, date d'entrée souhaitée, message court ; coordonnées transmises au seul bailleur de l'annonce.
- **EF-29 (M)** Décision du bailleur : accepter ou refuser le dossier, avec notification de l'étudiant ; suivi dans « Mon dossier » en trois étapes (visite et dossier, validation du bailleur, bail-caution-état des lieux).
- **EF-30 (M)** Réservation par versement de la caution fixée par le bailleur : paiement confirmé, réservation confirmée ; paiement en échec, aucune réservation.
- **EF-31 (S)** Remboursement de la caution de réservation si le bailleur refuse ou annule.
- **EF-32 (S)** Signalement d'une annonce non conforme après visite.

### 3.5 Bail numérique, paiements et portefeuille

- **EF-33 (M)** Bail préparé en brouillon après acceptation du dossier (loyer, caution, durée) ; consultation du document PDF (« Ouvrir le bail »).
- **EF-34 (M)** Signature du bail par les deux parties avec OTP et horodatage ; statut « Signé par les deux parties ». *Décision du 1er décembre 2026 : OTP envoyé par SMS et par e-mail.*
- **EF-35 (M)** Paiement Mobile Money (MTN ou Orange) : écran de confirmation (moyen, numéro, montant), statut en attente puis confirmé ou échec, avec possibilité de réessayer.
- **EF-36 (M)** Loyer payable pour un mois ou une année ; affichage du prochain loyer et de son échéance.
- **EF-37 (M)** Quittance automatique avec référence unique, téléchargeable ; historique des paiements (inscription, caution, loyers).
- **EF-38 (M)** Page « Mes paiements et réservations » : toutes les transactions de l'étudiant avec statut (confirmé, réservation confirmée, échec non encaissé).
- **EF-39 (M)** Relances avant l'échéance et après retard ; pénalité de retard selon le bail.
- **EF-40 (M)** Encaissement par LogeCampus : chaque paiement confirmé alimente le compte de collecte et crédite le solde virtuel du bailleur du logement ; un paiement en échec ne crédite rien.
- **EF-41 (M)** Espace financier du bailleur : solde virtuel, numéro de retrait masqué, liste des mouvements, retrait vers son seul numéro enregistré (montant inférieur ou égal au solde et aux liquidités du compte de collecte).
- **EF-42 (M)** Restitution de la caution en fin de bail avec décompte détaillé.
- **EF-43 (S)** Résiliation anticipée et préavis, avec calcul du solde ; export de l'historique.

### 3.6 Maintenance

- **EF-44 (M)** Signalement d'un incident par un locataire à bail actif : type (plomberie ou fuite, électricité, sécurité, autre), description, photo facultative.
- **EF-45 (M)** Statuts : reçu, intervention planifiée, résolu ; la réponse du bailleur (par exemple intervention prévue demain) est visible dans le suivi.
- **EF-46 (M)** Confirmation de la résolution par le locataire ; mesure du délai de traitement.
- **EF-47 (M)** Notification du bailleur à la création et du locataire à chaque changement de statut.
- **EF-48 (S)** Réouverture d'un incident non résolu.

### 3.7 Cité universitaire

- **EF-49 (M)** Session de candidatures ouverte par le gestionnaire : résidence, année académique, nombre de chambres disponibles, critères publiés (inscription active, éloignement, situation sociale).
- **EF-50 (M)** Candidature de l'étudiant : matricule, niveau d'étude (licence 1 à 3, master, doctorat), pièces justificatives.
- **EF-51 (M)** Statut de la demande (à compléter, en étude, attribuée, rejetée) et rang indicatif sur le nombre de candidats.
- **EF-52 (M)** Classement automatique par score pondéré, liste d'attribution validée par le gestionnaire.
- **EF-53 (M)** Attribution d'une chambre avec notification et délai pour accepter.
- **EF-54 (M)** État des lieux d'entrée (à la remise des clés, avec photos) et de sortie ; restitution de la caution calculée à partir des deux.
- **EF-55 (S)** Liste d'attente et réaffectation en cas de désistement.

### 3.8 Administration

- **EF-56 (M)** File de validation des bailleurs : examen de la pièce d'identité et de la preuve de propriété ou du mandat, contrôle de la concordance du nom ; actions valider, demander une correction, refuser.
- **EF-57 (M)** Compte de collecte : encaissements nets, soldes virtuels dus aux bailleurs, liste des transactions (type, montant, référence, logement, opérateur, bailleur, statut).
- **EF-58 (S)** Suspension d'un bailleur signalé, modération des annonces et des avis.
- **EF-59 (S)** Tableau de bord : taux d'occupation, loyers moyens par campus, incidents ouverts, délai moyen de résolution.
- **EF-60 (S)** Journal d'audit des actions sensibles (validations, suspensions, paiements, retraits).
- **EF-61 (C)** Paramétrage : campus, délais, barème de pénalités, pondérations du score de la cité.

### 3.9 Notifications

- **EF-62 (M)** Envoi de SMS, notifications push et e-mails pour les événements clés : compte bailleur validé ou à corriger, décision sur un dossier, confirmation de visite, paiement, incident.
- **EF-63 (S)** Centre de notifications dans l'application et préférences par type d'événement.

## 4. Règles de gestion

Les valeurs chiffrées ci-dessous sont des **propositions à valider** ; elles doivent rester paramétrables.

- **RG-01** Un visiteur voit le catalogue public ; les informations complètes ne sont accessibles qu'après paiement confirmé de l'inscription de 500 FCFA (paiement unique).
- **RG-02** Aucun contact direct : le téléphone du bailleur n'est jamais affiché ni transmis, et il n'existe aucune messagerie. Ce numéro ne sert qu'à l'inscription et aux retraits.
- **RG-03** Un bailleur non validé ne peut rien publier ; une fois validé, il publie directement.
- **RG-04** Une visite est gratuite. Aucun frais n'est exigé hors de l'application.
- **RG-05** La réservation se fait par versement de la caution fixée par le bailleur. Sans caution configurée, la réservation en ligne n'est pas proposée. Paiement en échec : pas de réservation.
- **RG-06** (à arbitrer) Si le bailleur refuse ou annule, la caution de réservation est remboursée intégralement ; proposition d'origine : expiration de la réservation à 48 h sans signature du bail.
- **RG-07** Une chambre ne peut avoir qu'une seule réservation active ou un seul bail actif à un instant donné.
- **RG-08** Le bail n'est actif qu'après acceptation du dossier, signature OTP des deux parties et paiement de la caution.
- **RG-09** Tout paiement est encaissé par LogeCampus. Un paiement confirmé crédite le solde virtuel du bailleur du logement du montant exact ; un paiement en échec ne crédite rien. Une référence de transaction ne peut être comptabilisée qu'une fois, et chaque paiement confirmé produit une quittance numérotée.
- **RG-10** Un retrait n'est possible que vers le numéro Mobile Money d'inscription du bailleur, après validation du compte, pour un montant inférieur ou égal à son solde virtuel et aux liquidités du compte de collecte. Chaque retrait est tracé.
- **RG-11** Le loyer se paie pour un mois ou une année ; le montant annuel est égal au montant mensuel × 12. Relances à J-3, puis à J+1 et J+7 après retard ; pénalité définie dans le bail après un délai de grâce (proposition : 5 jours).
- **RG-12** Caution restituée = caution − dégradations constatées par comparaison des états des lieux − loyers impayés. Le décompte est notifié ; délai proposé : 30 jours après la sortie.
- **RG-13** Seul un locataire à bail actif peut signaler un incident. Les statuts avancent dans l'ordre reçu, intervention planifiée, résolu ; la clôture suit la confirmation du locataire.
- **RG-14** Les critères de la cité sont publiés avant l'ouverture de la session ; le rang affiché à l'étudiant est indicatif et non contractuel.
- **RG-15** Photos : formats image uniquement, six par annonce au maximum, taille maximale proposée de 5 Mo.
- **RG-16** Un bailleur suspendu voit ses annonces retirées du catalogue ; les baux en cours restent honorés.
- **RG-17** Un avis ne peut être déposé que par un locataire ayant un bail avec ce bailleur.

## 5. Cycles de vie (patron State)

Chaque entité à cycle de vie est modélisée avec le patron **State**, de sorte que les transitions autorisées soient encapsulées dans les états et non dans des conditions dispersées.

- **Compte bailleur** : en attente, validé ; branches : correction demandée (retour à la soumission), refusé, suspendu.
- **Inscription étudiante** : visiteur, paiement en attente, inscrit ; en cas d'échec, retour à visiteur.
- **Annonce** : publiée, réservée, louée, archivée ; branche : suspendue.
- **Dossier de location** : déposé, accepté ou refusé (pièces demandées possibles), bail préparé.
- **Paiement** : en attente, confirmé ou échec (non encaissé) ; réservation confirmée ; remboursé.
- **Bail** : brouillon, en attente de signatures, signé, actif, terminé ; branches : en retard, résilié.
- **Incident** : reçu, intervention planifiée, résolu (confirmé par le locataire).
- **Candidature en cité** : à compléter, déposée, en étude, attribuée ; branches : rejetée, en liste d'attente, désistée.

## 6. Exigences non fonctionnelles

### 6.1 Performance

- Recherche sur carte : réponse en moins de 1,5 s au 95e centile pour 10 000 annonces indexées (cible à confirmer par un test de charge).
- Pages web et écrans mobiles utilisables sur connexion 3G : images optimisées, pagination, mise en cache.

### 6.2 Disponibilité et résilience

- Disponibilité cible de 99 % en production ; dégradation maîtrisée si un service est indisponible (circuit breaker).
- Aucun message perdu : événements persistés et rejouables, relances planifiées reprises après redémarrage.

### 6.3 Sécurité

- Authentification centralisée (OAuth2 / OpenID Connect, jetons JWT), contrôle d'accès par rôles : visiteur, étudiant inscrit, bailleur, gestionnaire, administrateur.
- Chiffrement des échanges (HTTPS) et des données sensibles : pièces d'identité, preuves de propriété, numéros Mobile Money.
- Confidentialité par conception : téléphone du bailleur jamais exposé par l'API ni l'interface, numéro de retrait masqué à l'écran, pièces visibles du seul administrateur.
- Déblocage de l'accès étudiant et crédit du solde virtuel uniquement sur confirmation signée de l'opérateur, jamais sur simple action du client ; paiements idempotents.
- Retraits : numéro unique enregistré, contrôle du solde, journal d'audit immuable des mouvements.
- Protection contre les failles courantes (OWASP Top 10), validation des entrées, limitation du débit sur les OTP, paiements et retraits, contrôle du type réel et de la taille des fichiers.
- Respect de la législation camerounaise sur la protection des données personnelles : consentement, finalité, droit d'accès et de suppression.

### 6.4 Utilisabilité et accessibilité

- Interface en français, extensible à l'anglais ; vocabulaire simple.
- Parcours mobile en peu d'étapes, boutons larges, lisibilité en plein soleil, mode économie de données.
- Notifications par SMS pour les utilisateurs sans smartphone ou sans connexion.

### 6.5 Maintenabilité et qualité

- Respect des principes SOLID, couverture de tests ciblée (cf. section 9), analyse statique continue.
- Documentation d'API (OpenAPI) et contrats d'événements versionnés.

### 6.6 Compatibilité

- Site web : navigateurs récents (Chrome, Firefox, Edge, Safari), responsive.
- Mobile : Android en priorité, iOS ensuite (React Native).

## 7. Architecture technique

> Détail complet et décisions à jour : [architecture.md](architecture.md).

### 7.1 Stack imposée

Spring Boot (microservices) · Vue.js (web) · React Native (mobile) · Kafka · RabbitMQ · Docker · GitLab / GitHub.

### 7.2 Microservices

- **bailleur-service** → remplacé par **utilisateur-service** (décision du 1er décembre 2026) : bailleurs, pièces justificatives, statuts de vérification, profil étudiant, statut inscrit, OTP — PostgreSQL.
- **logement-service** : biens, photos, équipements, disponibilité, favoris — PostgreSQL + PostGIS.
- **recherche-service** : catalogue public et recherche par campus, type et budget, index géographique et plein texte — Elasticsearch.
- **bail-service** : visites, dossiers de location, réservations, baux — PostgreSQL.
- **paiement-service** : inscriptions étudiantes, cautions, loyers, quittances, compte de collecte, soldes virtuels et retraits des bailleurs (écritures comptables non modifiables) — PostgreSQL.
- **maintenance-service** : incidents — MongoDB.
- **cite-service** : candidatures, attributions, états des lieux — PostgreSQL.
- **notification-service** : SMS, push, e-mail — Redis.

### 7.3 Socle technique

Spring Cloud Gateway (point d'entrée unique), Consul (découverte et configuration), Keycloak (identités et rôles), MinIO (stockage des photos et documents).

### 7.4 Communication asynchrone

- **Kafka** (événements métier) : annonce.publiee, chambre.reservee, bail.signe, loyer.paye, panne.signalee ; ajouts proposés : etudiant.inscrit, bailleur.valide, dossier.depose, retrait.effectue. Catalogue complet : [evenements.md](evenements.md).
- **RabbitMQ** (tâches) : relances de loyer planifiées, redimensionnement des photos, génération des quittances, envoi des notifications de décision.

### 7.5 Intégrations externes

- **MTN MoMo et Orange Money** : collecte des paiements (inscription, caution, loyers) avec confirmation signée de l'opérateur, et décaissement des retraits vers le numéro enregistré du bailleur ; rapprochement avec le grand livre.
- **Passerelle SMS** : OTP, relances, rappels.
- **OpenStreetMap / Leaflet** : cartes, géocodage, distance au campus en minutes.
- **PDFBox** : génération des baux et quittances.

## 8. Organisation de l'équipe

- **Architecte / Lead Developer** : conçoit les microservices et la recherche géographique, garantit SOLID et le patron State, pilote les intégrations (cartographie, Mobile Money, SMS).
- **Backend Developer** : annonces, visites, baux, loyers, cautions, maintenance ; calcul des échéances, pénalités et restitutions ; génération des PDF.
- **Frontend & Mobile Developer** : site Vue.js (recherche sur carte, espace bailleur, administration de la cité) et application React Native des étudiants (recherche, visites, paiement, pannes avec photo).
- **DevOps Engineer** : CI/CD, conteneurisation, déploiement, monitoring, environnements DEV / TEST / PROD, scans de sécurité.

> Répartition nominative à jour : [repartition-taches.md](repartition-taches.md).

## 9. Qualité, tests et DevOps

- **Gestion de version** : Git, GitFlow, GitHub avec miroir GitLab.
- **CI/CD** (GitHub Actions ou GitLab CI) : build, lint, tests, SonarQube, publication des images Docker, déploiement automatique en TEST.
- **Déploiement** : Docker Compose (DEV, TEST et PROD pour le moment), Traefik, Ansible ; Kubernetes envisagé plus tard.
- **Tests** : TDD sur le calcul des échéances, des pénalités et de la caution restituée, l'expiration des réservations, le classement des candidatures, le crédit du solde virtuel, les retraits et les paiements en échec ; Testcontainers (PostGIS, Kafka) ; Vitest, Jest, Cypress, Newman ; JMeter sur la recherche par carte.
- **Observabilité et sécurité** : Prometheus + Grafana, ELK, SonarQube, Trivy, OWASP ZAP.

## 10. Planification

Le planning à jour (7 sprints d'une journée, du 1er au 7 décembre 2026) est dans [repartition-taches.md](repartition-taches.md). Les jalons d'origine restent la trame :

- **Jalon 0 — Cadrage et conception** : cahier des charges, modélisation, interfaces, socle d'infrastructure.
- **Jalon 1 — Fondations** : authentification, inscription étudiante payante, vérification des bailleurs, publication des logements et photos, pipeline CI/CD.
- **Jalon 2 — Catalogue, visites et dossiers** : catalogue public et recherche, fiche détaillée, favoris, visites, dépôt et décision sur les dossiers, réservation par caution.
- **Jalon 3 — Bail et argent** : bail PDF, signature OTP, paiements Mobile Money, quittances, compte de collecte, soldes virtuels et retraits, échéances, relances et pénalités.
- **Jalon 4 — Incidents et cité** : incidents avec photo, candidatures, classement, états des lieux, restitution de la caution.
- **Jalon 5 — Administration, durcissement et recette** : modération, tableau de bord, tests de charge et de sécurité, déploiement PROD, documentation.

## 11. Risques et parades

- **Accès aux API Mobile Money** (agrément, délais) → développer derrière une interface avec simulateur (comme dans le prototype), brancher les API réelles ensuite.
- **Détention des fonds des bailleurs** par la plateforme (compte de collecte et soldes virtuels) → grand livre non modifiable, rapprochement quotidien avec l'opérateur, cadrage juridique à valider.
- **Fraude au retrait** → numéro unique enregistré, contrôle du solde, journal d'audit, plafond à définir.
- **Fraude à l'identité du bailleur** → examen des pièces par l'administrateur, concordance du nom avec le bien ou le mandat, suspension rapide.
- **Complexité des microservices** → contrats d'événements définis tôt, jeux de données communs, tests d'intégration automatisés.
- **Connectivité faible** → mode économie de données, SMS en repli, cache local sur mobile.
- **Cohérence des paiements** (doublons, confirmations perdues) → idempotence, rapprochement périodique.
- **Barrière des 500 FCFA** → vérifier l'acceptabilité auprès des étudiants lors de la démonstration.

## 12. Livrables et critères d'acceptation

### 12.1 Livrables

- Cahier des charges et dossier de conception (diagrammes UML, prototype interactif validé, maquettes d'interfaces).
- Code source des 8 microservices, du site Vue.js et de l'application React Native.
- Pipelines CI/CD, fichiers Docker et manifestes de déploiement.
- Jeux de tests automatisés et rapports (couverture, qualité, sécurité, charge).
- Documentation d'API, guide d'installation et guide utilisateur.

### 12.2 Critères d'acceptation

1. Un visiteur sans compte voit le catalogue avec les loyers mensuels et annuels, mais ni l'adresse, ni les équipements, ni les photos détaillées, ni la caution.
2. Après paiement confirmé de 500 FCFA, les informations complètes sont débloquées ; en cas d'échec, elles restent verrouillées et aucun reçu n'est émis.
3. Aucun écran ni aucune API n'affiche le téléphone d'un bailleur ni ne permet d'écrire à un bailleur.
4. Un bailleur non validé ne peut pas publier ; une fois validé, son annonce apparaît au catalogue avec ses photos.
5. Une visite se demande sans paiement ; un dossier accepté permet de préparer le bail, signé par les deux parties.
6. Un paiement confirmé produit une quittance avec référence et crédite le solde virtuel du bon bailleur ; un paiement en échec ne réserve rien et ne crédite rien.
7. Un retrait n'aboutit que vers le numéro enregistré et est refusé si le montant dépasse le solde ; compte de collecte et soldes dus restent cohérents.
8. Un incident avec photo suit reçu, intervention planifiée, résolu, puis confirmation du locataire.
9. Une candidature en cité affiche le statut et le rang indicatif ; le classement est reproductible.
10. Les calculs d'échéances, de pénalités et de caution restituée sont corrects sur les cas de test définis.

## 13. Hypothèses à valider

- Valeurs par défaut : délai de grâce, taux et plafond de pénalité, délai de restitution de la caution, taille maximale des photos, validité de l'inscription de 500 FCFA (à vie ou par année académique) et remboursement éventuel.
- Pondérations du score d'attribution en cité (critères du prototype : inscription active, éloignement, situation sociale).
- Réservation : le prototype exige le versement de la caution ; conserver ou non la fenêtre de 48 h et le remboursement automatique de la version 1.0.
- ~~Signature du bail : simple bouton dans le prototype ; OTP par SMS seul ou OTP et e-mail.~~ Tranché : OTP par SMS et e-mail.
- Campus : Ebolowa figure dans le contexte du projet mais pas dans la liste du prototype (Yaoundé I, Douala, Dschang, Buéa, Soa) ; à ajouter ou non.
- Message d'accueil du prototype : il annonce que l'inscription débloque le téléphone du bailleur, ce que contredisent tous les autres écrans ; ce document retient « jamais affiché » et le message est à corriger dans le prototype.
- Dossier de location : les coordonnées de l'étudiant sont transmises au bailleur ; confirmer que cette asymétrie est voulue.
- Modèle économique : aucune commission n'apparaît dans le prototype hors des 500 FCFA ; confirmer l'absence de commission sur les loyers et le cadre juridique de la détention des fonds.
- Paiement du loyer : le prototype le permet depuis la fiche d'un logement ; ce document le réserve aux baux actifs.
- Périmètre de la première démonstration : un campus pilote ou les cinq campus.

## 14. Passage à la modélisation des interfaces

Voir [interfaces.md](interfaces.md). La charte du prototype est conservée : vert LogeCampus (#14764F), police Inter, cartes arrondies, thèmes clair et sombre.
