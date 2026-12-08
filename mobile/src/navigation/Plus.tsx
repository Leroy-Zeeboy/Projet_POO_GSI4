// Onglet « Plus » : bail, incidents, cité, favoris, profil (documentation/interfaces.md, section 2).
import { Pressable, ScrollView, Text } from 'react-native'
import { EnTeteStatut } from '../components/Ecran'
import { useSession } from '../services/Services'
import { rayon, useCouleurs, zoneTactileMin } from '../theme'
import { useNav, type ParamsPile } from './types'

type Entree = { ecran: Exclude<keyof ParamsPile, 'Accueil' | 'E03' | 'E04' | 'E06' | 'E08'>; libelle: string }

const ENTREES: Entree[] = [
  { ecran: 'E10', libelle: 'Mon bail' },
  { ecran: 'E05', libelle: 'Mes paiements et réservations' },
  { ecran: 'E12', libelle: 'Incidents' },
  { ecran: 'E13', libelle: 'Signaler un incident' },
  { ecran: 'E14', libelle: 'Cité universitaire' },
  { ecran: 'E15', libelle: 'Favoris' },
  { ecran: 'E16', libelle: 'Profil et notifications' },
]

export default function Plus() {
  const nav = useNav()
  const c = useCouleurs()
  const session = useSession()
  const entrees: Entree[] = session.inscrit ? ENTREES : [{ ecran: 'E02', libelle: 'Inscription (500 FCFA)' }, ...ENTREES]
  return (
    <ScrollView style={{ backgroundColor: c.fond }} contentContainerStyle={{ padding: 16, gap: 8 }}>
      <EnTeteStatut />
      {entrees.map(({ ecran, libelle }) => (
        <Pressable
          key={ecran}
          onPress={() => nav.navigate(ecran)}
          accessibilityRole="button"
          style={{ minHeight: zoneTactileMin, justifyContent: 'center', backgroundColor: c.surface, borderRadius: rayon, paddingHorizontal: 16 }}
        >
          <Text style={{ color: c.texte, fontWeight: '600' }}>{libelle}</Text>
        </Pressable>
      ))}
    </ScrollView>
  )
}
