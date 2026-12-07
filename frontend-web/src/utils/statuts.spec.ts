import { describe, expect, it } from 'vitest'
import { statutAffiche } from './statuts'

describe('statuts', () => {
  it('emploie le même mot pour un même statut', () => {
    expect(statutAffiche('paiement', 'EN_ATTENTE').libelle).toBe('En attente')
    expect(statutAffiche('visite', 'EN_ATTENTE').libelle).toBe('En attente')
    expect(statutAffiche('bailleur', 'EN_ATTENTE').libelle).toBe('En attente')
    expect(statutAffiche('paiement', 'ECHEC')).toEqual({ libelle: 'Échec', ton: 'echec' })
  })

  it('reprend les libellés des contrats', () => {
    expect(statutAffiche('dossier', 'DEPOSE').libelle).toBe('Transmis')
    expect(statutAffiche('bail', 'SIGNE').libelle).toBe('Signé par les deux parties')
  })

  it('colore les statuts de la cité (G01 à G03)', () => {
    expect(statutAffiche('candidatureCite', 'ATTRIBUEE')).toEqual({ libelle: 'Attribuée', ton: 'succes' })
    expect(statutAffiche('candidatureCite', 'REJETEE')).toEqual({ libelle: 'Rejetée', ton: 'echec' })
    expect(statutAffiche('candidatureCite', 'LISTE_ATTENTE').ton).toBe('attente')
    expect(statutAffiche('sessionCite', 'OUVERTE')).toEqual({ libelle: 'Ouverte', ton: 'succes' })
    expect(statutAffiche('etatDesLieux', 'SIGNE')).toEqual({ libelle: 'Signé', ton: 'succes' })
    expect(statutAffiche('etatDesLieux', 'A_FAIRE').ton).toBe('attente')
  })

  it('affiche un code inconnu tel quel', () => {
    expect(statutAffiche('annonce', 'NOUVEAU')).toEqual({ libelle: 'NOUVEAU', ton: 'neutre' })
  })
})
