const { defineConfig } = require('cypress')

// Variables : CYPRESS_BASE_URL (site), CYPRESS_KEYCLOAK_URL, CYPRESS_MOT_DE_PASSE (jamais versionné).
module.exports = defineConfig({
  e2e: {
    baseUrl: 'http://localhost:5173',
    specPattern: 'cypress/e2e/**/*.cy.js',
    supportFile: 'cypress/support/e2e.js',
    viewportWidth: 1280,
    viewportHeight: 800,
    defaultCommandTimeout: 8000,
    video: false,
  },
  env: {
    KEYCLOAK_URL: 'http://localhost:8180',
  },
})
