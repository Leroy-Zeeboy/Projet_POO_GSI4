import { act, renderHook, waitFor } from '@testing-library/react-native'
import * as AuthSession from 'expo-auth-session'
import * as SecureStore from 'expo-secure-store'
import type { Configuration } from '../config'
import { useAuthKeycloak } from './authentification'

jest.mock('expo-secure-store', () => {
  const coffre = new Map<string, string>()
  return {
    __coffre: coffre,
    getItemAsync: jest.fn(async (cle: string) => coffre.get(cle) ?? null),
    setItemAsync: jest.fn(async (cle: string, valeur: string) => void coffre.set(cle, valeur)),
    deleteItemAsync: jest.fn(async (cle: string) => void coffre.delete(cle)),
  }
})

jest.mock('expo-auth-session', () => ({
  makeRedirectUri: () => 'logecampus://connexion',
  useAuthRequest: () => [{ codeVerifier: 'v' }, null, jest.fn(async () => ({ type: 'success', params: { code: 'c' } }))],
  exchangeCodeAsync: jest.fn(async () => ({ accessToken: 'acces-1', refreshToken: 'r-1' })),
  refreshAsync: jest.fn(),
  revokeAsync: jest.fn(async () => true),
  ResponseType: { Code: 'code' },
}))

jest.mock('expo-web-browser', () => ({ maybeCompleteAuthSession: jest.fn() }))

const coffre = (SecureStore as unknown as { __coffre: Map<string, string> }).__coffre
const config = { keycloakUrl: 'http://kc', keycloakRealm: 'logecampus', keycloakClient: 'mobile' } as Configuration

beforeEach(() => {
  coffre.clear()
  jest.clearAllMocks()
})

test('la connexion survit au redémarrage de l’application', async () => {
  coffre.set('logecampus.rafraichissement', 'r-ancien')
  ;(AuthSession.refreshAsync as jest.Mock).mockResolvedValue({ accessToken: 'acces-2', refreshToken: 'r-nouveau' })

  const { result } = renderHook(() => useAuthKeycloak(config))

  await waitFor(() => expect(result.current.connecte).toBe(true))
  expect(AuthSession.refreshAsync).toHaveBeenCalledWith(expect.objectContaining({ refreshToken: 'r-ancien' }), expect.anything())
  expect(await result.current.obtenirJeton()).toBe('acces-2')
  expect(coffre.get('logecampus.rafraichissement')).toBe('r-nouveau')
})

test('session refusée par Keycloak au redémarrage : jeton effacé, utilisateur déconnecté', async () => {
  coffre.set('logecampus.rafraichissement', 'r-expire')
  ;(AuthSession.refreshAsync as jest.Mock).mockRejectedValue(new Error('invalid_grant'))

  const { result } = renderHook(() => useAuthKeycloak(config))

  await waitFor(() => expect(coffre.has('logecampus.rafraichissement')).toBe(false))
  expect(result.current.connecte).toBe(false)
})

test('connexion : le jeton de rafraîchissement est rangé dans le coffre sécurisé ; déconnexion : effacé', async () => {
  const { result } = renderHook(() => useAuthKeycloak(config))

  await act(async () => result.current.connexion())
  expect(result.current.connecte).toBe(true)
  expect(SecureStore.setItemAsync).toHaveBeenCalledWith('logecampus.rafraichissement', 'r-1')

  await act(async () => result.current.deconnexion())
  expect(result.current.connecte).toBe(false)
  expect(coffre.has('logecampus.rafraichissement')).toBe(false)
})
