describe('Login Flow', () => {
  beforeEach(() => {
    cy.visit('/login')
  })

  it('should display login page with VoyageCam branding', () => {
    cy.contains('h1', 'VoyageCam').should('be.visible')
    cy.contains('Billetterie & Embarquement').should('be.visible')
  })

  it('should have login button for voyageurs', () => {
    cy.contains('button', 'Connexion Voyageur').should('be.visible').and('not.be.disabled')
  })

  it('should have role-specific login buttons', () => {
    cy.contains('button', 'Guichetier / Admin Agence').should('be.visible')
    cy.contains('button', 'Contrôleur').should('be.visible')
    cy.contains('button', 'Chauffeur').should('be.visible')
  })

  it('should show test credentials', () => {
    cy.contains('voyageur1').should('be.visible')
    cy.contains('test123').should('be.visible')
  })

  it('should redirect to Keycloak on login click', () => {
    cy.intercept('**/auth/realms/voyagecam/**').as('keycloakRequest')
    cy.contains('button', 'Connexion Voyageur').click()
    cy.wait('@keycloakRequest').then((interception) => {
      expect(interception.request.url).to.include('/auth/realms/voyagecam/')
    })
  })
})

describe('Protected Routes', () => {
  it('should redirect to login when accessing backoffice without auth', () => {
    cy.visit('/backoffice')
    cy.url().should('include', '/login')
  })

  it('should redirect to login when accessing controleur without auth', () => {
    cy.visit('/controleur')
    cy.url().should('include', '/login')
  })

  it('should redirect to login when accessing chauffeur without auth', () => {
    cy.visit('/chauffeur')
    cy.url().should('include', '/login')
  })
})