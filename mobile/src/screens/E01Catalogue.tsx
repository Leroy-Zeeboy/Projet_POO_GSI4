// E01 — Catalogue (EF-01, EF-17 à EF-20). Spécification : documentation/interfaces.md, section 3.1.
// Visiteur : champs publics seulement et bandeau d'inscription. Inscrit : cœur des favoris.
import { useCallback, useEffect, useRef, useState } from 'react'
import { FlatList, Text, View } from 'react-native'
import type { CartePublique, Conseil, TypeLogement } from '../api/types'
import { messageErreur } from '../api/erreurs'
import BandeauVerrouillage from '../components/BandeauVerrouillage'
import CarteLogement from '../components/CarteLogement'
import ChampTexte from '../components/ChampTexte'
import ChoixOptions from '../components/ChoixOptions'
import { EnTeteStatut, Titre } from '../components/Ecran'
import { Chargement, Erreur, Vide } from '../components/EtatsEcran'
import { useDonnees } from '../hooks/useDonnees'
import { useNav } from '../navigation/types'
import { useApi, usePreferences, useSession } from '../services/Services'
import { useCouleurs } from '../theme'
import { CONSEILS, LIBELLES_TYPE, compteurLogements, libelleBudget, libelleCampus } from '../utils/libelles'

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
