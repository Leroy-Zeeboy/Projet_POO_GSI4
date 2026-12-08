// E03 — Fiche détaillée (EF-08, EF-21, RG-01, RG-02, RG-05, RG-17).
// Verrouillée pour le visiteur (carte publique + bandeau) ; complète pour l'inscrit.
// Sans caution configurée, la réservation en ligne n'est pas proposée. Aucun contact du bailleur.
import { useState } from 'react'
import { Image, ScrollView, Text, View } from 'react-native'
import { messageErreur } from '../api/erreurs'
import type { LogementDetail } from '../api/types'
import AvisLogement from '../components/AvisLogement'
import BandeauVerrouillage from '../components/BandeauVerrouillage'
import Bouton from '../components/Bouton'
import CarteLogement from '../components/CarteLogement'
import CarteMontant from '../components/CarteMontant'
import Ecran from '../components/Ecran'
import { Chargement, Erreur } from '../components/EtatsEcran'
import MessageRetour, { type Retour } from '../components/MessageRetour'
import RappelSansContact from '../components/RappelSansContact'
import { useDonnees } from '../hooks/useDonnees'
import { useNav, useParams } from '../navigation/types'
import { useApi, usePreferences, useSession } from '../services/Services'
import { rayon, useCouleurs } from '../theme'
import { LIBELLES_EQUIPEMENT, LIBELLES_TYPE, libelleCampus } from '../utils/libelles'

function Galerie({ logement }: { logement: LogementDetail }) {
  const { reseau } = usePreferences()
  const c = useCouleurs()
  const [afficher, setAfficher] = useState(reseau.chargerPhotosDetaillees)
  if (logement.photos.length === 0) return <Text style={{ color: c.texte }}>Aucune photo pour le moment.</Text>
  if (!afficher) {
    return (
      <Bouton
        libelle={`Afficher les ${logement.photos.length} photos`}
        variante="secondaire"
        onPress={() => setAfficher(true)}
        accessibilityHint="Mode économie de données : les photos ne sont pas chargées d’office."
      />
    )
  }
  return (
    <ScrollView horizontal contentContainerStyle={{ gap: 8 }} accessibilityLabel="Galerie de photos">
      {logement.photos.map((photo) => (
        <Image
          key={photo.id}
          accessibilityLabel={`Photo ${photo.ordre}`}
          source={{ uri: reseau.chargerPhotosDetaillees ? photo.url : photo.urlVignette ?? photo.url }}
          style={{ width: 240, height: 160, borderRadius: rayon, backgroundColor: c.surface }}
        />
      ))}
    </ScrollView>
  )
}

function FicheComplete({ logementId }: { logementId: string }) {
  const nav = useNav()
  const api = useApi()
  const c = useCouleurs()
  const fiche = useDonnees(() => api.lireLogement(logementId), [api, logementId])
  const [reservationEnCours, setReservationEnCours] = useState(false)
  const [retour, setRetour] = useState<Retour | null>(null)

  if (fiche.etat === 'chargement') return <Chargement />
  if (fiche.etat === 'erreur') return <Erreur message={fiche.erreur} onReessayer={fiche.recharger} />
  const l = fiche.donnees

  async function reserver() {
    setReservationEnCours(true)
    setRetour(null)
    try {
      await api.ouvrirReservation(l.id)
      nav.navigate('E04', { type: 'CAUTION', logementId: l.id, titre: l.titre, montantFcfa: l.cautionFcfa ?? 0 })
    } catch (e) {
      setRetour({ type: 'erreur', message: messageErreur(e) })
    } finally {
      setReservationEnCours(false)
    }
  }

  return (
    <View style={{ gap: 12 }}>
      <Text accessibilityRole="header" style={{ color: c.texte, fontSize: 20, fontWeight: '700' }}>
        {l.titre}
      </Text>
      <Galerie logement={l} />
      <Text style={{ color: c.texte }}>
        {LIBELLES_TYPE[l.type]} · {l.nombrePieces} pièce{l.nombrePieces > 1 ? 's' : ''} · {l.distanceMinutes} min de {libelleCampus(l.campus)}
      </Text>
      <Text style={{ color: c.texte }}>Adresse : {l.adresse}</Text>
      <CarteMontant libelle="Loyer mensuel" montantFcfa={l.loyerMensuelFcfa} />
      <CarteMontant libelle="Loyer annuel (mensuel × 12)" montantFcfa={l.loyerAnnuelFcfa} />
      {l.cautionFcfa ? (
        <CarteMontant libelle="Caution de réservation" montantFcfa={l.cautionFcfa} />
      ) : (
        <Text style={{ color: c.texte }}>Pas de caution configurée : la réservation en ligne n’est pas proposée.</Text>
      )}
      <Text style={{ color: c.texte, fontWeight: '600' }}>Équipements</Text>
      <Text style={{ color: c.texte }}>{l.equipements.length ? l.equipements.map((e) => LIBELLES_EQUIPEMENT[e]).join(' · ') : 'Non renseignés'}</Text>
      <MessageRetour retour={retour} />
      {l.reservationEnLigne ? <Bouton libelle="Réserver (payer la caution)" onPress={reserver} occupe={reservationEnCours} /> : null}
      {l.visiteDisponible !== false ? (
        <Bouton libelle="Demander une visite gratuite" variante="secondaire" onPress={() => nav.navigate('E06', { logementId: l.id, titre: l.titre })} />
      ) : null}
      <Bouton libelle="Déposer un dossier" variante="secondaire" onPress={() => nav.navigate('E08', { logementId: l.id, titre: l.titre })} />
      <RappelSansContact />
      <AvisLogement logementId={l.id} />
    </View>
  )
}

function FicheVerrouillee({ logementId }: { logementId: string }) {
  const nav = useNav()
  const api = useApi()
  const carte = useDonnees(() => api.lireCartePublique(logementId), [api, logementId])
  if (carte.etat === 'chargement') return <Chargement />
  if (carte.etat === 'erreur') return <Erreur message={carte.erreur} onReessayer={carte.recharger} />
  const l = carte.donnees
  return (
    <View style={{ gap: 12 }}>
      <CarteLogement
        titre={l.titre}
        type={LIBELLES_TYPE[l.type]}
        distanceMinutes={l.distanceMinutes}
        loyerMensuelFcfa={l.loyerMensuelFcfa}
        verifie={l.verifie}
        visiteDisponible={l.visiteDisponible}
        placesRestantes={l.placesRestantes}
      />
      <CarteMontant libelle="Loyer annuel (mensuel × 12)" montantFcfa={l.loyerAnnuelFcfa} />
      <BandeauVerrouillage onInscrire={() => nav.navigate('E02')} />
    </View>
  )
}

export default function E03FicheLogement() {
  const { logementId } = useParams<'E03'>()
  const session = useSession()
  return <Ecran>{session.inscrit ? <FicheComplete logementId={logementId} /> : <FicheVerrouillee logementId={logementId} />}</Ecran>
}
