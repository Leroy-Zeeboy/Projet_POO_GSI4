// Données d'un écran de liste : rechargées à chaque retour sur l'écran (statuts à jour après une action).
import { useFocusEffect } from '@react-navigation/native'
import { useCallback } from 'react'
import { useDonnees } from './useDonnees'

export function useDonneesEcran<T>(charger: () => Promise<T>, dependances: unknown[]) {
  const donnees = useDonnees(charger, dependances, false)
  const { recharger } = donnees
  useFocusEffect(
    useCallback(() => {
      recharger()
      // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [recharger, ...dependances]),
  )
  return donnees
}
