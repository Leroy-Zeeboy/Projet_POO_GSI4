// Services partagés par les écrans : client d'API, session (Keycloak PKCE ou bouchon), préférences.
import AsyncStorage from '@react-native-async-storage/async-storage'
import { createContext, ReactNode, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react'
import { creerClientBouchon } from '../api/bouchon'
import type { ClientApi } from '../api/client'
import { messageErreur } from '../api/erreurs'
import { creerClientHttp } from '../api/http'
import type { ProfilEtudiant } from '../api/types'
import { useAuthBouchon, useAuthKeycloak, type Authentification } from '../auth/authentification'
import { creerCache, type Cache, type Stockage } from '../cache/cache'
import { CLE_ECONOMIE, parametresReseau, type ParametresReseau } from '../cache/economie'
import { lireConfiguration, type Configuration } from '../config'

export type Session = {
  connecte: boolean
  profil: ProfilEtudiant | null
  /** RG-01 : statut « Étudiant inscrit » (paiement d'inscription confirmé). */
  inscrit: boolean
  chargement: boolean
  erreur: string | null
  connexion: () => Promise<void>
  deconnexion: () => Promise<void>
  /** Relit le profil ; après l'inscription, rafraîchit aussi le jeton pour obtenir le rôle ETUDIANT_INSCRIT. */
  actualiser: (options?: { jeton?: boolean }) => Promise<void>
}

export type Preferences = {
  economieDonnees: boolean
  definirEconomieDonnees: (actif: boolean) => void
  reseau: ParametresReseau
}

export type Services = { api: ClientApi; session: Session; preferences: Preferences; cache: Cache; bouchons: boolean }

const ServicesContexte = createContext<Services | null>(null)

export function useServices(): Services {
  const services = useContext(ServicesContexte)
  if (!services) throw new Error('FournisseurServices manquant')
  return services
}
export const useApi = () => useServices().api
export const useSession = () => useServices().session
export const usePreferences = () => useServices().preferences

type PropsNoyau = {
  auth: Authentification
  stockage: Stockage
  config: Configuration
  /** Client imposé (tests) ; sinon bouchon ou HTTP selon la configuration. */
  api?: ClientApi
  children: ReactNode
}

export function FournisseurServicesAvec({ auth, stockage, config, api: apiImpose, children }: PropsNoyau) {
  const [economieDonnees, setEconomie] = useState(false)
  const economieRef = useRef(economieDonnees)
  economieRef.current = economieDonnees
  const authRef = useRef(auth)
  authRef.current = auth

  const cache = useMemo(() => creerCache(stockage), [stockage])
  const api = useMemo<ClientApi>(
    () =>
      apiImpose ??
      (config.bouchons
        ? creerClientBouchon()
        : creerClientHttp({
            baseUrl: config.apiUrl,
            obtenirJeton: () => authRef.current.obtenirJeton(),
            cache,
            dureeCacheCatalogueMs: () => parametresReseau(economieRef.current).dureeCacheCatalogueMs,
          })),
    [apiImpose, config, cache],
  )

  useEffect(() => {
    stockage
      .getItem(CLE_ECONOMIE)
      .then((valeur) => setEconomie(valeur === 'true'))
      .catch(() => undefined)
  }, [stockage])

  const definirEconomieDonnees = useCallback(
    (actif: boolean) => {
      setEconomie(actif)
      stockage.setItem(CLE_ECONOMIE, String(actif)).catch(() => undefined)
    },
    [stockage],
  )

  const [profil, setProfil] = useState<ProfilEtudiant | null>(null)
  const [chargement, setChargement] = useState(false)
  const [erreur, setErreur] = useState<string | null>(null)

  const chargerProfil = useCallback(async () => {
    setChargement(true)
    setErreur(null)
    try {
      setProfil(await api.lireProfil())
    } catch (e) {
      setErreur(messageErreur(e))
    } finally {
      setChargement(false)
    }
  }, [api])

  useEffect(() => {
    if (auth.connecte) chargerProfil()
    else setProfil(null)
  }, [auth.connecte, chargerProfil])

  const session = useMemo<Session>(
    () => ({
      connecte: auth.connecte,
      profil,
      inscrit: profil?.statutInscription === 'INSCRIT',
      chargement,
      erreur,
      connexion: async () => {
        setErreur(null)
        try {
          await authRef.current.connexion()
        } catch (e) {
          setErreur(messageErreur(e))
        }
      },
      deconnexion: async () => {
        await authRef.current.deconnexion()
        await cache.vider()
        setProfil(null)
      },
      actualiser: async (options) => {
        if (options?.jeton) await authRef.current.rafraichir()
        await chargerProfil()
      },
    }),
    [auth.connecte, profil, chargement, erreur, cache, chargerProfil],
  )

  const services = useMemo<Services>(
    () => ({
      api,
      session,
      cache,
      bouchons: config.bouchons,
      preferences: { economieDonnees, definirEconomieDonnees, reseau: parametresReseau(economieDonnees) },
    }),
    [api, session, cache, config.bouchons, economieDonnees, definirEconomieDonnees],
  )

  return <ServicesContexte.Provider value={services}>{children}</ServicesContexte.Provider>
}

function AvecKeycloak({ config, children }: { config: Configuration; children: ReactNode }) {
  const auth = useAuthKeycloak(config)
  return (
    <FournisseurServicesAvec auth={auth} stockage={AsyncStorage} config={config}>
      {children}
    </FournisseurServicesAvec>
  )
}

function AvecBouchon({ config, children }: { config: Configuration; children: ReactNode }) {
  const auth = useAuthBouchon()
  return (
    <FournisseurServicesAvec auth={auth} stockage={AsyncStorage} config={config}>
      {children}
    </FournisseurServicesAvec>
  )
}

export function FournisseurServices({ children }: { children: ReactNode }) {
  const config = useMemo(() => lireConfiguration(), [])
  return config.bouchons ? <AvecBouchon config={config}>{children}</AvecBouchon> : <AvecKeycloak config={config}>{children}</AvecKeycloak>
}
