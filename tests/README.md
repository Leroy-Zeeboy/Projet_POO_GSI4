# Tests de bout en bout, d'API et de charge

Propriétaire : Bertrand (JMeter : Gildas). Les tests unitaires et d'intégration vivent dans chaque module.

| Dossier | Outil | Contenu |
| --- | --- | --- |
| `newman/` | Postman / Newman | Parcours API 1 à 6 contre la passerelle |
| `cypress/` | Cypress | Parcours web (bailleur, administration, cité) |
| `jmeter/` | JMeter | Recherche : 1,5 s au 95e centile pour 10 000 annonces (CdC 6.1) |

```bash
npx newman run tests/newman/logecampus.postman_collection.json --env-var base=http://localhost:8080
```
