# CLAUDE.md — LogeCampus

Les règles du projet sont dans AGENTS.md, chargé ci-dessous en entier. **En cas de conflit entre ce fichier et AGENTS.md, AGENTS.md fait foi.**
Ce fichier n'ajoute que la méthode de travail propre à Claude Code ; il ne remplace ni ne résume aucune règle.

@AGENTS.md

## Méthode de travail pour Claude Code

1. **Comprendre avant de coder.** Pour une fonctionnalité, lis l'exigence (EF/RG) dans `documentation/cahier-des-charges.md`, l'écran dans `documentation/interfaces.md`, puis le `openapi.yaml` du service et les événements concernés dans `documentation/evenements.md`.
2. **Plan d'abord** pour tout changement qui touche plus d'un service, `backend/commun/`, un contrat OpenAPI ou un événement : présente le plan et attends l'accord avant de modifier des fichiers.
3. **Tests d'abord** pour les calculs listés dans AGENTS.md (section 8) : écris le test, montre-le en échec, puis écris le code.
4. **Vérifie** : lance `mvn -f backend/pom.xml -pl <service> -am verify` (ou `npm run lint && npm run test` côté web et mobile) et donne le résultat réel.
5. **Documente** : si un contrat, une exigence ou une décision change, mets à jour le fichier de `documentation/` concerné dans le même commit.
6. **Termine** par un résumé court : fichiers modifiés, EF/RG couvertes, ce qui reste à faire ou n'a pas été vérifié.

## Points d'attention

- Avant de terminer une modification d'API, cherche les champs `telephone`, `numeroMobileMoney`, `numeroRetrait` dans les DTO et réponses que tu as touchés. Ils ne doivent jamais en sortir (RG-02) ; `ConfidentialiteRg02Test` doit rester vert.
- Pour tout code d'argent (paiement-service), relis la section 6 d'AGENTS.md avant de proposer la modification, et utilise `MontantFcfa`.
- Ne lance pas le socle complet (`--profile socle --profile services`) sans le demander : il consomme 12 à 16 Go de mémoire.
- Ne fais ni commit ni push sans demande explicite.
