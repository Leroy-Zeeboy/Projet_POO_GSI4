// Application étudiante LogeCampus : écrans E01 à E16, barre d'onglets Catalogue, Visites, Dossier, Paiements, Plus.
import { DarkTheme, DefaultTheme, NavigationContainer, type Theme } from '@react-navigation/native'
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs'
import { createNativeStackNavigator } from '@react-navigation/native-stack'
import { StatusBar } from 'expo-status-bar'
import { Text, useColorScheme } from 'react-native'
import Plus from './src/navigation/Plus'
import type { ParamsOnglets, ParamsPile } from './src/navigation/types'
import { FournisseurServices } from './src/services/Services'
import { choisirCouleurs, zoneTactileMin } from './src/theme'
import E01Catalogue from './src/screens/E01Catalogue'
import E02Inscription from './src/screens/E02Inscription'
import E03FicheLogement from './src/screens/E03FicheLogement'
import E04Paiement from './src/screens/E04Paiement'
import E05MesPaiements from './src/screens/E05MesPaiements'
import E06DemandeVisite from './src/screens/E06DemandeVisite'
import E07MesVisites from './src/screens/E07MesVisites'
import E08DepotDossier from './src/screens/E08DepotDossier'
import E09MonDossier from './src/screens/E09MonDossier'
import E10MonBail from './src/screens/E10MonBail'
import E11PaiementsQuittances from './src/screens/E11PaiementsQuittances'
import E12Incidents from './src/screens/E12Incidents'
import E13SignalerIncident from './src/screens/E13SignalerIncident'
import E14CiteUniversitaire from './src/screens/E14CiteUniversitaire'
import C01CreerCompte from './src/screens/C01CreerCompte'
import E15Favoris from './src/screens/E15Favoris'
import E16ProfilNotifications from './src/screens/E16ProfilNotifications'

const Onglets = createBottomTabNavigator<ParamsOnglets>()
const Pile = createNativeStackNavigator<ParamsPile>()

const ICONES: Record<keyof ParamsOnglets, string> = { Catalogue: '⌂', Visites: '◷', Dossier: '▤', Paiements: '₣', Plus: '⋯' }

function OngletsPrincipaux() {
  const couleurs = choisirCouleurs(useColorScheme())
  return (
    <Onglets.Navigator
      screenOptions={({ route }) => ({
        tabBarActiveTintColor: couleurs.vert,
        tabBarStyle: { minHeight: zoneTactileMin + 12 },
        tabBarIcon: ({ color }) => <Text style={{ color, fontSize: 18 }}>{ICONES[route.name]}</Text>,
      })}
    >
      <Onglets.Screen name="Catalogue" component={E01Catalogue} />
      <Onglets.Screen name="Visites" component={E07MesVisites} options={{ title: 'Mes visites', tabBarLabel: 'Visites' }} />
      <Onglets.Screen name="Dossier" component={E09MonDossier} options={{ title: 'Mon dossier', tabBarLabel: 'Dossier' }} />
      <Onglets.Screen name="Paiements" component={E11PaiementsQuittances} options={{ title: 'Paiements et quittances', tabBarLabel: 'Paiements' }} />
      <Onglets.Screen name="Plus" component={Plus} />
    </Onglets.Navigator>
  )
}

function themeNavigation(sombre: boolean): Theme {
  const base = sombre ? DarkTheme : DefaultTheme
  const c = choisirCouleurs(sombre ? 'dark' : 'light')
  return { ...base, colors: { ...base.colors, primary: c.vert, background: c.fond, card: c.surface, text: c.texte } }
}

export default function App() {
  const sombre = useColorScheme() === 'dark'
  return (
    <FournisseurServices>
      <NavigationContainer theme={themeNavigation(sombre)}>
        <StatusBar style="auto" />
        <Pile.Navigator>
          <Pile.Screen name="Accueil" component={OngletsPrincipaux} options={{ headerShown: false }} />
          <Pile.Screen name="C01" component={C01CreerCompte} options={{ title: 'Créer un compte' }} />
          <Pile.Screen name="E02" component={E02Inscription} options={{ title: 'Inscription' }} />
          <Pile.Screen name="E03" component={E03FicheLogement} options={{ title: 'Fiche du logement' }} />
          <Pile.Screen name="E04" component={E04Paiement} options={{ title: 'Paiement' }} />
          <Pile.Screen name="E05" component={E05MesPaiements} options={{ title: 'Mes paiements' }} />
          <Pile.Screen name="E06" component={E06DemandeVisite} options={{ title: 'Demande de visite' }} />
          <Pile.Screen name="E08" component={E08DepotDossier} options={{ title: 'Dépôt de dossier' }} />
          <Pile.Screen name="E10" component={E10MonBail} options={{ title: 'Mon bail' }} />
          <Pile.Screen name="E12" component={E12Incidents} options={{ title: 'Incidents' }} />
          <Pile.Screen name="E13" component={E13SignalerIncident} options={{ title: 'Signaler un incident' }} />
          <Pile.Screen name="E14" component={E14CiteUniversitaire} options={{ title: 'Cité universitaire' }} />
          <Pile.Screen name="E15" component={E15Favoris} options={{ title: 'Favoris' }} />
          <Pile.Screen name="E16" component={E16ProfilNotifications} options={{ title: 'Profil et notifications' }} />
        </Pile.Navigator>
      </NavigationContainer>
    </FournisseurServices>
  )
}
