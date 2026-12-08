# Guide utilisateur — LogeCampus

> Version du 7 décembre 2026 · Responsable : Abigaël · Écrans décrits dans [interfaces.md](interfaces.md).
> LogeCampus permet de trouver, réserver et gérer un logement étudiant au Cameroun (Yaoundé I, Douala, Dschang, Buéa, Soa). **Tout passe par l'application** : vous n'appelez jamais le bailleur et ne lui écrivez jamais directement, et son numéro n'est jamais affiché.

## 1. Avant de commencer

- **Étudiants** : application mobile (Android), ou site web.
- **Bailleurs, administrateurs, gestionnaires de cité** : site web.
- Les montants sont en francs CFA. Les dates et heures sont celles du Cameroun.
- Les paiements se font par Mobile Money (MTN ou Orange). Un paiement n'est **confirmé** que lorsque l'opérateur l'a validé : tant que vous voyez « En attente », rien n'est encore encaissé. En cas d'« Échec », rien n'est encaissé : touchez « Réessayer ».
- Chaque statut porte toujours le même mot : « En attente », « Confirmé », « Échec », « Validé », « Refusé »…

## 2. Étudiant

### 2.1 Parcourir le catalogue (E01)

1. Ouvrez l'onglet **Catalogue**.
2. Filtrez par campus, type de logement et budget. Le bouton **Mensuel / Annuel** change l'affichage des loyers (annuel = mensuel × 12).
3. Sans inscription, vous voyez le titre, la distance du campus en minutes, le type et les loyers. L'adresse, les équipements, les photos détaillées et la caution s'affichent après l'inscription.

### 2.2 S'inscrire (500 FCFA, E02)

1. Touchez **Voir les infos** sur un logement, puis **S'inscrire**.
2. Saisissez votre nom, votre numéro Mobile Money et l'opérateur, puis validez le paiement sur votre téléphone.
3. Après confirmation, vous recevez un **reçu numéroté** et votre profil devient « Étudiant inscrit ».

### 2.3 Visiter, déposer un dossier, réserver

- **Visite (E06, E07)** : choisissez une date et un des quatre créneaux. La visite est gratuite. Suivez sa réponse dans **Visites**.
- **Dossier (E08, E09)** : indiquez votre date d'entrée souhaitée et un message. Suivez les étapes dans **Dossier** : transmis, accepté ou refusé.
- **Réserver (E04, E05)** : payez la caution. La réservation n'est confirmée qu'après le paiement confirmé ; une seule réservation est possible par chambre.

### 2.4 Signer le bail (E10)

1. Quand le bailleur a préparé le bail, ouvrez **Plus › Mon bail** et lisez le PDF.
2. Touchez **Signer** : un code à usage unique vous est envoyé par **SMS et par e-mail**. Saisissez-le. La signature est horodatée.
3. Le jour de l'entrée, l'état des lieux d'entrée est fait avec photos.

### 2.5 Payer le loyer (E11, E04)

1. Ouvrez **Paiements** : le prochain loyer et son échéance s'affichent.
2. Choisissez de payer **un mois** ou **un an**, l'opérateur et le numéro payeur.
3. Après confirmation, une **quittance numérotée** est disponible dans l'historique. Après l'échéance et le délai de grâce, une relance puis une pénalité peuvent s'appliquer.

### 2.6 Signaler une panne (E13, E12)

1. **Plus › Incidents › Signaler** : type (plomberie ou fuite, électricité, sécurité, autre), description et, si vous le souhaitez, une photo.
2. Suivez l'incident : reçu, intervention planifiée, résolu. Quand c'est réparé, **confirmez la résolution** ou rouvrez l'incident.

### 2.7 Candidater à la cité universitaire (E14)

1. **Plus › Cité universitaire** : choisissez une session **ouverte**. Les critères et leurs poids (inscription active, éloignement, situation sociale) sont affichés avant l'ouverture et ne changent plus.
2. Saisissez votre **matricule**, votre **niveau** (licence 1 à 3, master, doctorat), si votre inscription est active, la distance de votre domicile familial et votre situation sociale.
3. Ajoutez au moins une **pièce justificative** (PDF ou photo, 5 Mo au plus), puis **Déposer**. Une seule candidature par session.
4. Suivez le **statut** : à compléter, déposée, en étude, attribuée, liste d'attente, rejetée ou désistée. Le **rang** affiché (par exemple « 3 sur 120 ») est **indicatif** : il peut évoluer jusqu'à la validation de la liste.
5. Si une chambre vous est **attribuée**, vous êtes prévenu et devez **l'accepter avant la date limite** (72 heures par défaut). Sans réponse, la chambre passe à l'étudiant suivant de la liste d'attente.
6. Si vous renoncez, touchez **Se désister** : la chambre est aussitôt proposée au suivant. Une fois les clés remises, la sortie passe par l'état des lieux de sortie.

## 3. Bailleur (site web)

1. **Créer le compte (B01)** : nom, numéro de retrait Mobile Money, pièce d'identité, adresse, preuve de propriété ou mandat. Ce numéro ne sert qu'aux retraits ; il n'est jamais montré aux étudiants.
2. **Statut de vérification (B02)** : en attente, correction demandée (corrigez et soumettez à nouveau), refusé ou validé.
3. **Publier (B03)** : une fois validé, renseignez le titre, le loyer mensuel (1 000 FCFA au moins), la caution, le type, le campus et une à six photos (images, 5 Mo au plus).
4. **Mes annonces (B04)** : publiée, réservée, louée.
5. **Visites (B06) et dossiers (B05)** : confirmez, reportez ou refusez les visites ; acceptez ou refusez les dossiers.
6. **Baux (B07)** : préparez le bail après acceptation, puis suivez les signatures.
7. **Solde et retraits (B08)** : les loyers et cautions payés créditent votre solde virtuel. Un retrait part uniquement vers votre numéro enregistré (affiché masqué) et ne peut pas dépasser votre solde.
8. **Incidents (B09)** : répondez, planifiez l'intervention, marquez résolu.

## 4. Administrateur (site web)

- **Validation des bailleurs (A01)** : contrôlez que le nom est identique sur la pièce d'identité et la preuve de propriété, puis validez, demandez une correction (motif obligatoire) ou refusez.
- **Compte de collecte (A02)** : encaissements, soldes dus aux bailleurs, transactions détaillées.
- **Modération (A03)** : annonces et avis signalés ; suspension d'un bailleur (ses annonces quittent le catalogue).
- **Tableau de bord (A04)** : taux d'occupation, loyers moyens par campus, incidents ouverts.

## 5. Gestionnaire de cité (site web)

### 5.1 Session de candidatures (G01)

1. Remplissez **Nouvelle session** : résidence, année académique (format « 2026-2027 »), nombre de chambres disponibles, caution en FCFA, puis **Créer la session**.
2. La session est **Fermée** et ses critères sont **publiés immédiatement** : poids de l'inscription active, de l'éloignement et de la situation sociale, fixés par le paramétrage. Ils ne changent plus, ce qui rend le classement reproductible.
3. **Ouvrir** : les étudiants inscrits peuvent candidater.
4. **Clôturer** : plus aucune candidature n'est reçue ; les candidatures déposées passent « En étude ». Les candidatures « À compléter » ne sont pas classées.

### 5.2 Classement et attribution (G02)

1. Choisissez la session. Le classement trie les candidatures par **score** décroissant ; à score égal, la candidature déposée la première passe devant.
   - Score = poids de l'inscription active × (100 si active) + poids de l'éloignement × note d'éloignement (sur 100, maximale à partir du plafond) + poids de la situation sociale × note (0, 50 ou 100).
2. **Valider la liste** : les rangs sont figés. Les candidatures au-delà du nombre de chambres passent en **liste d'attente**.
3. Pour chaque candidature retenue, saisissez le **numéro de chambre** et touchez **Attribuer**. L'étudiant est notifié et doit accepter avant la date limite affichée. Une chambre ne peut être attribuée qu'à une personne à la fois, et pas plus de chambres que disponibles.
4. **Rejeter** demande toujours un motif.
5. **Liste d'attente** : en cas de désistement ou de délai dépassé, la chambre libérée est attribuée **automatiquement** au premier de la liste. Vous pouvez aussi attribuer une chambre restante à une personne de la liste.

### 5.3 États des lieux (G03)

1. Choisissez la session : les chambres **acceptées** s'affichent avec l'état de leurs états des lieux (À faire, Signé).
2. **Faire l'entrée** à la remise des clés : pour chaque élément de la checklist (porte et serrure, fenêtres, murs, sol, lit, mobilier, électricité, plomberie, clés), choisissez Bon état, Usure normale ou Dégradé, ajoutez un commentaire et des photos (images, six au plus). **Enregistrer** garde le travail en cours.
3. **Signer** : tous les éléments doivent être renseignés. La signature est horodatée ; l'état des lieux ne se modifie plus.
4. **Faire la sortie** (après l'entrée signée) : même checklist ; pour un élément **Dégradé**, indiquez la retenue en FCFA.
5. À la signature de la sortie, la **caution restituée** est calculée : caution − retenues des éléments dégradés à la sortie qui ne l'étaient pas à l'entrée. L'usure normale n'est jamais retenue et le montant ne descend jamais sous zéro.

## 6. Questions fréquentes

| Question | Réponse |
| --- | --- |
| Puis-je appeler le bailleur ? | Non. Tout passe par l'application : visites, dossiers, bail, paiements, incidents. |
| Mon paiement reste « En attente » | Validez la demande sur votre téléphone. S'il passe en « Échec », rien n'est encaissé : réessayez. |
| J'ai payé deux fois par erreur | Un même paiement confirmé deux fois par l'opérateur n'est compté qu'une fois. |
| Mon rang en cité a changé | Il est indicatif jusqu'à la validation de la liste par le gestionnaire. |
| Je n'ai pas accepté ma chambre à temps | L'attribution a expiré et la chambre est passée à l'étudiant suivant. |
