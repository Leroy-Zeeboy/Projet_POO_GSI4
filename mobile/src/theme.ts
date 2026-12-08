import { useColorScheme } from 'react-native'

/** Charte LogeCampus (documentation/interfaces.md, section 1) : thèmes clair et sombre. */
export const couleurs = {
  vert: '#14764F',
  vertFonce: '#0D573A',
  fond: '#EAF5EE',
  accent: '#F3C96B',
  texte: '#152A22',
  surface: '#FFFFFF',
}

export type Couleurs = typeof couleurs

export const couleursSombres: Couleurs = {
  vert: '#14764F',
  vertFonce: '#0D573A',
  fond: '#0F1D17',
  accent: '#F3C96B',
  texte: '#E6F2EC',
  surface: '#17291F',
}

export function choisirCouleurs(schema: string | null | undefined): Couleurs {
  return schema === 'dark' ? couleursSombres : couleurs
}

/** Couleurs du thème suivi par l'appareil. */
export function useCouleurs(): Couleurs {
  return choisirCouleurs(useColorScheme())
}

export const rayon = 14
/** Zone tactile minimale (documentation/interfaces.md). */
export const zoneTactileMin = 44
/** Police de la charte ; chargée avec expo-font quand la police sera embarquée. */
export const police = 'Inter'
