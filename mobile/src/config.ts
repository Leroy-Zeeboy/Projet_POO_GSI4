import Constants from 'expo-constants'

/** Configuration lue dans app.json (`expo.extra`) ; EXPO_PUBLIC_BOUCHONS=false force l'API réelle. */
export type Configuration = {
  apiUrl: string
  keycloakUrl: string
  keycloakRealm: string
  keycloakClient: string
  /** Vrai : l'application tourne sur les bouchons des contrats OpenAPI, sans backend. */
  bouchons: boolean
}

type Extra = Partial<Record<keyof Configuration, unknown>>

export function lireConfiguration(
  extra: Extra = (Constants.expoConfig?.extra ?? {}) as Extra,
  bouchonsEnv: string | undefined = process.env.EXPO_PUBLIC_BOUCHONS,
): Configuration {
  const texte = (valeur: unknown, defaut: string) => (typeof valeur === 'string' && valeur !== '' ? valeur : defaut)
  return {
    apiUrl: texte(extra.apiUrl, 'http://10.0.2.2:8080'),
    keycloakUrl: texte(extra.keycloakUrl, 'http://10.0.2.2:8180'),
    keycloakRealm: texte(extra.keycloakRealm, 'logecampus'),
    keycloakClient: texte(extra.keycloakClient, 'mobile'),
    bouchons: bouchonsEnv !== undefined ? bouchonsEnv !== 'false' : extra.bouchons !== false,
  }
}
