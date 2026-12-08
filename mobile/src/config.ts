import Constants from 'expo-constants'

/**
 * Configuration lue dans app.json (`expo.extra`), surchargée par les variables d'environnement d'Expo :
 * EXPO_PUBLIC_BOUCHONS=false force l'API réelle ; EXPO_PUBLIC_API_URL et EXPO_PUBLIC_KEYCLOAK_URL donnent l'adresse
 * du PC sur le Wi-Fi (un téléphone ne joint pas « localhost », et 10.0.2.2 ne vaut que pour l'émulateur Android).
 */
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
  // Références littérales : Expo n'injecte que les variables EXPO_PUBLIC_* écrites telles quelles.
  env: { apiUrl?: string; keycloakUrl?: string } = { apiUrl: process.env.EXPO_PUBLIC_API_URL, keycloakUrl: process.env.EXPO_PUBLIC_KEYCLOAK_URL },
): Configuration {
  const texte = (valeur: unknown, defaut: string) => (typeof valeur === 'string' && valeur !== '' ? valeur : defaut)
  return {
    apiUrl: texte(env.apiUrl, texte(extra.apiUrl, 'http://10.0.2.2:8080')),
    keycloakUrl: texte(env.keycloakUrl, texte(extra.keycloakUrl, 'http://10.0.2.2:8180')),
    keycloakRealm: texte(extra.keycloakRealm, 'logecampus'),
    keycloakClient: texte(extra.keycloakClient, 'mobile'),
    bouchons: bouchonsEnv !== undefined ? bouchonsEnv !== 'false' : extra.bouchons !== false,
  }
}
