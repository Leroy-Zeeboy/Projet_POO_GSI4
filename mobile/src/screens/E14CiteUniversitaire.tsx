// E14 — Cité universitaire (EF-49 à EF-51, EF-53, RG-14), contrat cite-service :
// session et critères publiés, candidature (matricule, niveau, critères), pièces justificatives, dépôt,
// statut et rang indicatif non contractuel, acceptation de la chambre attribuée ou désistement.
import { useState } from 'react'
import { Text, View } from 'react-native'
import { ErreurApi, messageErreur } from '../api/erreurs'
import type { Candidature, NiveauEtude, PhotoLocale, SessionCite, SituationSociale } from '../api/types'
import Bouton from '../components/Bouton'
import ChampTexte from '../components/ChampTexte'
import ChoixOptions from '../components/ChoixOptions'
import Ecran, { Titre } from '../components/Ecran'
import { Chargement, Erreur, Vide } from '../components/EtatsEcran'
import ExigeAcces from '../components/ExigeAcces'
import MessageRetour, { type Retour } from '../components/MessageRetour'
import PastilleStatut from '../components/PastilleStatut'
import TeleversementPhoto from '../components/TeleversementPhoto'
import { useDonneesEcran } from '../hooks/useDonneesEcran'
import { useNav } from '../navigation/types'
import { useApi } from '../services/Services'
import { useCouleurs } from '../theme'
import { formaterFcfa } from '../utils/argent'
import { formaterDateHeure } from '../utils/dates'
import { LIBELLES_NIVEAU, LIBELLES_SITUATION, PASTILLE_CANDIDATURE } from '../utils/libelles'

const PIECES_MAX = 5

/** Session à afficher : l'ouverte d'abord, sinon la plus récente (la liste arrive de la plus récente à la plus ancienne). */
export function sessionCourante(sessions: SessionCite[]): SessionCite | undefined {
  return sessions.find((s) => s.etat === 'OUVERTE') ?? sessions[0]
}

function CriteresPublies({ session }: { session: SessionCite }) {
  const c = useCouleurs()
  const k = session.criteres
  const lignes = [
    `Inscription active${k?.poidsInscriptionActive !== undefined ? ` (poids ${k.poidsInscriptionActive})` : ''}`,
    `Éloignement du domicile${k?.poidsEloignement !== undefined ? ` (poids ${k.poidsEloignement})` : ''}${k?.plafondEloignementKm ? `, plafonné à ${k.plafondEloignementKm} km` : ''}`,
    `Situation sociale${k?.poidsSituationSociale !== undefined ? ` (poids ${k.poidsSituationSociale})` : ''}`,
  ]
  return (
    <View style={{ gap: 2 }}>
      <Text style={{ color: c.texte, fontWeight: '600' }}>Critères publiés{k?.publiesLe ? ` le ${formaterDateHeure(k.publiesLe)}` : ''}</Text>
      {lignes.map((l) => (
        <Text key={l} style={{ color: c.texte }}>
          • {l}
        </Text>
      ))}
    </View>
  )
}

function Creation({ session, onCreee }: { session: SessionCite; onCreee: (c: Candidature) => void }) {
  const api = useApi()
  const [matricule, setMatricule] = useState('')
  const [niveau, setNiveau] = useState<NiveauEtude | undefined>()
  const [eloignement, setEloignement] = useState('')
  const [situation, setSituation] = useState<SituationSociale | undefined>()
  const [erreurs, setErreurs] = useState<{ matricule?: string; niveau?: string; eloignement?: string; situation?: string }>({})
  const [retour, setRetour] = useState<Retour | null>(null)
  const [occupe, setOccupe] = useState(false)

  async function creer() {
    const km = Number(eloignement)
    const nouvelles = {
      matricule: matricule.trim() && matricule.trim().length <= 30 ? undefined : 'Indiquez votre matricule.',
      niveau: niveau ? undefined : 'Choisissez votre niveau d’étude.',
      eloignement: eloignement !== '' && km <= 5000 ? undefined : 'Distance en km entre 0 et 5 000.',
      situation: situation ? undefined : 'Choisissez votre situation.',
    }
    setErreurs(nouvelles)
    if (Object.values(nouvelles).some(Boolean) || !niveau || !situation) return
    setOccupe(true)
    setRetour(null)
    try {
      // L'étudiant qui voit cet écran est inscrit (RG-01) : inscription active.
      onCreee(await api.creerCandidature(session.id, { matricule: matricule.trim(), niveau, inscriptionActive: true, eloignementKm: km, situationSociale: situation }))
    } catch (e) {
      if (e instanceof ErreurApi && e.details.champs?.matricule) setErreurs({ matricule: e.details.champs.matricule })
      else setRetour({ type: 'erreur', message: messageErreur(e) })
    } finally {
      setOccupe(false)
    }
  }

  return (
    <View style={{ gap: 12 }}>
      <Titre>Ma candidature</Titre>
      <ChampTexte etiquette="Matricule" obligatoire valeur={matricule} onChange={setMatricule} erreur={erreurs.matricule} longueurMax={30} />
      <ChoixOptions
        etiquette="Niveau d’étude"
        valeur={niveau}
        onChange={setNiveau}
        options={(Object.keys(LIBELLES_NIVEAU) as NiveauEtude[]).map((n) => ({ valeur: n, libelle: LIBELLES_NIVEAU[n] }))}
      />
      {erreurs.niveau ? <Text style={{ color: '#8A1C1C' }}>{erreurs.niveau}</Text> : null}
      <ChampTexte
        etiquette="Éloignement du domicile familial (km)"
        obligatoire
        valeur={eloignement}
        onChange={(v) => setEloignement(v.replace(/\D/g, ''))}
        erreur={erreurs.eloignement}
        clavier="number-pad"
      />
      <ChoixOptions
        etiquette="Situation sociale"
        valeur={situation}
        onChange={setSituation}
        options={(Object.keys(LIBELLES_SITUATION) as SituationSociale[]).map((x) => ({ valeur: x, libelle: LIBELLES_SITUATION[x] }))}
      />
      {erreurs.situation ? <Text style={{ color: '#8A1C1C' }}>{erreurs.situation}</Text> : null}
      <MessageRetour retour={retour} />
      <Bouton libelle="Créer ma candidature" onPress={creer} occupe={occupe} />
    </View>
  )
}

function Completer({ candidature, onMaj }: { candidature: Candidature; onMaj: (c: Candidature) => void }) {
  const api = useApi()
  const c = useCouleurs()
  const [pieces, setPieces] = useState<PhotoLocale[]>([])
  const [retour, setRetour] = useState<Retour | null>(null)
  const [occupe, setOccupe] = useState(false)

  async function deposer() {
    if (candidature.nombrePieces + pieces.length === 0) return setRetour({ type: 'erreur', message: 'Ajoutez au moins une pièce justificative.' })
    setOccupe(true)
    setRetour(null)
    try {
      let courante = candidature
      for (const piece of pieces) courante = await api.ajouterPieceCandidature(candidature.id, piece)
      setPieces([])
      onMaj(await api.deposerCandidature(courante.id))
    } catch (e) {
      setRetour({ type: 'erreur', message: messageErreur(e) })
    } finally {
      setOccupe(false)
    }
  }

  return (
    <View style={{ gap: 12 }}>
      <Titre>Ma candidature</Titre>
      <PastilleStatut pastille={PASTILLE_CANDIDATURE.A_COMPLETER} />
      <Text style={{ color: c.texte }}>
        Matricule {candidature.matricule} · {LIBELLES_NIVEAU[candidature.niveau]} · {candidature.nombrePieces} pièce(s) déjà envoyée(s)
      </Text>
      <TeleversementPhoto etiquette="Pièces justificatives" photos={pieces} onChange={setPieces} maximum={PIECES_MAX} />
      <MessageRetour retour={retour} />
      <Bouton libelle="Déposer ma candidature" onPress={deposer} occupe={occupe} />
    </View>
  )
}

function Suivi({ candidature, onMaj }: { candidature: Candidature; onMaj: (c: Candidature) => void }) {
  const api = useApi()
  const c = useCouleurs()
  const [retour, setRetour] = useState<Retour | null>(null)
  const [occupe, setOccupe] = useState(false)

  async function agir(action: 'accepter' | 'desister') {
    setOccupe(true)
    setRetour(null)
    try {
      onMaj(action === 'accepter' ? await api.accepterChambre(candidature.id) : await api.desisterCandidature(candidature.id))
      setRetour({ type: 'succes', message: action === 'accepter' ? 'Chambre acceptée.' : 'Désistement enregistré.' })
    } catch (e) {
      setRetour({ type: 'erreur', message: messageErreur(e) })
    } finally {
      setOccupe(false)
    }
  }

  return (
    <View style={{ gap: 8 }}>
      <Titre>Ma candidature</Titre>
      <PastilleStatut pastille={PASTILLE_CANDIDATURE[candidature.etat]} />
      <Text style={{ color: c.texte }}>
        Matricule {candidature.matricule} · {LIBELLES_NIVEAU[candidature.niveau]} · {candidature.nombrePieces} pièce(s)
      </Text>
      {candidature.deposeeLe ? <Text style={{ color: c.texte }}>Déposée le {formaterDateHeure(candidature.deposeeLe)}</Text> : null}
      {candidature.rangIndicatif && candidature.nombreCandidats ? (
        <Text style={{ color: c.texte }}>
          Rang indicatif : {candidature.rangIndicatif} sur {candidature.nombreCandidats} candidats. Ce rang n’est pas contractuel.
        </Text>
      ) : null}
      {candidature.etat === 'REJETEE' && candidature.motifRejet ? <Text style={{ color: c.texte }}>Motif : {candidature.motifRejet}</Text> : null}
      {candidature.etat === 'ATTRIBUEE' ? (
        <>
          {candidature.chambre ? <Text style={{ color: c.texte, fontWeight: '700' }}>Chambre attribuée : {candidature.chambre}</Text> : null}
          {candidature.accepteeLe ? (
            <Text style={{ color: c.texte }}>Acceptée le {formaterDateHeure(candidature.accepteeLe)}</Text>
          ) : (
            <>
              {candidature.dateLimiteAcceptation ? (
                <Text style={{ color: c.texte }}>À accepter avant le {formaterDateHeure(candidature.dateLimiteAcceptation)}</Text>
              ) : null}
              <Bouton libelle="Accepter la chambre" onPress={() => agir('accepter')} occupe={occupe} />
            </>
          )}
        </>
      ) : null}
      {candidature.etat === 'ATTRIBUEE' || candidature.etat === 'LISTE_ATTENTE' || candidature.etat === 'EN_ETUDE' || candidature.etat === 'DEPOSEE' ? (
        <Bouton libelle="Me désister" variante="secondaire" onPress={() => agir('desister')} desactive={occupe} />
      ) : null}
      <MessageRetour retour={retour} />
    </View>
  )
}

function Contenu() {
  const api = useApi()
  const c = useCouleurs()
  const donnees = useDonneesEcran(async () => {
    const session = sessionCourante(await api.listerSessionsCite())
    const candidature = session ? (await api.listerMesCandidatures()).find((x) => x.sessionId === session.id) : undefined
    return { session, candidature }
  }, [api])

  if (donnees.etat === 'chargement') return <Chargement />
  if (donnees.etat === 'erreur') return <Erreur message={donnees.erreur} onReessayer={donnees.recharger} />
  const { session, candidature } = donnees.donnees
  if (!session) return <Vide titre="Aucune session de candidatures." conseil="Vous serez averti à l’ouverture de la prochaine session." />
  const maj = (nouvelle: Candidature) => donnees.modifier({ session, candidature: nouvelle })

  return (
    <View style={{ gap: 12 }}>
      <Text style={{ color: c.texte, fontWeight: '700' }}>{session.residence}</Text>
      <Text style={{ color: c.texte }}>
        Année {session.anneeAcademique} · {session.chambresDisponibles} chambres disponibles
        {session.cautionFcfa ? ` · caution ${formaterFcfa(session.cautionFcfa)}` : ''}
      </Text>
      <CriteresPublies session={session} />
      {!candidature ? (
        session.etat === 'OUVERTE' ? (
          <Creation session={session} onCreee={maj} />
        ) : (
          <Text style={{ color: c.texte }}>La session n’est pas ouverte aux candidatures.</Text>
        )
      ) : candidature.etat === 'A_COMPLETER' ? (
        <Completer candidature={candidature} onMaj={maj} />
      ) : (
        <Suivi candidature={candidature} onMaj={maj} />
      )}
    </View>
  )
}

export default function E14CiteUniversitaire() {
  const nav = useNav()
  return (
    <Ecran titre="Cité universitaire">
      <ExigeAcces niveau="inscrit" onInscrire={() => nav.navigate('E02')}>
        <Contenu />
      </ExigeAcces>
    </Ecran>
  )
}
