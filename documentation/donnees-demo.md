# Jeu de données de démonstration — LogeCampus

> Version du 7 décembre 2026 · Responsable : Abigaël · Utilisé par [recette.md](recette.md) et la soutenance.
> Ce document fixe **ce que contient** le jeu de démonstration (5 campus, logements, bailleurs, étudiants, cité). Le chargement se fait par les API des services (collections Newman de `tests/`) et non par écriture directe dans les bases, pour respecter « une base par service ». Les montants sont en FCFA entiers ; le loyer annuel vaut toujours le loyer mensuel × 12.

## 1. Comptes (royaume Keycloak `logecampus`)

Les comptes ci-dessous sont **à créer** dans le royaume de TEST (ils n'existent pas encore dans `infrastructure/keycloak/realm-logecampus.json`, qui ne contient que les comptes de service). Les mots de passe ne figurent pas dans le dépôt : ils sont transmis à l'équipe hors dépôt.

| Identifiant | Rôles | Usage |
| --- | --- | --- |
| `etudiant.demo` | ETUDIANT | Parcours 1 avant l'inscription de 500 FCFA |
| `etudiant.inscrit` | ETUDIANT, ETUDIANT_INSCRIT | Parcours 2, 3, 5 et candidature en cité |
| `etudiant.cite1` à `etudiant.cite4` | ETUDIANT, ETUDIANT_INSCRIT | Candidatures du parcours 6 (classement, liste d'attente) |
| `bailleur.valide` | BAILLEUR | Bailleur validé qui publie (parcours 2 à 5) |
| `bailleur.attente` | BAILLEUR | Bailleur en attente de validation (parcours 4) |
| `admin.demo` | ADMIN | A01 à A04 |
| `gestionnaire.cite` | GESTIONNAIRE_CITE | G01 à G03 |

## 2. Campus

Codes du contrat `annonce.publiee` (voir [evenements.md](evenements.md)).

| Code | Campus |
| --- | --- |
| `YAOUNDE_1` | Université de Yaoundé I |
| `DOUALA` | Université de Douala |
| `DSCHANG` | Université de Dschang |
| `BUEA` | Université de Buéa |
| `SOA` | Université de Yaoundé II (Soa) |

## 3. Bailleurs

Aucun téléphone de bailleur n'est affiché nulle part (RG-02) ; les numéros de retrait sont ceux du simulateur Mobile Money.

| Bailleur | Statut | Campus | Logements |
| --- | --- | --- | --- |
| Bailleur A (`bailleur.valide`) | Validé | Yaoundé I, Soa | 4 |
| Bailleur B | Validé | Douala | 3 |
| Bailleur C | Validé | Dschang, Buéa | 3 |
| Bailleur D (`bailleur.attente`) | En attente | Douala | 0 (publication bloquée, RG-03) |
| Bailleur E | Suspendu | Buéa | 1 (retiré du catalogue, RG-16) |

## 4. Logements

Au moins deux logements par campus, tous types représentés, une à six photos chacun.

| N° | Titre | Campus | Type | Distance (min) | Loyer mensuel | Loyer annuel | Caution | Statut |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Chambre meublée Ngoa-Ekellé | YAOUNDE_1 | Chambre | 5 | 25 000 | 300 000 | 50 000 | Publiée |
| 2 | Studio Bastos étudiants | YAOUNDE_1 | Studio | 15 | 45 000 | 540 000 | 90 000 | Publiée |
| 3 | Mini-cité Les Manguiers | SOA | Mini-cité | 10 | 15 000 | 180 000 | 30 000 | Publiée (3 places) |
| 4 | Chambre Soa centre | SOA | Chambre | 8 | 12 000 | 144 000 | — (sans caution configurée) | Publiée |
| 5 | Appartement Ndogbong | DOUALA | Appartement | 20 | 60 000 | 720 000 | 120 000 | Publiée |
| 6 | Studio Logbessou | DOUALA | Studio | 12 | 35 000 | 420 000 | 70 000 | Réservée |
| 7 | Chambre PK17 | DOUALA | Chambre | 7 | 18 000 | 216 000 | 36 000 | Louée |
| 8 | Mini-cité Foto | DSCHANG | Mini-cité | 6 | 10 000 | 120 000 | 20 000 | Publiée |
| 9 | Studio Dschang ville | DSCHANG | Studio | 18 | 22 000 | 264 000 | 44 000 | Publiée |
| 10 | Chambre Molyko | BUEA | Chambre | 5 | 20 000 | 240 000 | 40 000 | Publiée |
| 11 | Studio Bonduma | BUEA | Studio | 14 | 30 000 | 360 000 | 60 000 | Publiée |

## 5. Cité universitaire

Valeurs par défaut de cite-service (`application.yml`, EF-61) : pondérations inscription active 40, éloignement 35, situation sociale 25 ; éloignement maximal noté à 300 km ; délai d'acceptation 72 h.

| Session | Année | Chambres | Caution | État de départ |
| --- | --- | --- | --- | --- |
| Cité universitaire de Ngoa-Ekellé (Yaoundé I) | 2026-2027 | 2 | 15 000 | Clôturée (classement en étude), 4 candidatures en étude |
| Résidence universitaire de Dschang | 2026-2027 | 2 | 12 000 | Liste validée : 1 chambre acceptée, 1 attribuée en attente d'acceptation, 1 en liste d'attente |
| Cité universitaire de Douala | 2026-2027 | 30 | 15 000 | Fermée (critères publiés) |

Candidatures de Ngoa-Ekellé (ordre attendu du classement : 1, 3, 4, 2) :

| Étudiant | Matricule | Inscription active | Éloignement | Situation sociale | Score attendu |
| --- | --- | --- | --- | --- | --- |
| `etudiant.cite1` | 21Y1001 | Oui | 250 km | Grande difficulté | 4 000 + 35 × 83 + 2 500 = 9 405 |
| `etudiant.cite2` | 21Y1002 | Oui | 40 km | Aucune difficulté | 4 000 + 35 × 13 + 0 = 4 455 |
| `etudiant.cite3` | 21Y1003 | Oui | 300 km | Difficulté modérée | 4 000 + 3 500 + 1 250 = 8 750 |
| `etudiant.cite4` | 21Y1004 | Oui | 120 km | Difficulté modérée | 4 000 + 35 × 40 + 1 250 = 6 650 |

Le site web en mode bouchons (`VITE_BOUCHONS=true`) contient les mêmes sessions de cité (`frontend-web/src/views/cite/bouchonsCite.ts`).
