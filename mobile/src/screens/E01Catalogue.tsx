// E01 — Catalogue (EF-01, EF-17 à EF-20). Spécification : documentation/interfaces.md, section 3.1.
// Visiteur : champs publics seulement et bandeau d'inscription. Inscrit : cœur des favoris.
import { useCallback, useEffect, useRef, useState } from 'react'
import { FlatList, Text, View } from 'react-native'
import type { CartePublique, Conseil, TypeLogement } from '../api/types'
import { messageErreur } from '../api/erreurs'
import BandeauVerrouillage from '../components/BandeauVerrouillage'
import Bouton from '../components/Bouton'
import CarteLogement from '../components/CarteLogement'
import ChampTexte from '../components/ChampTexte'
import ChoixOptions from '../components/ChoixOptions'
import { EnTeteStatut, Titre } from '../components/Ecran'
import { Chargement, Erreur, Vide } from '../components/EtatsEcran'
import MessageRetour, { type Retour } from '../components/MessageRetour'
import { useDonnees } from '../hooks/useDonnees'
import { useNav } from '../navigation/types'
import { useApi, usePreferences, useSession } from '../services/Services'
import { useCouleurs } from '../theme'
import { formaterFcfa } from '../utils/argent'
import { CONSEILS, LIBELLES_TYPE, compteurLogements, libelleBudget, libelleCampus } from '../utils/libelles'

/** EF-24 : comparaison de 2 à 3 logements, sur les seuls champs publics (EF-01). */
const MAX_COMPARAISON = 3

type Etat = 'chargement' | 'erreur' | 'pret'

export default function E01Catalogue() {
  const nav = useNav()
  const api = useApi()
  const session = useSession()
  const { reseau } = usePreferences()
  const c = useCouleurs()
  const inscrit = session.inscrit

  const [campus, setCampus] = useState<string | undefined>(session.profil?.campus ?? undefined)
  const [type, setType] = useState<TypeLogement | undefined>()
  const [budget, setBudget] = useState('')
  const [budgetApplique, setBudgetApplique] = useState<number | undefined>()
  const [annuel, setAnnuel] = useState(false)
  const [elements, setElements] = useState<CartePublique[]>([])
  const [total, setTotal] = useState(0)
  const [conseils, setConseils] = useState<Conseil[]>([])
  const [page, setPage] = useState(0)
  const [etat, setEtat] = useState<Etat>('chargement')
  const [erreur, setErreur] = useState('')
  const [suiteEnCours, setSuiteEnCours] = useState(false)
  const [favoris, setFavoris] = useState<Set<string>>(new Set())
  const [aComparer, setAComparer] = useState<string[]>([])
  const [comparaisonVisible, setComparaisonVisible] = useState(false)
  const [retourAlerte, setRetourAlerte] = useState<Retour | null>(null)
  const generation = useRef(0)

  const campusDisponibles = useDonnees(() => api.listerCampus(), [api])

  // Le budget est appliqué après une courte pause de saisie, pour économiser les requêtes en 3G.
  useEffect(() => {
    const minuteur = setTimeout(() => setBudgetApplique(budget ? Number(budget) : undefined), 500)
    return () => clearTimeout(minuteur)
  }, [budget])

  const charger = useCallback(
    async (numeroPage: number) => {
      const courant = numeroPage === 0 ? ++generation.current : generation.current
      if (numeroPage === 0) setEtat('chargement')
      else setSuiteEnCours(true)
      const filtres = { campus, type, budgetMax: budgetApplique, periode: annuel ? ('ANNEE' as const) : ('MOIS' as const), page: numeroPage, taille: reseau.tailleDePage }
      try {
        const resultat = inscrit ? await api.rechercherInscrit(filtres) : await api.rechercherCatalogue(filtres)
        if (courant !== generation.current) return
        setElements((avant) => (numeroPage === 0 ? resultat.elements : [...avant, ...resultat.elements]))
        setTotal(resultat.total)
        setConseils(resultat.conseils)
        setPage(numeroPage)
        setEtat('pret')
      } catch (e) {
        if (courant !== generation.current) return
        setErreur(messageErreur(e))
        if (numeroPage === 0) setEtat('erreur')
      } finally {
        setSuiteEnCours(false)
      }
    },
    [api, campus, type, budgetApplique, annuel, inscrit, reseau.tailleDePage],
  )

  useEffect(() => {
    charger(0)
  }, [charger])

  useEffect(() => {
    if (!inscrit) return setFavoris(new Set())
    api
      .listerFavoris()
      .then((liste) => setFavoris(new Set(liste.map((f) => f.id))))
      .catch(() => undefined)
  }, [api, inscrit])

  async function basculerFavori(id: string) {
    const avant = new Set(favoris)
    const apres = new Set(favoris)
    const retirer = apres.has(id)
    if (retirer) apres.delete(id)
    else apres.add(id)
    setFavoris(apres)
    try {
      await (retirer ? api.retirerFavori(id) : api.ajouterFavori(id))
    } catch {
      setFavoris(avant)
    }
  }

  function basculerComparaison(id: string) {
    setAComparer((liste) => (liste.includes(id) ? liste.filter((x) => x !== id) : liste.length < MAX_COMPARAISON ? [...liste, id] : liste))
  }

  // EF-24 : alerte créée à partir des filtres courants ; le budget annuel est ramené au mois.
  async function creerAlerte() {
    const budgetSaisi = budget ? Number(budget) : undefined
    const loyerMax = budgetSaisi ? (annuel ? Math.floor(budgetSaisi / 12) : budgetSaisi) : undefined
    if (!campus && !type && !loyerMax) {
      setRetourAlerte({ type: 'erreur', message: 'Choisissez au moins un campus, un type ou un budget pour créer une alerte.' })
      return
    }
    try {
      await api.creerAlerte({ campus, type, loyerMaxFcfa: loyerMax })
      setRetourAlerte({ type: 'succes', message: 'Alerte créée : vous serez prévenu des nouvelles annonces correspondantes.' })
    } catch (e) {
      setRetourAlerte({ type: 'erreur', message: messageErreur(e) })
    }
  }

  const comparees = aComparer.map((id) => elements.find((e) => e.logementId === id)).filter((e): e is CartePublique => !!e)
  const lignesComparaison: [string, (l: CartePublique) => string][] = [
    ['Campus', (l) => libelleCampus(l.campus)],
    ['Type', (l) => LIBELLES_TYPE[l.type]],
    ['Distance', (l) => `${l.distanceMinutes} min`],
    ['Loyer mensuel', (l) => formaterFcfa(l.loyerMensuelFcfa)],
    ['Loyer annuel', (l) => formaterFcfa(l.loyerAnnuelFcfa)],
    ['Vérifié', (l) => (l.verifie ? 'Oui' : 'Non')],
    ['Visite', (l) => (l.visiteDisponible ? 'Disponible' : 'Non')],
    ['Places restantes', (l) => String(l.placesRestantes)],
  ]

  function effacerComparaison() {
    setAComparer([])
    setComparaisonVisible(false)
  }

  const entete = (
    <View style={{ gap: 12, paddingBottom: 12 }}>
      <EnTeteStatut />
      <Titre>Logements étudiants</Titre>
      {!inscrit ? <BandeauVerrouillage onInscrire={() => nav.navigate('E02')} /> : null}
      <ChoixOptions
        etiquette="Campus"
        defilant
        facultatif
        valeur={campus}
        onChange={setCampus}
        options={(campusDisponibles.donnees ?? []).map((x) => ({ valeur: x.code, libelle: libelleCampus(x.code) }))}
      />
      <ChoixOptions
        etiquette="Type de logement"
        defilant
        facultatif
        valeur={type}
        onChange={setType}
        options={(Object.keys(LIBELLES_TYPE) as TypeLogement[]).map((t) => ({ valeur: t, libelle: LIBELLES_TYPE[t] }))}
      />
      <ChoixOptions
        etiquette="Afficher les loyers"
        valeur={annuel ? 'ANNEE' : 'MOIS'}
        onChange={(v) => setAnnuel(v === 'ANNEE')}
        options={[
          { valeur: 'MOIS', libelle: 'Mensuel' },
          { valeur: 'ANNEE', libelle: 'Annuel' },
        ]}
      />
      <ChampTexte etiquette={libelleBudget(annuel)} valeur={budget} onChange={(v) => setBudget(v.replace(/\D/g, ''))} clavier="number-pad" />
      {session.connecte ? <Bouton libelle="Créer une alerte avec ces filtres" variante="secondaire" onPress={creerAlerte} /> : null}
      <MessageRetour retour={retourAlerte} />
      {comparees.length >= 2 ? <Bouton libelle={`Voir la comparaison (${comparees.length})`} onPress={() => setComparaisonVisible((v) => !v)} /> : null}
      {comparaisonVisible && comparees.length >= 2 ? (
        <View style={{ gap: 6, padding: 12, borderRadius: 12, backgroundColor: c.surface }}>
          <Text accessibilityRole="header" style={{ color: c.texte, fontSize: 17, fontWeight: '700' }}>
            Comparaison
          </Text>
          {comparees.map((l) => (
            <View key={l.logementId} style={{ gap: 2, paddingVertical: 6 }}>
              <Text style={{ color: c.texte, fontWeight: '700' }}>{l.titre}</Text>
              {lignesComparaison.map(([libelle, valeur]) => (
                <Text key={libelle} style={{ color: c.texte }}>
                  {libelle} : {valeur(l)}
                </Text>
              ))}
            </View>
          ))}
          <Bouton libelle="Effacer la comparaison" variante="secondaire" onPress={effacerComparaison} />
        </View>
      ) : null}
      {etat === 'pret' ? (
        <Text accessibilityLiveRegion="polite" style={{ color: c.texte, fontWeight: '600' }}>
          {compteurLogements(total)}
        </Text>
      ) : null}
    </View>
  )

  return (
    <FlatList
      style={{ flex: 1, backgroundColor: c.fond }}
      contentContainerStyle={{ padding: 16, gap: 12 }}
      data={etat === 'pret' ? elements : []}
      keyExtractor={(item) => item.logementId}
      ListHeaderComponent={entete}
      keyboardShouldPersistTaps="handled"
      renderItem={({ item }) => (
        <View style={{ gap: 6 }}>
          <CarteLogement
            titre={item.titre}
            type={LIBELLES_TYPE[item.type]}
            distanceMinutes={item.distanceMinutes}
            loyerMensuelFcfa={item.loyerMensuelFcfa}
            verifie={item.verifie}
            annuel={annuel}
            visiteDisponible={item.visiteDisponible}
            placesRestantes={item.placesRestantes}
            favori={inscrit ? favoris.has(item.logementId) : undefined}
            onBasculerFavori={() => basculerFavori(item.logementId)}
            onOuvrir={() => nav.navigate('E03', { logementId: item.logementId })}
          />
          <Bouton
            libelle={aComparer.includes(item.logementId) ? 'Retirer de la comparaison' : 'Comparer'}
            variante="secondaire"
            desactive={!aComparer.includes(item.logementId) && aComparer.length >= MAX_COMPARAISON}
            onPress={() => basculerComparaison(item.logementId)}
          />
        </View>
      )}
      ListEmptyComponent={
        etat === 'chargement' ? (
          <Chargement />
        ) : etat === 'erreur' ? (
          <Erreur message={erreur} onReessayer={() => charger(0)} />
        ) : (
          <Vide titre="Aucun logement ne correspond." conseil={(conseils.length ? conseils : (['AUGMENTER_BUDGET', 'CHANGER_TYPE'] as Conseil[])).map((x) => CONSEILS[x]).join(' ')} />
        )
      }
      ListFooterComponent={suiteEnCours ? <Chargement message="Chargement de la suite…" /> : null}
      onEndReachedThreshold={0.4}
      onEndReached={() => {
        if (etat === 'pret' && !suiteEnCours && elements.length < total) charger(page + 1)
      }}
    />
  )
}
