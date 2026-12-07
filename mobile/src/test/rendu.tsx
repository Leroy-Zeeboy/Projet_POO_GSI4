// Rendu d'un écran pour les tests : services avec bouchon, session simulée, navigation simulée.
import { render } from '@testing-library/react-native'
import type { ReactElement, ReactNode } from 'react'
import { creerClientBouchon } from '../api/bouchon'
import type { ClientApi } from '../api/client'
import type { Authentification } from '../auth/authentification'
import { stockageMemoire } from '../cache/cache'
import { FournisseurServicesAvec } from '../services/Services'

export const navigation = { navigate: jest.fn(), goBack: jest.fn() }
export let parametresRoute: unknown = undefined
export function definirParametres(p: unknown) {
  parametresRoute = p
}

jest.mock('@react-navigation/native', () => {
  const reel = jest.requireActual('@react-navigation/native')
  const { useEffect } = jest.requireActual('react')
  const rendu = jest.requireActual('./rendu')
  return {
    ...reel,
    useNavigation: () => rendu.navigation,
    useRoute: () => ({ params: rendu.parametresRoute }),
    useFocusEffect: (effet: () => void) => useEffect(effet, [effet]),
  }
})

const config = { apiUrl: 'http://p', keycloakUrl: 'http://k', keycloakRealm: 'logecampus', keycloakClient: 'mobile', bouchons: true }

export function rendreEcran(ecran: ReactElement, options: { api?: ClientApi; connecte?: boolean; inscrit?: boolean } = {}) {
  const api = options.api ?? creerClientBouchon({ inscrit: options.inscrit, lecturesAvantReponse: 1 })
  const auth: Authentification = {
    connecte: options.connecte ?? true,
    connexion: jest.fn(async () => undefined),
    deconnexion: jest.fn(async () => undefined),
    obtenirJeton: async () => 'jeton',
    rafraichir: jest.fn(async () => undefined),
  }
  const Enveloppe = ({ children }: { children: ReactNode }) => (
    <FournisseurServicesAvec auth={auth} stockage={stockageMemoire()} config={config} api={api}>
      {children}
    </FournisseurServicesAvec>
  )
  return { api, auth, ...render(ecran, { wrapper: Enveloppe }) }
}
