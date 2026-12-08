# Prérequis — LogeCampus

Outils à installer sur chaque poste avant de travailler sur le projet. Les versions indiquées sont celles du squelette ; une version plus récente de même niveau convient.

## Tous les membres

| Outil | Version | Vérifier | Usage |
| --- | --- | --- | --- |
| Git | 2.40+ | `git --version` | Gestion de versions |
| Docker + Docker Compose | Docker 24+, Compose v2 | `docker compose version` | Socle local (bases, Kafka, Keycloak…) |
| Mémoire vive | 8 Go minimum, 16 Go conseillés | — | Le socle seul prend environ 6 Go ; tout lancer en prend 12 à 16 |

## Backend (Gildas, Georges, Abigaël, Bertrand)

| Outil | Version | Vérifier |
| --- | --- | --- |
| JDK (Temurin conseillé) | 21 | `java -version` |
| Maven | 3.9+ | `mvn -v` |
| IDE | IntelliJ IDEA ou VS Code + Extension Pack for Java | — |

Dépendances principales (gérées par Maven, rien à installer) : Spring Boot 3.5.0, Spring Cloud 2025.0.0, springdoc-openapi 2.8.9, PDFBox 3.0.5, client MinIO 8.5.17, Testcontainers.

## Web (Loïc, Abigaël)

| Outil | Version | Vérifier |
| --- | --- | --- |
| Node.js | 22 LTS | `node -v` |
| npm | 10+ | `npm -v` |

Dépendances (dans `frontend-web/package.json`) : Vue 3.5, Vue Router 4, Pinia 3, Leaflet 1.9, Vite 6, Vitest 3, TypeScript 5.7.

## Mobile (Patricia)

| Outil | Version | Vérifier |
| --- | --- | --- |
| Node.js | 22 LTS | `node -v` |
| Android Studio + émulateur Android | récent | — |
| Application Expo Go (téléphone) | compatible SDK 53 | — |

Dépendances (dans `mobile/package.json`) : Expo SDK 53, React Native 0.79, React Navigation 7. Après `npm install`, lancer `npx expo install --fix` pour aligner les versions.

## DevOps et tests (Bertrand)

| Outil | Version | Usage |
| --- | --- | --- |
| Ansible | 2.15+ | Déploiement PROD |
| Newman | `npx newman` | Tests d'API |
| Cypress | `npx cypress` | Tests web de bout en bout |
| JMeter | 5.6+ | Test de charge de la recherche |

## Documentation (Gildas, Abigaël)

| Outil | Version | Usage |
| --- | --- | --- |
| pandoc | 3.x | Conversion Markdown → Word (`make documentation`) |
| Python + python-docx | 3.10+ / 1.1+ | Mise en forme des tableaux Word (`pip install python-docx`) |

## Comptes et accès

- Accès au dépôt GitHub et au tableau GitHub Projects.
- Fichier `.env` local copié depuis `.env.example` (jamais commité).
- Secrets CI (SonarQube, registre d'images) gérés par Bertrand dans GitHub.
