# Tests de bout en bout, d'API et de charge

Propriétaire : Bertrand (JMeter : Gildas). Les tests unitaires et d'intégration vivent dans chaque module.

| Dossier | Outil | Contenu |
| --- | --- | --- |
| `newman/` | Postman / Newman | Socle, parcours API 1 et 2 (S3) et incident (parcours 5) contre la passerelle |
| `cypress/` | Cypress | Parcours web (bailleur, administration, cité) |
| `jmeter/` | JMeter | Recherche : 1,5 s au 95e centile pour 10 000 annonces (CdC 6.1) |

```bash
npx newman run tests/newman/logecampus.postman_collection.json -e tests/newman/environnement-test.json \
  --env-var motDePasse="$DEMO_MOT_DE_PASSE" --delay-request 1000
```
