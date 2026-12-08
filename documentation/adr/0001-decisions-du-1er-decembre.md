# ADR 0001 — Décisions d'architecture du 1er décembre 2026

Statut : acceptées.

## 1. utilisateur-service remplace bailleur-service

**Contexte** : le cahier des charges ne confie à aucun service le profil étudiant, le statut « inscrit » ni l'OTP.
**Décision** : un seul service `utilisateur-service` gère bailleurs, pièces, validation, profil étudiant, statut inscrit et OTP.
**Conséquence** : `bailleur-service` n'existe pas ; les événements `bailleur.*` et `etudiant.inscrit` sont produits par `utilisateur`.

## 2. PROD en Docker Compose

**Décision** : la production tourne pour le moment sur une VM avec Docker Compose et Traefik, déployée par Ansible. k3s est envisagé plus tard.
**Conséquence** : un seul fichier `infrastructure/docker-compose.prod.yml` ; pas de manifestes Kubernetes pour la v1.

## 3. Signature du bail par OTP envoyé par SMS et par e-mail

**Décision** : le code OTP de signature est envoyé sur les deux canaux ; l'un ou l'autre suffit à signer.
**Conséquence** : notification-service gère SMS et SMTP dès S2.

## 4. Registre de schémas pour les événements

**Décision** : chaque événement Kafka a un JSON Schema publié dans Apicurio Registry ; la CI vérifie la compatibilité ascendante.
**Conséquence** : Apicurio fait partie du socle Docker Compose ; les schémas vivent dans `backend/commun/src/main/resources/schemas/`.
