import { creerClientBouchon } from './bouchon'
import { ErreurApi } from './erreurs'

const maintenant = () => new Date('2026-12-07T10:00:00Z')

async function confirmer(api: ReturnType<typeof creerClientBouchon>, id: string) {
  let p = await api.lirePaiement(id)
  while (p.statut === 'EN_ATTENTE') p = await api.lirePaiement(id)
  return p
}

test('RG-01 : un visiteur ne voit que les champs publics et n’ouvre pas la fiche détaillée', async () => {
  const api = creerClientBouchon({ maintenant })
  const page = await api.rechercherCatalogue({})
  expect(page.total).toBeGreaterThan(0)
  const carte = page.elements[0] as unknown as Record<string, unknown>
  expect(carte).not.toHaveProperty('adresse')
  expect(carte).not.toHaveProperty('cautionFcfa')
  expect(carte).not.toHaveProperty('equipements')
  await expect(api.lireLogement(page.elements[0].logementId)).rejects.toMatchObject({ status: 403 })
})

test('RG-02 : aucune réponse ne contient de téléphone ni de numéro complet', async () => {
  const api = creerClientBouchon({ maintenant, inscrit: true })
  const page = await api.rechercherInscrit({})
  const fiche = await api.lireLogement(page.elements[0].logementId)
  const p = await api.creerPaiement({ type: 'CAUTION', operateur: 'MTN', numeroPayeur: '677123456', logementId: fiche.id }, 'k1')
  const texte = JSON.stringify([page, fiche, p, await api.listerBaux(), await api.listerPaiements(0, 20)])
  expect(texte).not.toMatch(/telephone|numeroMobileMoney|numeroRetrait/i)
  expect(texte).not.toContain('677123456')
})

test('EF-02 : inscription confirmée par l’opérateur → statut inscrit et reçu numéroté', async () => {
  const api = creerClientBouchon({ maintenant })
  const p = await api.creerPaiement({ type: 'INSCRIPTION', operateur: 'MTN', numeroPayeur: '677123456', nomComplet: 'Aïcha Ndongo' }, 'k1')
  expect(p.montantFcfa).toBe(500)
  expect((await api.lireProfil()).statutInscription).toBe('PAIEMENT_EN_ATTENTE')
  const final = await confirmer(api, p.id)
  expect(final.statut).toBe('CONFIRME')
  const profil = await api.lireProfil()
  expect(profil.statutInscription).toBe('INSCRIT')
  expect(profil.recuNumero).toBe(final.quittanceNumero)
})

test('RG-09 : un paiement en échec ne débloque rien et n’émet aucun reçu', async () => {
  const api = creerClientBouchon({ maintenant })
  const p = await api.creerPaiement({ type: 'INSCRIPTION', operateur: 'ORANGE', numeroPayeur: '691234500', nomComplet: 'Aïcha Ndongo' }, 'k1')
  const final = await confirmer(api, p.id)
  expect(final.statut).toBe('ECHEC')
  expect(final.quittanceNumero).toBeNull()
  expect((await api.lireProfil()).statutInscription).toBe('VISITEUR')
  expect((await api.listerQuittances(0, 10)).total).toBe(0)
})

test('Idempotency-Key : un double envoi ne crée pas de second paiement', async () => {
  const api = creerClientBouchon({ maintenant })
  const demande = { type: 'INSCRIPTION' as const, operateur: 'MTN' as const, numeroPayeur: '677123456', nomComplet: 'Aïcha Ndongo' }
  const a = await api.creerPaiement(demande, 'meme-cle')
  const b = await api.creerPaiement(demande, 'meme-cle')
  expect(b.id).toBe(a.id)
  expect((await api.listerPaiements(0, 20)).total).toBe(1)
})

test('EF-30 : caution confirmée → réservation confirmée ; échec → aucune réservation', async () => {
  const api = creerClientBouchon({ maintenant, inscrit: true })
  const logementId = 'a1b2c3d4-0000-4000-8000-000000000001'
  await api.ouvrirReservation(logementId)
  const echec = await api.creerPaiement({ type: 'CAUTION', operateur: 'MTN', numeroPayeur: '677123400', logementId }, 'k1')
  await confirmer(api, echec.id)
  expect((await api.listerReservations())[0].statut).toBe('EN_ATTENTE_PAIEMENT')
  const ok = await api.creerPaiement({ type: 'CAUTION', operateur: 'MTN', numeroPayeur: '677123456', logementId }, 'k2')
  expect(ok.montantFcfa).toBe(50000)
  await confirmer(api, ok.id)
  expect((await api.listerReservations())[0].statut).toBe('CONFIRMEE')
  await expect(api.ouvrirReservation(logementId)).rejects.toMatchObject({ status: 409 })
})

test('RG-05 : pas de réservation sans caution configurée', async () => {
  const api = creerClientBouchon({ maintenant, inscrit: true })
  await expect(api.ouvrirReservation('a1b2c3d4-0000-4000-8000-000000000003')).rejects.toMatchObject({ status: 409 })
})

test('EF-34 puis RG-08 : signature OTP horodatée, caution, bail actif et loyer payable au mois ou à l’année', async () => {
  const api = creerClientBouchon({ maintenant, inscrit: true })
  const [bail] = await api.listerBaux()
  const otp = await api.demanderOtp('SIGNATURE_BAIL', bail.id)
  expect(otp.canaux).toEqual(['SMS', 'EMAIL'])
  await expect(api.signerBail(bail.id, otp.otpId, '000000')).rejects.toMatchObject({ status: 422, details: { essaisRestants: 2 } })
  const signe = await api.signerBail(bail.id, otp.otpId, '123456')
  expect(signe.statut).toBe('SIGNE')
  expect(signe.signeEtudiantLe).toBe('2026-12-07T10:00:00.000Z')
  await expect(
    api.creerPaiement({ type: 'LOYER', operateur: 'MTN', numeroPayeur: '677123456', bailId: bail.id, periode: 'MOIS' }, 'l0'),
  ).rejects.toBeInstanceOf(ErreurApi)
  const caution = await api.creerPaiement({ type: 'CAUTION', operateur: 'MTN', numeroPayeur: '677123456', logementId: bail.logementId, bailId: bail.id }, 'c1')
  await confirmer(api, caution.id)
  expect((await api.lireBail(bail.id)).statut).toBe('ACTIF')
  const annuel = await api.creerPaiement({ type: 'LOYER', operateur: 'MTN', numeroPayeur: '677123456', bailId: bail.id, periode: 'ANNEE' }, 'l1')
  expect(annuel.montantFcfa).toBe(bail.loyerMensuelFcfa * 12)
  await confirmer(api, annuel.id)
  const echeancier = await api.lireEcheancier(bail.id)
  expect(echeancier.echeances.every((e) => e.statut === 'PAYE')).toBe(true)
})

test('RG-13 : sans bail actif, pas de signalement d’incident', async () => {
  const api = creerClientBouchon({ maintenant, inscrit: true })
  await expect(api.signalerIncident({ type: 'PLOMBERIE', description: 'Fuite sous l’évier' })).rejects.toMatchObject({ status: 403 })
})

async function bailActif(api: ReturnType<typeof creerClientBouchon>) {
  const [bail] = await api.listerBaux()
  const otp = await api.demanderOtp('SIGNATURE_BAIL', bail.id)
  await api.signerBail(bail.id, otp.otpId, '123456')
  const caution = await api.creerPaiement({ type: 'CAUTION', operateur: 'MTN', numeroPayeur: '677123456', logementId: bail.logementId, bailId: bail.id }, 'c')
  await confirmer(api, caution.id)
  return bail
}

test('EF-44 à EF-48 : incident reçu, résolu, confirmé ou rouvert avec motif', async () => {
  const api = creerClientBouchon({ maintenant, inscrit: true })
  const bail = await bailActif(api)
  const incident = await api.signalerIncident({ type: 'PLOMBERIE', description: 'Fuite sous l’évier' })
  expect(incident).toMatchObject({ statut: 'RECU', bailId: bail.id, avecPhoto: false })
  await expect(api.confirmerResolution(incident.id)).rejects.toMatchObject({ status: 409 })
  api.simulerDecisionIncident(incident.id, 'RESOLU', 'Joint changé')
  await expect(api.rouvrirIncident(incident.id, '')).rejects.toMatchObject({ status: 400 })
  expect((await api.rouvrirIncident(incident.id, 'Fuite revenue')).statut).toBe('ROUVERT')
})

test('EF-50, EF-51 : candidature à compléter, pièce obligatoire, dépôt puis rang indicatif', async () => {
  const api = creerClientBouchon({ maintenant, inscrit: true })
  const [session] = await api.listerSessionsCite()
  const creee = await api.creerCandidature(session.id, { matricule: '21Y1234', niveau: 'LICENCE_2', inscriptionActive: true, eloignementKm: 300, situationSociale: 'DIFFICULTE_MODEREE' })
  expect(creee.etat).toBe('A_COMPLETER')
  await expect(api.deposerCandidature(creee.id)).rejects.toMatchObject({ status: 409 })
  await api.ajouterPieceCandidature(creee.id, { uri: 'file://p.jpg', nom: 'p.jpg', typeMime: 'image/jpeg' })
  const deposee = await api.deposerCandidature(creee.id)
  expect(deposee).toMatchObject({ etat: 'EN_ETUDE', rangIndicatif: 12, nombreCandidats: 80 })
  await expect(api.creerCandidature(session.id, creee)).rejects.toMatchObject({ status: 409 })
  api.simulerAttribution(creee.id, 'Bloc A, 12')
  expect((await api.accepterChambre(creee.id)).accepteeLe).toBeTruthy()
})

test('EF-25 : une visite dans le passé est refusée', async () => {
  const api = creerClientBouchon({ maintenant, inscrit: true })
  const logementId = 'a1b2c3d4-0000-4000-8000-000000000001'
  await expect(api.demanderVisite({ logementId, date: '2026-12-06', creneau: 'H09_11' })).rejects.toMatchObject({ status: 400 })
  const visite = await api.demanderVisite({ logementId, date: '2026-12-07', creneau: 'H14_16' })
  expect(visite.statut).toBe('EN_ATTENTE')
})

test('EF-19 : aucun résultat → conseils', async () => {
  const api = creerClientBouchon({ maintenant })
  const page = await api.rechercherCatalogue({ budgetMax: 1000, type: 'STUDIO' })
  expect(page.total).toBe(0)
  expect(page.conseils).toEqual(['AUGMENTER_BUDGET', 'CHANGER_TYPE'])
  const annuel = await api.rechercherCatalogue({ budgetMax: 300000, periode: 'ANNEE' })
  expect(annuel.elements.every((e) => e.loyerAnnuelFcfa <= 300000)).toBe(true)
})
