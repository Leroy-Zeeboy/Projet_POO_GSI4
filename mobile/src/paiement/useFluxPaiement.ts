// Flux de paiement commun à E02 et E04 : saisie, en attente, échec (Réessayer), confirmé.
// Une clé d'idempotence par tentative : un double appui ne crée pas de second débit ;
// « Réessayer » après un échec crée un nouveau paiement (contrat paiement-service).
import { useCallback, useEffect, useRef, useState } from 'react'
import { ErreurApi, messageErreur } from '../api/erreurs'
import type { DemandePaiement, Paiement } from '../api/types'
import type { EtatFlux } from '../components/FenetreFlux'
import { useApi } from '../services/Services'
import { nouvelleCle } from '../utils/uuid'
import { etatFlux, suivrePaiement, type OptionsSuivi } from './suivi'

export function useFluxPaiement(optionsSuivi: OptionsSuivi = {}) {
  const api = useApi()
  const [etat, setEtat] = useState<EtatFlux>('SAISIE')
  const [paiement, setPaiement] = useState<Paiement | null>(null)
  const [erreur, setErreur] = useState<string | undefined>()
  const cle = useRef<string | null>(null)
  const actif = useRef(true)
  useEffect(
    () => () => {
      actif.current = false
    },
    [],
  )

  const suivre = useCallback(
    async (initial: Paiement) => {
      setPaiement(initial)
      setEtat(etatFlux(initial))
      const final = await suivrePaiement((id) => api.lirePaiement(id), initial, { ...optionsSuivi, estAnnule: () => !actif.current })
      if (!actif.current) return final
      setPaiement(final)
      setEtat(etatFlux(final))
      if (final.statut === 'ECHEC') setErreur(final.motifEchec ?? 'Le paiement a échoué. Aucun montant n’a été encaissé.')
      cle.current = null
      return final
    },
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [api],
  )

  const lancer = useCallback(
    async (demande: DemandePaiement): Promise<Paiement | null> => {
      cle.current ??= nouvelleCle()
      setErreur(undefined)
      setEtat('EN_ATTENTE')
      try {
        const cree = await api.creerPaiement(demande, cle.current)
        return await suivre(cree)
      } catch (e) {
        // Inscription déjà en attente : on reprend le suivi du paiement existant.
        if (e instanceof ErreurApi && e.status === 409 && e.details.paiementId) {
          return suivre(await api.lirePaiement(e.details.paiementId))
        }
        cle.current = null
        setErreur(messageErreur(e))
        setEtat('ECHEC')
        return null
      }
    },
    [api, suivre],
  )

  const reinitialiser = useCallback(() => {
    cle.current = null
    setPaiement(null)
    setErreur(undefined)
    setEtat('SAISIE')
  }, [])

  return { etat, paiement, erreur, lancer, reinitialiser }
}
