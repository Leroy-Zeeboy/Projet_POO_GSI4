import { beforeEach, describe, expect, it } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useSession } from './session'

describe('session', () => {
  beforeEach(() => {
    sessionStorage.clear()
    setActivePinia(createPinia())
  })

  it('affiche « Visiteur » sans connexion', () => {
    expect(useSession().statutProfil).toBe('Visiteur')
  })

  it('affiche « Étudiant inscrit » dans l’en-tête (EF-03)', () => {
    const session = useSession()
    session.choisirProfilDemo(['ETUDIANT', 'ETUDIANT_INSCRIT'])
    expect(session.statutProfil).toBe('Étudiant inscrit')
    expect(session.a('ETUDIANT_INSCRIT')).toBe(true)
  })
})
