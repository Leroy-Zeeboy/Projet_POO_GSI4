import { NavigationContainer } from '@react-navigation/native'
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs'
import { createNativeStackNavigator } from '@react-navigation/native-stack'
import { StatusBar } from 'expo-status-bar'
import { Pressable, ScrollView, Text } from 'react-native'
import { couleurs, zoneTactileMin } from './src/theme'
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
import E15Favoris from './src/screens/E15Favoris'
import E16ProfilNotifications from './src/screens/E16ProfilNotifications'

const Onglets = createBottomTabNavigator()
const Pile = createNativeStackNavigator()

/** Onglet « Plus » : bail, incidents, cité, favoris, profil… (documentation/interfaces.md, section 2). */
function Plus({ navigation }: { navigation: { navigate: (ecran: string) => void } }) {
  const ecrans = ['E02', 'E03', 'E04', 'E05', 'E06', 'E08', 'E10', 'E12', 'E13', 'E14', 'E15', 'E16']
  return (
    <ScrollView contentContainerStyle={{ padding: 16, gap: 8 }}>
      {ecrans.map((id) => (
        <Pressable key={id} onPress={() => navigation.navigate(id)} style={{ minHeight: zoneTactileMin, justifyContent: 'center' }}>
          <Text style={{ color: couleurs.vert, fontWeight: '600' }}>{id}</Text>
        </Pressable>
      ))}
    </ScrollView>
  )
}

function OngletsPrincipaux() {
  return (
    <Onglets.Navigator screenOptions={{ tabBarActiveTintColor: couleurs.vert }}>
      <Onglets.Screen name="Catalogue" component={E01Catalogue} />
      <Onglets.Screen name="Visites" component={E07MesVisites} />
      <Onglets.Screen name="Dossier" component={E09MonDossier} />
      <Onglets.Screen name="Paiements" component={E11PaiementsQuittances} />
      <Onglets.Screen name="Plus" component={Plus} />
    </Onglets.Navigator>
  )
}

export default function App() {
  return (
    <NavigationContainer>
      <StatusBar style="auto" />
      <Pile.Navigator>
        <Pile.Screen name="Accueil" component={OngletsPrincipaux} options={{ headerShown: false }} />
        <Pile.Screen name="E02" component={E02Inscription} options={{ title: 'Inscription' }} />
        <Pile.Screen name="E03" component={E03FicheLogement} options={{ title: 'FicheLogement' }} />
        <Pile.Screen name="E04" component={E04Paiement} options={{ title: 'Paiement' }} />
        <Pile.Screen name="E05" component={E05MesPaiements} options={{ title: 'MesPaiements' }} />
        <Pile.Screen name="E06" component={E06DemandeVisite} options={{ title: 'DemandeVisite' }} />
        <Pile.Screen name="E08" component={E08DepotDossier} options={{ title: 'DepotDossier' }} />
        <Pile.Screen name="E10" component={E10MonBail} options={{ title: 'MonBail' }} />
        <Pile.Screen name="E12" component={E12Incidents} options={{ title: 'Incidents' }} />
        <Pile.Screen name="E13" component={E13SignalerIncident} options={{ title: 'SignalerIncident' }} />
        <Pile.Screen name="E14" component={E14CiteUniversitaire} options={{ title: 'CiteUniversitaire' }} />
        <Pile.Screen name="E15" component={E15Favoris} options={{ title: 'Favoris' }} />
        <Pile.Screen name="E16" component={E16ProfilNotifications} options={{ title: 'ProfilNotifications' }} />
      </Pile.Navigator>
    </NavigationContainer>
  )
}
