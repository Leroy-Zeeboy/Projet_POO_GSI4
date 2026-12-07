# Cypress

Parcours web de bout en bout contre un site démarré (DEV ou TEST). Propriétaire : Bertrand.

```bash
cd tests/cypress && npm install
CYPRESS_MOT_DE_PASSE=... npx cypress run --config baseUrl=http://localhost:5173
```

- Connexion par le client Keycloak `tests-e2e` (DEV et TEST uniquement) avec les comptes de
  `infrastructure/keycloak/comptes-demo.sh` ; le mot de passe n'est jamais versionné.
- `cypress/e2e/parcours-bailleur.cy.js` : parcours 4 (B02, B03, B04, A01) et B09, avec contrôle RG-02.
- En CI : workflow `e2e` après chaque déploiement de `develop` sur TEST (variable `TEST_URL_WEB`).
