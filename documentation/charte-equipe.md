# Charte technique commune et répartition des tâches — LogeCampus

> Source : `LogeCampus_charte_repartition des taches.pdf` (version de travail à valider collectivement). Les points tranchés depuis sont signalés en note.

**Projet** : plateforme de recherche, de réservation et de gestion des logements étudiants.
**Équipe** : Abigaël, Gildas, Georges, Loïc, Patricia et Bertrand.

## 1. Objet du document

Le présent document rassemble la charte technique commune et la répartition des tâches de l'équipe LogeCampus. Il définit les technologies envisagées, les règles de développement et les responsabilités principales afin de faciliter la collaboration et d'assurer la cohérence du travail.

Il constitue une base commune de travail. Les choix techniques et la répartition pourront être ajustés après discussion et validation par l'ensemble des membres et, si nécessaire, par l'encadreur.

## 2. Charte technique commune

### 2.1 Objectifs

Tous les membres s'engagent à travailler selon des règles communes pour produire une solution cohérente, lisible, sécurisée, testable et facile à maintenir.

### 2.2 Technologies

| Composant | Technologie |
| --- | --- |
| Backend | Java avec Spring Boot |
| Frontend Web | Vue.js |
| Application mobile | React Native |
| Base de données | PostgreSQL (+ MongoDB, Redis, Elasticsearch selon les services) |
| Cartographie | OpenStreetMap et Leaflet |
| Conteneurisation | Docker |
| Gestion de versions | Git et GitHub |

### 2.3 Organisation du dépôt GitHub

```
LogeCampus/
  backend/
  frontend-web/
  mobile/
  infrastructure/
  documentation/
  tests/
  README.md
```

### 2.4 Règles de programmation

- Utiliser des noms explicites pour les variables, fonctions, méthodes et classes.
- Respecter les conventions propres à chaque langage et framework.
- Écrire un code lisible, structuré et commenté lorsque cela est utile.
- Éviter les répétitions inutiles et privilégier des composants réutilisables.
- Tester les fonctionnalités avant de proposer leur intégration.
- Documenter les choix techniques et les éléments difficiles à comprendre.

### 2.5 Gestion des branches et des modifications

- La branche `main` contient les versions stables du projet.
- La branche `develop` sert à intégrer les fonctionnalités en cours de développement.
- Chaque fonctionnalité ou correction importante est développée dans une branche dédiée, nommée avec le prénom de son auteur : `<prenom>/<sujet>` ou `<prenom>/fix-<sujet>`.
- Les modifications sont proposées par Pull Request et vérifiées avant leur fusion.
- Éviter de modifier directement `main` sans accord de l'équipe.

### 2.6 Sécurité et qualité

- Ne jamais publier de mots de passe, clés API ou informations confidentielles sur GitHub.
- Valider les données envoyées par les formulaires et les API.
- Prévoir une gestion sécurisée de l'authentification et des autorisations.
- Effectuer des tests avant chaque intégration importante.

### 2.7 Communication et collaboration

- Informer rapidement l'équipe en cas de difficulté ou de blocage.
- Signaler régulièrement les tâches terminées et celles qui restent à faire.
- Partager les décisions techniques qui peuvent affecter le travail des autres.
- Se concerter avant toute modification susceptible d'impacter plusieurs parties du projet.
- Participer aux réunions et aux séances de validation.

## 3. Répartition des tâches et responsabilités

| Membre | Responsabilité principale | Tâches principales |
| --- | --- | --- |
| Abigaël | Coordination du projet | Organiser le travail, suivre l'avancement, coordonner les échanges, centraliser la documentation et vérifier le respect des objectifs. |
| Gildas | Architecture et conception | Participer à la définition de l'architecture, concevoir les diagrammes UML et définir l'organisation technique globale. |
| Georges | Développement Backend | Développer les API, mettre en œuvre la logique métier, gérer les échanges avec la base de données et contribuer à l'authentification. |
| Loïc | Développement Web | Concevoir les interfaces Web, intégrer les maquettes et connecter le frontend aux API. |
| Patricia | Développement Mobile | Concevoir les interfaces mobiles et intégrer les fonctionnalités de l'application mobile. |
| Bertrand | Intégration, DevOps et tests | Participer à la mise en place de l'environnement technique, intégrer les composants, effectuer les tests et suivre la qualité du code. |

> La répartition détaillée par service, écran et sprint est dans [repartition-taches.md](repartition-taches.md).

### 3.1 Tâches communes à tous les membres

- Comprendre les objectifs et les fonctionnalités de LogeCampus.
- Respecter la présente charte technique et les décisions validées en équipe.
- Utiliser GitHub pour partager le code et suivre les modifications.
- Tester et documenter le travail réalisé.
- Signaler les difficultés rencontrées et demander de l'aide lorsque nécessaire.
- Participer aux revues, aux tests et à la validation collective.

## 4. Organisation générale du travail

1. **Analyse** : étudier les besoins et valider le cahier des charges.
2. **Conception** : définir l'architecture, les modèles de données, les diagrammes et les maquettes.
3. **Préparation** : configurer le dépôt GitHub et les environnements de développement.
4. **Développement** : réaliser progressivement les fonctionnalités backend, Web et mobile.
5. **Intégration** : connecter les différents composants et vérifier leur compatibilité.
6. **Tests et corrections** : identifier les erreurs, les corriger et valider les fonctionnalités.
7. **Documentation et présentation** : préparer les documents techniques et la démonstration du projet.

> Calendrier fixé : du 1er au 7 décembre 2026 (voir [repartition-taches.md](repartition-taches.md)).

## 5. Suivi et validation des tâches

Les tâches sont suivies dans GitHub Projects. Chaque tâche comporte un titre précis, une description, un responsable et un statut :

- **À faire** : la tâche n'a pas encore commencé.
- **En cours** : la tâche est en réalisation.
- **À vérifier** : la tâche est terminée par son responsable et attend une vérification.
- **Terminé** : la tâche a été vérifiée et validée.

Une tâche est considérée comme terminée lorsqu'elle répond au résultat attendu, que son fonctionnement a été vérifié et que les modifications utiles sont intégrées au dépôt commun.

## 6. Engagement collectif

Chaque membre s'engage à respecter les règles définies dans ce document, à communiquer de manière régulière, à respecter les responsabilités qui lui sont confiées et à contribuer à la réussite collective de LogeCampus. La charte et la répartition des tâches pourront être révisées d'un commun accord lorsque les besoins du projet évolueront.
