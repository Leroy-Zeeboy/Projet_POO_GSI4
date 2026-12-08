// E09 — Mon dossier (EF-29) : candidatures suivies en trois étapes
// (visite et dossier, validation du bailleur, bail-caution-état des lieux).
import { Text, View } from 'react-native'
import type { Dossier } from '../api/types'
import Bouton from '../components/Bouton'
import Ecran from '../components/Ecran'
import { Chargement, Erreur, Vide } from '../components/EtatsEcran'
import ExigeAcces from '../components/ExigeAcces'
import LigneListe from '../components/LigneListe'
import { useDonneesEcran } from '../hooks/useDonneesEcran'
import { useNav } from '../navigation/types'
import { useApi } from '../services/Services'
import { useCouleurs } from '../theme'
import { formaterDateHeure } from '../utils/dates'
import { etapesDossier, type EtatEtape } from '../utils/dossier'
import { PASTILLE_DOSSIER } from '../utils/libelles'

const SYMBOLES: Record<EtatEtape, string> = { fait: '✓', 'en-cours': '●', 'a-venir': '○', refuse: '✕' }
const ETATS: Record<EtatEtape, string> = { fait: 'terminée', 'en-cours': 'en cours', 'a-venir': 'à venir', refuse: 'refusée' }

function Etapes({ dossier }: { dossier: Dossier }) {
  const c = useCouleurs()
  return (
    <View style={{ gap: 4 }}>
      {etapesDossier(dossier.statut, dossier.etape).map((etape, index) => (
        <Text
          key={etape.titre}
          accessibilityLabel={`Étape ${index + 1}, ${etape.titre} : ${ETATS[etape.etat]}`}
          style={{ color: etape.etat === 'refuse' ? '#8A1C1C' : c.texte, fontWeight: etape.etat === 'en-cours' ? '700' : '400' }}
        >
          {SYMBOLES[etape.etat]} {index + 1}. {etape.titre}
        </Text>
      ))}
    </View>
  )
}

function Liste() {
  const api = useApi()
  const nav = useNav()
  const dossiers = useDonneesEcran(() => api.listerDossiers(), [api])
  if (dossiers.etat === 'chargement') return <Chargement />
  if (dossiers.etat === 'erreur') return <Erreur message={dossiers.erreur} onReessayer={dossiers.recharger} />
  if (dossiers.donnees.length === 0) {
    return (
      <Vide
        titre="Aucune candidature."
        conseil="Après une visite, déposez un dossier depuis la fiche du logement."
        action={{ libelle: 'Voir le catalogue', onPress: () => nav.navigate('Accueil', { screen: 'Catalogue' }) }}
      />
    )
  }
  return (
    <View style={{ gap: 12 }}>
      {dossiers.donnees.map((d) => (
        <LigneListe
          key={d.id}
          titre={d.titreLogement}
          details={[`Déposé le ${formaterDateHeure(d.deposeLe)}`, ...(d.motifDecision ? [`Message du bailleur : ${d.motifDecision}`] : [])]}
          pastille={PASTILLE_DOSSIER[d.statut]}
        >
          <Etapes dossier={d} />
          {d.statut === 'BAIL_PREPARE' ? <Bouton libelle="Voir mon bail" onPress={() => nav.navigate('E10')} /> : null}
        </LigneListe>
      ))}
    </View>
  )
}

export default function E09MonDossier() {
  const nav = useNav()
  return (
    <Ecran titre="Mon dossier">
      <ExigeAcces niveau="inscrit" onInscrire={() => nav.navigate('E02')}>
        <Liste />
      </ExigeAcces>
    </Ecran>
  )
}
