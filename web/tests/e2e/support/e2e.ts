// Cypress E2E Support File
import './commands'

// Global configuration
Cypress.config('defaultCommandTimeout', 10000)

// Custom commands for VoyageCam
declare global {
  namespace Cypress {
    interface Chainable {
      loginAs(role: 'voyageur' | 'guichetier' | 'controleur' | 'chauffeur' | 'admin'): Chainable<void>
      mockApi(endpoint: string, response: any): Chainable<void>
    }
  }
}

// Login command
Cypress.Commands.add('loginAs', (role) => {
  const credentials = {
    voyageur: { username: 'voyageur1', password: 'test123' },
    guichetier: { username: 'guichetier1', password: 'test123' },
    controleur: { username: 'controleur1', password: 'test123' },
    chauffeur: { username: 'chauffeur1', password: 'test123' },
    admin: { username: 'admin1', password: 'test123' },
  }

  const creds = credentials[role]
  cy.session([role], () => {
    cy.visit('/login')
    // Mock Keycloak login for E2E
    cy.window().then((win) => {
      win.localStorage.setItem('kc_test_user', JSON.stringify({
        access_token: 'mock_token',
        role: role.toUpperCase(),
        username: creds.username,
      }))
    })
    cy.visit('/')
  })
})

// Mock API command
Cypress.Commands.add('mockApi', (endpoint, response) => {
  cy.intercept('**/api/v1' + endpoint, { statusCode: 200, body: response }).as(`mock${endpoint.replace(/\//g, '_')}`)
})

export {}