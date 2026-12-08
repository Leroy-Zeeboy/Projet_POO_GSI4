import { beforeEach, describe, expect, it } from 'vitest'
import { bouchonCompteBailleur, bouchonSolde, reinitialiserBouchons, transportBouchons } from './bouchons'

const INTERDITS = /"(telephone|telephoneRetrait|numeroMobileMoney|numeroRetrait|numeroPayeur)"/

const appel = (methode: string, url: string, corps?: unknown, entetes: Record<string, string> = {}) => transportBouchons(methode, url, corps, entetes)

describe('bouchons des contrats', () => {
  beforeEach(() => reinitialiserBouchons())

  it('ne renvoient jamais de téléphone en clair (RG-02)', async () => {
    const formulaire = new FormData()
    for (const [cle, valeur] of Object.entries({ nomComplet: 'Jean Ndjock', telephoneRetrait: '677123456', operateurRetrait: 'MTN', typePiece: 'CNI', numeroPiece: '1', adresse: 'Yaoundé' })) formulaire.append(cle, valeur)
    formulaire.append('pieceIdentite', new Blob(['x'], { type: 'image/png' }))
    formulaire.append('preuvePropriete', new Blob(['x'], { type: 'application/pdf' }))
    const creation = await appel('POST', '/api/comptes/bailleurs', formulaire)
    expect(creation.statut).toBe(201)
    const paiement = await appel('POST', '/api/paiements', { type: 'INSCRIPTION', operateur: 'MTN', numeroPayeur: '677123456', nomComplet: 'A' }, { 'Idempotency-Key': 'k' })
    const lectures = [
      creation,
      paiement,
      await appel('GET', '/api/comptes/bailleurs/moi'),
      await appel('GET', '/api/comptes/bailleurs'),
      await appel('GET', '/api/soldes/moi'),
      await appel('GET', '/api/catalogue/logements'),
      await appel('GET', '/api/logements/miens'),
      await appel('GET', '/api/visites/recues'),
      await appel('GET', '/api/baux/miens'),
      await appel('GET', '/api/soldes/collecte/transactions'),
      await appel('GET', '/api/incidents/recus'),
    ]
    for (const reponse of lectures) {
      expect(JSON.stringify(reponse.corps)).not.toMatch(INTERDITS)
      expect(JSON.stringify(reponse.corps)).not.toContain('677123456')
    }
  })

  it('ne donnent au catalogue public que les champs d’EF-01', async () => {
    const { corps } = await appel('GET', '/api/catalogue/logements')
    const carte = (corps as { elements: Record<string, unknown>[] }).elements[0]
    expect(Object.keys(carte).sort()).toEqual(['campus', 'distanceMinutes', 'logementId', 'loyerAnnuelFcfa', 'loyerMensuelFcfa', 'placesRestantes', 'titre', 'type', 'verifie', 'visiteDisponible'])
  })

  it('n’accordent rien sur un paiement en échec (RG-09)', async () => {
    const { corps } = await appel('POST', '/api/paiements', { type: 'INSCRIPTION', operateur: 'MTN', numeroPayeur: '677123499', nomComplet: 'A' }, { 'Idempotency-Key': 'k1' })
    const paiement = (await appel('GET', `/api/paiements/${(corps as { id: string }).id}`)).corps as Record<string, unknown>
    expect(paiement.statut).toBe('ECHEC')
    expect(paiement.quittanceNumero).toBeUndefined()
    expect(((await appel('GET', '/api/comptes/etudiants/moi')).corps as Record<string, unknown>).statutInscription).toBe('VISITEUR')
  })

  it('renvoient le même paiement pour la même clé d’idempotence', async () => {
    const demande = { type: 'INSCRIPTION', operateur: 'MTN', numeroPayeur: '677123456', nomComplet: 'A' }
    const premier = await appel('POST', '/api/paiements', demande, { 'Idempotency-Key': 'k2' })
    const second = await appel('POST', '/api/paiements', demande, { 'Idempotency-Key': 'k2' })
    expect(second.statut).toBe(200)
    expect((second.corps as { id: string }).id).toBe((premier.corps as { id: string }).id)
  })

  it('refusent un retrait supérieur au solde ou aux liquidités (RG-10)', async () => {
    bouchonCompteBailleur('VALIDE')
    bouchonSolde(10000, 5000)
    expect((await appel('POST', '/api/retraits', { montantFcfa: 10001 }, { 'Idempotency-Key': 'r1' })).corps).toMatchObject({ type: 'https://logecampus.cm/erreurs/solde-insuffisant' })
    expect((await appel('POST', '/api/retraits', { montantFcfa: 8000 }, { 'Idempotency-Key': 'r2' })).corps).toMatchObject({ type: 'https://logecampus.cm/erreurs/liquidites-insuffisantes' })
    expect((await appel('POST', '/api/retraits', { montantFcfa: 4000 }, { 'Idempotency-Key': 'r3' })).statut).toBe(202)
  })
})
