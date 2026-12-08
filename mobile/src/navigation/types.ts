// Routes de l'application ; un écran = son identifiant (C01, E01 à E16).
import { useNavigation, useRoute, type NavigatorScreenParams, type RouteProp } from '@react-navigation/native'
import type { NativeStackNavigationProp } from '@react-navigation/native-stack'

export type ParamsPaiement =
  | { type: 'CAUTION'; logementId: string; titre: string; montantFcfa: number; bailId?: string }
  | { type: 'LOYER'; bailId: string; titre: string; loyerMensuelFcfa: number }

/** Barre d'onglets : Catalogue (E01), Visites (E07), Dossier (E09), Paiements (E11), Plus. */
export type ParamsOnglets = {
  Catalogue: undefined
  Visites: undefined
  Dossier: undefined
  Paiements: undefined
  Plus: undefined
}

export type ParamsPile = {
  Accueil: NavigatorScreenParams<ParamsOnglets> | undefined
  C01: undefined
  E02: undefined
  E03: { logementId: string }
  E04: ParamsPaiement
  E05: undefined
  E06: { logementId: string; titre: string }
  E08: { logementId: string; titre: string }
  E10: undefined
  E12: undefined
  E13: undefined
  E14: undefined
  E15: undefined
  E16: undefined
}

export type Navigation = NativeStackNavigationProp<ParamsPile>

export function useNav(): Navigation {
  return useNavigation<Navigation>()
}

export function useParams<K extends keyof ParamsPile>(): ParamsPile[K] {
  return useRoute<RouteProp<ParamsPile, K>>().params as ParamsPile[K]
}
