import { decoderBase64Url, jetonAExpire, pointsKeycloak, rolesDuJeton } from './keycloak'

const encoder = (objet: object) =>
  Buffer.from(JSON.stringify(objet)).toString('base64').replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '')

test('points OpenID du royaume logecampus', () => {
  const points = pointsKeycloak({ keycloakUrl: 'http://10.0.2.2:8180/', keycloakRealm: 'logecampus' })
  expect(points.authorizationEndpoint).toBe('http://10.0.2.2:8180/realms/logecampus/protocol/openid-connect/auth')
  expect(points.tokenEndpoint).toBe('http://10.0.2.2:8180/realms/logecampus/protocol/openid-connect/token')
})

test('rôles et expiration lus dans le jeton', () => {
  const jeton = `x.${encoder({ exp: 2_000, realm_access: { roles: ['ETUDIANT', 'ETUDIANT_INSCRIT'] }, name: 'Aïcha' })}.y`
  expect(rolesDuJeton(jeton)).toEqual(['ETUDIANT', 'ETUDIANT_INSCRIT'])
  expect(jetonAExpire(jeton, 1_000_000)).toBe(false)
  expect(jetonAExpire(jeton, 1_990_000)).toBe(true)
  expect(rolesDuJeton('invalide')).toEqual([])
  expect(decoderBase64Url(encoder({ n: 'é' }))).toBe('{"n":"é"}')
})
