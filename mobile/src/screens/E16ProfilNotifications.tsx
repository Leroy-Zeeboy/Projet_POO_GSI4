// E16 — Profil et notifications (EF-07, EF-24, EF-62, EF-63) : informations du compte, préférences de logement,
// mode économie de données, préférences de notification par type d'événement, centre de notifications.
import { useEffect, useState } from 'react'
import { Pressable, Switch, Text, View } from 'react-native'
import { messageErreur } from '../api/erreurs'
import type { Alerte, Canal, CodeCampus, Notification, TypeLogement, TypeNotification } from '../api/types'
import { basculerCanal, canauxActifs, CANAUX } from '../utils/preferences'
import Bouton from '../components/Bouton'
import ChampTexte from '../components/ChampTexte'
import ChoixOptions from '../components/ChoixOptions'
import Ecran, { Titre } from '../components/Ecran'
import { Chargement, Erreur, Vide } from '../components/EtatsEcran'
import ExigeAcces from '../components/ExigeAcces'
import MessageRetour, { type Retour } from '../components/MessageRetour'
import PastilleStatut from '../components/PastilleStatut'
import { useDonnees } from '../hooks/useDonnees'
import { useDonneesEcran } from '../hooks/useDonneesEcran'
import { useNav } from '../navigation/types'
import { useApi, usePreferences, useServices, useSession } from '../services/Services'
import { rayon, useCouleurs, zoneTactileMin } from '../theme'
import { formaterFcfa } from '../utils/argent'
import { formaterDateHeure } from '../utils/dates'
import { LIBELLES_CAMPUS, LIBELLES_NOTIFICATION, LIBELLES_TYPE, PASTILLE_INSCRIPTION } from '../utils/libelles'

function Interrupteur({ libelle, valeur, onChange }: { libelle: string; valeur: boolean; onChange: (v: boolean) => void }) {
  const c = useCouleurs()
  return (
    <View style={{ flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', minHeight: zoneTactileMin, gap: 8 }}>
      <Text style={{ color: c.texte, flex: 1 }}>{libelle}</Text>
      <Switch accessibilityLabel={libelle} value={valeur} onValueChange={onChange} trackColor={{ true: c.vert }} />
    </View>
  )
}

function Profil() {
  const api = useApi()
  const session = useSession()
  const c = useCouleurs()
  const profil = session.profil!
  const [nom, setNom] = useState(profil.nomComplet)
  const [campus, setCampus] = useState<CodeCampus | undefined>(profil.campus ?? undefined)
  const [type, setType] = useState<TypeLogement | undefined>(profil.typeLogementPrefere ?? undefined)
  const [budget, setBudget] = useState(profil.budgetMaxFcfa ? String(profil.budgetMaxFcfa) : '')
  const [erreurNom, setErreurNom] = useState<string | undefined>()
  const [retour, setRetour] = useState<Retour | null>(null)
  const [occupe, setOccupe] = useState(false)

  async function enregistrer() {
    if (nom.trim().length < 3) return setErreurNom('Indiquez votre nom complet (3 caractères au moins).')
    setErreurNom(undefined)
    setOccupe(true)
    try {
      await api.modifierProfil({ nomComplet: nom.trim(), campus, typeLogementPrefere: type, budgetMaxFcfa: budget ? Number(budget) : undefined })
      await session.actualiser()
      setRetour({ type: 'succes', message: 'Profil enregistré.' })
    } catch (e) {
      setRetour({ type: 'erreur', message: messageErreur(e) })
    } finally {
      setOccupe(false)
    }
  }

  return (
    <View style={{ gap: 12 }}>
      <Titre>Mon compte</Titre>
      <PastilleStatut pastille={PASTILLE_INSCRIPTION[profil.statutInscription]} />
      {profil.recuNumero ? <Text style={{ color: c.texte }}>Reçu d’inscription n° {profil.recuNumero}</Text> : null}
      <ChampTexte etiquette="Nom complet" valeur={nom} onChange={setNom} erreur={erreurNom} longueurMax={150} />
      <ChoixOptions
        etiquette="Campus"
        defilant
        facultatif
        valeur={campus}
        onChange={setCampus}
        options={Object.entries(LIBELLES_CAMPUS).map(([code, libelle]) => ({ valeur: code, libelle }))}
      />
      <ChoixOptions
        etiquette="Type de logement préféré"
        facultatif
        valeur={type}
        onChange={setType}
        options={(Object.keys(LIBELLES_TYPE) as TypeLogement[]).map((t) => ({ valeur: t, libelle: LIBELLES_TYPE[t] }))}
      />
      <ChampTexte etiquette="Budget mensuel maximum (FCFA)" valeur={budget} onChange={(v) => setBudget(v.replace(/\D/g, ''))} clavier="number-pad" />
      <MessageRetour retour={retour} />
      <Bouton libelle="Enregistrer" onPress={enregistrer} occupe={occupe} />
    </View>
  )
}

function PreferencesEnvoi() {
  const api = useApi()
  const prefs = useDonnees(() => api.lirePreferencesNotifications(), [api])
  const [retour, setRetour] = useState<Retour | null>(null)
  if (prefs.etat === 'chargement') return <Chargement />
  if (prefs.etat === 'erreur') return <Erreur message={prefs.erreur} onReessayer={prefs.recharger} />

  async function basculer(type: TypeNotification, canal: Canal, actif: boolean) {
    const avant = prefs.donnees!
    const apres = basculerCanal(avant, type, canal, actif)
    prefs.modifier(apres)
    try {
      await api.modifierPreferencesNotifications(apres)
    } catch (e) {
      prefs.modifier(avant)
      setRetour({ type: 'erreur', message: messageErreur(e) })
    }
  }

  return (
    <View style={{ gap: 4 }}>
      <Titre>Préférences de notification</Titre>
      <MessageRetour retour={retour} />
      {(Object.keys(LIBELLES_NOTIFICATION) as TypeNotification[]).map((type) => {
        const actifs = canauxActifs(prefs.donnees, type)
        return (
          <View key={type}>
            {CANAUX.map(({ canal, libelle }) => (
              <Interrupteur
                key={canal}
                libelle={`${LIBELLES_NOTIFICATION[type]} : ${libelle}`}
                valeur={actifs.includes(canal)}
                onChange={(v) => basculer(type, canal, v)}
              />
            ))}
          </View>
        )
      })}
    </View>
  )
}

/** EF-24 : alertes sur les nouvelles annonces ; créées depuis le catalogue (E01). */
function MesAlertes() {
  const api = useApi()
  const c = useCouleurs()
  const liste = useDonnees(() => api.listerAlertes(), [api])
  const [retour, setRetour] = useState<Retour | null>(null)

  const libelle = (a: Alerte) =>
    [a.campus ? LIBELLES_CAMPUS[a.campus] ?? a.campus : null, a.type ? LIBELLES_TYPE[a.type] : null, a.loyerMaxFcfa ? `jusqu’à ${formaterFcfa(a.loyerMaxFcfa)} / mois` : null]
      .filter(Boolean)
      .join(' · ')

  async function supprimer(a: Alerte) {
    try {
      await api.supprimerAlerte(a.id)
      setRetour({ type: 'succes', message: 'Alerte supprimée.' })
      await liste.recharger()
    } catch (e) {
      setRetour({ type: 'erreur', message: messageErreur(e) })
    }
  }

  return (
    <View style={{ gap: 8 }}>
      <Titre>Mes alertes</Titre>
      <Text style={{ color: c.texte, fontSize: 12 }}>Créez une alerte depuis le catalogue avec vos filtres : vous serez prévenu des nouvelles annonces.</Text>
      {liste.etat === 'chargement' ? <Chargement /> : null}
      {liste.etat === 'erreur' ? <Erreur message={liste.erreur} onReessayer={liste.recharger} /> : null}
      {liste.etat === 'pret' && liste.donnees.length === 0 ? <Vide titre="Aucune alerte." /> : null}
      {liste.etat === 'pret'
        ? liste.donnees.map((a) => (
            <View key={a.id} style={{ flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
              <Text style={{ color: c.texte, flex: 1 }}>{libelle(a)}</Text>
              <Pressable
                onPress={() => supprimer(a)}
                accessibilityRole="button"
                accessibilityLabel={`Supprimer l’alerte ${libelle(a)}`}
                style={{ minHeight: zoneTactileMin, minWidth: zoneTactileMin, justifyContent: 'center' }}
              >
                <Text style={{ color: c.texte, fontWeight: '600' }}>Supprimer</Text>
              </Pressable>
            </View>
          ))
        : null}
      <MessageRetour retour={retour} />
    </View>
  )
}

function CentreNotifications() {
  const api = useApi()
  const c = useCouleurs()
  const liste = useDonneesEcran(() => api.listerNotifications(), [api])
  if (liste.etat === 'chargement') return <Chargement />
  if (liste.etat === 'erreur') return <Erreur message={liste.erreur} onReessayer={liste.recharger} />

  async function toutLire() {
    liste.modifier(liste.donnees!.map((x) => ({ ...x, lue: true })))
    await api.toutMarquerLu().catch(() => undefined)
  }

  async function lire(n: Notification) {
    if (n.lue) return
    liste.modifier(liste.donnees!.map((x) => (x.id === n.id ? { ...x, lue: true } : x)))
    await api.marquerNotificationLue(n.id).catch(() => undefined)
  }

  return (
    <View style={{ gap: 8 }}>
      <Titre>Notifications</Titre>
      {liste.donnees.some((n) => !n.lue) ? <Bouton libelle="Tout marquer comme lu" variante="secondaire" onPress={toutLire} /> : null}
      {liste.donnees.length === 0 ? <Vide titre="Aucune notification." /> : null}
      {liste.donnees.map((n) => (
        <Pressable
          key={n.id}
          onPress={() => lire(n)}
          accessibilityRole="button"
          accessibilityLabel={`${n.lue ? '' : 'Non lue. '}${n.titre}. ${n.message}`}
          style={{ backgroundColor: c.surface, borderRadius: rayon, padding: 12, minHeight: zoneTactileMin, borderLeftWidth: n.lue ? 0 : 4, borderLeftColor: c.accent }}
        >
          <Text style={{ color: c.texte, fontWeight: n.lue ? '400' : '700' }}>{n.titre}</Text>
          <Text style={{ color: c.texte }}>{n.message}</Text>
          <Text style={{ color: c.texte, fontSize: 12, opacity: 0.75 }}>{formaterDateHeure(n.date)}</Text>
        </Pressable>
      ))}
    </View>
  )
}

export default function E16ProfilNotifications() {
  const session = useSession()
  const { bouchons } = useServices()
  const { economieDonnees, definirEconomieDonnees } = usePreferences()
  const nav = useNav()
  const c = useCouleurs()
  const [sortie, setSortie] = useState(false)
  useEffect(() => {
    if (sortie && !session.connecte) nav.navigate('Accueil', { screen: 'Catalogue' })
  }, [sortie, session.connecte, nav])

  return (
    <Ecran titre="Profil et notifications">
      <Titre>Données mobiles</Titre>
      <Interrupteur libelle="Mode économie de données" valeur={economieDonnees} onChange={definirEconomieDonnees} />
      <Text style={{ color: c.texte, fontSize: 12 }}>Moins de résultats par page, photos chargées à la demande, images envoyées plus légères.</Text>
      {bouchons ? <Text style={{ color: c.texte, fontSize: 12 }}>Mode démonstration : données simulées, sans serveur.</Text> : null}
      <ExigeAcces niveau="connecte">
        <View style={{ gap: 16 }}>
          <Profil />
          <CentreNotifications />
          <MesAlertes />
          <PreferencesEnvoi />
          <Bouton
            libelle="Se déconnecter"
            variante="secondaire"
            onPress={async () => {
              await session.deconnexion()
              setSortie(true)
            }}
          />
        </View>
      </ExigeAcces>
    </Ecran>
  )
}
