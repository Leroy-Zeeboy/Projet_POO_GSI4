/**
 * Parcours 4 — bailleur (documentation/interfaces.md, section 4) : compte et vérification (B02), publication (B03),
 * mes annonces (B04), puis validation par l'administrateur (A01). Comptes : infrastructure/keycloak/comptes-demo.sh.
 */
describe('Parcours bailleur', () => {
  it('le catalogue public n’affiche aucun contact direct (EF-01, RG-02)', () => {
    cy.visit('/catalogue/e01')
    cy.aucunContactDirect()
  })

  it('B02 — le bailleur voit le statut de vérification de son compte', () => {
    cy.visiterConnecte('/bailleur/b02', 'bailleur.demo')
    cy.contains('h1', 'Statut de vérification').should('be.visible')
    cy.aucunContactDirect()
  })

  it('B03 — le formulaire de publication est accessible et étiqueté', () => {
    cy.visiterConnecte('/bailleur/b03', 'bailleur.demo')
    cy.contains('h1', 'Publier un logement').should('be.visible')
    cy.get('input:not([type=hidden]), select, textarea').each(($champ) => {
      const id = $champ.attr('id')
      const etiquete = $champ.attr('aria-label') || $champ.attr('aria-labelledby') || (id && Cypress.$(`label[for="${id}"]`).length)
        || $champ.closest('label').length
      expect(Boolean(etiquete), `champ ${id || $champ.attr('name')} étiqueté`).to.eq(true)
    })
  })

  it('B04 — mes annonces se chargent (liste ou état vide)', () => {
    cy.visiterConnecte('/bailleur/b04', 'bailleur.demo')
    cy.contains('h1', 'Mes annonces').should('be.visible')
    cy.contains(/erreur/i).should('not.exist')
  })

  it('A01 — l’administrateur ouvre la file de validation des bailleurs', () => {
    cy.visiterConnecte('/admin/a01', 'admin.demo')
    cy.contains('h1', 'Validation des bailleurs').should('be.visible')
  })

  it('un étudiant n’entre pas dans l’espace bailleur', () => {
    cy.visiterConnecte('/bailleur/b04', 'etudiant.demo')
    cy.contains('h1', 'Mes annonces').should('not.exist')
  })

  it('B09 — le bailleur suit les incidents de ses locataires (EF-45)', () => {
    cy.visiterConnecte('/bailleur/b09', 'bailleur.demo')
    cy.contains('h1', 'Incidents des locataires').should('be.visible')
    cy.aucunContactDirect()
  })
})
