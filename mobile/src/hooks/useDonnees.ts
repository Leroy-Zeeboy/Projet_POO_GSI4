// Chargement asynchrone avec les trois états d'un écran : chargement, erreur, prêt.
import { useCallback, useEffect, useRef, useState } from 'react'
import { messageErreur } from '../api/erreurs'

export type EtatDonnees<T> =
  | { etat: 'chargement'; donnees?: undefined; erreur?: undefined }
  | { etat: 'erreur'; donnees?: undefined; erreur: string }
  | { etat: 'pret'; donnees: T; erreur?: undefined }

export function useDonnees<T>(charger: () => Promise<T>, dependances: unknown[], actif = true) {
  const [etat, setEtat] = useState<EtatDonnees<T>>({ etat: 'chargement' })
  const generation = useRef(0)
  const chargerRef = useRef(charger)
  chargerRef.current = charger

  const recharger = useCallback(async () => {
    const courant = ++generation.current
    setEtat((precedent) => (precedent.etat === 'pret' ? precedent : { etat: 'chargement' }))
    try {
      const donnees = await chargerRef.current()
      if (courant === generation.current) setEtat({ etat: 'pret', donnees })
    } catch (e) {
      if (courant === generation.current) setEtat({ etat: 'erreur', erreur: messageErreur(e) })
    }
  }, [])

  useEffect(() => {
    if (actif) recharger()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [actif, recharger, ...dependances])

  return { ...etat, recharger, modifier: (donnees: T) => setEtat({ etat: 'pret', donnees }) }
}
