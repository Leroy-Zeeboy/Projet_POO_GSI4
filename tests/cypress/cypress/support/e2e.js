/**
 * Connexion sans passer par l'écran Keycloak : jeton obtenu par le client « tests-e2e » (DEV et TEST uniquement),
 * puis déposé là où le site le range (sessionStorage « logecampus.jeton », voir frontend-web/src/stores/session.ts).
 */
Cypress.Commands.add('connecter', (utilisateur) => {
  const motDePasse = Cypress.env('MOT_DE_PASSE')
  expect(motDePasse, 'CYPRESS_MOT_DE_PASSE').to.be.a('string').and.not.be.empty
  return cy
    .request({
      method: 'POST',
      url: `${Cypress.env('KEYCLOAK_URL')}/realms/logecampus/protocol/openid-connect/token`,
      form: true,
      body: { grant_type: 'password', client_id: 'tests-e2e', username: utilisateur, password: motDePasse },
      log: false,
    })
    .its('body.access_token')
})

Cypress.Commands.add('visiterConnecte', (chemin, utilisateur) => {
  cy.connecter(utilisateur).then((jeton) => {
    cy.visit(chemin, { onBeforeLoad: (fenetre) => fenetre.sessionStorage.setItem('logecampus.jeton', jeton) })
  })
})

/** RG-02 : aucun bouton d'appel, aucun lien tel:, aucune messagerie. */
Cypress.Commands.add('aucunContactDirect', () => {
  cy.get('a[href^="tel:"], a[href^="sms:"], a[href^="https://wa.me"]').should('not.exist')
  cy.contains(/appeler le bailleur|envoyer un message/i).should('not.exist')
})
