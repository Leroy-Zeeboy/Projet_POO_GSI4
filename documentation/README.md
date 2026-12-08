# Documentation — LogeCampus

Chaque document existe en deux formats, avec le même contenu :

- **`.docx` (Word)** pour la lecture, l'impression et l'encadreur ;
- **`.md` (Markdown)** pour la lecture par les assistants IA et le suivi dans Git.

Le Markdown est la source : on modifie le `.md`, puis `make documentation` regénère le `.docx` (prérequis : pandoc et python-docx). La charte d'équipe garde aussi son PDF d'origine (`charte-equipe.pdf`).

| Document (Markdown · Word) | Contenu | Quand le lire |
| --- | --- | --- |
| [cahier-des-charges.md](cahier-des-charges.md) · [cahier-des-charges.docx](cahier-des-charges.docx) | Exigences EF-01 à EF-63, règles RG-01 à RG-17, cycles de vie, exigences non fonctionnelles, critères d'acceptation | Avant toute fonctionnalité métier |
| [interfaces.md](interfaces.md) · [interfaces.docx](interfaces.docx) | 33 écrans (C, E, B, A, G), parcours, composants, charte graphique | Avant tout écran web ou mobile |
| [architecture.md](architecture.md) · [architecture.docx](architecture.docx) | Services, ports, routes, sécurité, environnements, dépôt, décisions techniques | Avant toute modification d'un service |
| [evenements.md](evenements.md) · [evenements.docx](evenements.docx) | Catalogue des événements Kafka et leurs payloads | Avant de produire ou consommer un événement |
| [repartition-taches.md](repartition-taches.md) · [repartition-taches.docx](repartition-taches.docx) | Sprints S0 à S6 (1er–7 décembre 2026), responsables, risques | Chaque matin à la planification |
| [charte-equipe.md](charte-equipe.md) · [charte-equipe.docx](charte-equipe.docx) | Règles de collaboration, branches, suivi des tâches | À l'arrivée dans le projet |
| [rapport-projet.md](rapport-projet.md) · [rapport-projet.docx](rapport-projet.docx) | Rapport de projet : besoins, conception, réalisation, tests, organisation, bilan | Pour la soutenance et le dossier final |
| [uml/](uml/) | Diagrammes UML (à venir) | Conception |
| [adr/](adr/) | Décisions d'architecture enregistrées | Pour comprendre un choix |

Règles :

- Un changement d'exigence, de contrat ou de décision se fait **dans le même commit** que le code concerné.
- Ne pas modifier un `.docx` à la main : il serait écrasé à la prochaine génération.
