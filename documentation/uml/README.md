# Diagrammes UML

Dossier réservé aux diagrammes UML du projet (à ajouter).

Convention proposée :

- Source éditable en **PlantUML** (`.puml`) ou **Mermaid** (`.md`), pour que les assistants IA puissent les lire ; export image (`.png` ou `.svg`) à côté, même nom.
- Un fichier par diagramme, nommé `<type>-<sujet>`.

| Fichier prévu | Diagramme |
| --- | --- |
| `cas-utilisation.puml` | Cas d'utilisation par acteur (visiteur, étudiant inscrit, bailleur, gestionnaire de cité, administrateur) |
| `composants.puml` | Composants et dépendances entre services |
| `classes-<service>.puml` | Modèle du domaine de chaque service |
| `etats-<entite>.puml` | Cycles de vie : compte bailleur, inscription, annonce, dossier, paiement, bail, incident, candidature |
| `sequence-inscription.puml` | Inscription de 500 FCFA et rappel opérateur |
| `sequence-reservation.puml` | Réservation par caution |
| `sequence-loyer.puml` | Paiement du loyer, quittance, crédit du solde |
| `sequence-retrait.puml` | Retrait du bailleur |
| `deploiement.puml` | Déploiement DEV / TEST / PROD |
