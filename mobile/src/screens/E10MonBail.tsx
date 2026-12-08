// E10 — Mon bail (EF-33, EF-34, EF-54, RG-08) : résumé, PDF, signature par OTP (SMS et e-mail, horodatée),
// caution à payer après signature, état des lieux d'entrée avec photos.
import { useState } from 'react'
import { Image, ScrollView, Text, View } from 'react-native'
import { ErreurApi, messageErreur } from '../api/erreurs'
import type { Bail, OtpEnvoye } from '../api/types'
import Bouton from '../components/Bouton'
import CarteMontant from '../components/CarteMontant'
import ChampTexte from '../components/ChampTexte'
import Ecran, { Titre } from '../components/Ecran'
import { Chargement, Erreur, Vide } from '../components/EtatsEcran'
import ExigeAcces from '../components/ExigeAcces'
import MessageRetour, { type Retour } from '../components/MessageRetour'
import PastilleStatut from '../components/PastilleStatut'
import { ouvrirPdf } from '../documents/ouvrirPdf'
import { useDonnees } from '../hooks/useDonnees'
import { useDonneesEcran } from '../hooks/useDonneesEcran'
import { useNav } from '../navigation/types'
import { useApi, usePreferences } from '../services/Services'
import { rayon, useCouleurs } from '../theme'
import { formaterFcfa } from '../utils/argent'
import { formaterDate, formaterDateHeure } from '../utils/dates'
import { PASTILLE_BAIL } from '../utils/libelles'
import { codeOtpValide } from '../utils/validation'

/** Bail en cours : le plus récent qui n'est ni terminé ni résilié. */
export function bailCourant(baux: Bail[]): Bail | undefined {
  return baux.find((b) => b.statut !== 'TERMINE' && b.statut !== 'RESILIE') ?? baux[0]
}

function Signature({ bail, onSigne }: { bail: Bail; onSigne: (bail: Bail) => void }) {
  const api = useApi()
  const c = useCouleurs()
  const [otp, setOtp] = useState<OtpEnvoye | null>(null)
  const [code, setCode] = useState('')
  const [erreur, setErreur] = useState<string | undefined>()
  const [occupe, setOccupe] = useState(false)

  async function demanderCode() {
    setOccupe(true)
    setErreur(undefined)
    try {
      setOtp(await api.demanderOtp('SIGNATURE_BAIL', bail.id))
    } catch (e) {
      setErreur(messageErreur(e))
    } finally {
      setOccupe(false)
    }
  }

  async function signer() {
    if (!otp) return
    if (!codeOtpValide(code)) return setErreur('Le code contient 6 chiffres.')
    setOccupe(true)
    setErreur(undefined)
    try {
      onSigne(await api.signerBail(bail.id, otp.otpId, code))
    } catch (e) {
      const essais = e instanceof ErreurApi ? e.details.essaisRestants : undefined
      setErreur(essais !== undefined ? `${messageErreur(e)} ${essais} essai(s) restant(s).` : messageErreur(e))
      if (e instanceof ErreurApi && (e.status === 410 || (e.status === 422 && essais === undefined))) setOtp(null)
    } finally {
      setOccupe(false)
    }
  }

  return (
    <View style={{ gap: 8 }}>
      <Titre>Signature</Titre>
      {!otp ? (
        <>
          <Text style={{ color: c.texte }}>Un code à usage unique vous sera envoyé par SMS et par e-mail.</Text>
          <Bouton libelle="Recevoir le code" onPress={demanderCode} occupe={occupe} />
        </>
      ) : (
        <>
          <Text style={{ color: c.texte }}>Code envoyé. Il expire le {formaterDateHeure(otp.expireLe)}.</Text>
          <ChampTexte etiquette="Code reçu" valeur={code} onChange={(v) => setCode(v.replace(/\D/g, '').slice(0, 6))} clavier="number-pad" />
          <Bouton libelle="Signer le bail" onPress={signer} occupe={occupe} />
          <Bouton libelle="Renvoyer un code" variante="secondaire" onPress={demanderCode} desactive={occupe} />
        </>
      )}
      {erreur ? <Text accessibilityLiveRegion="assertive" style={{ color: '#8A1C1C' }}>{erreur}</Text> : null}
    </View>
  )
}

function EtatDesLieuxEntree({ bailId }: { bailId: string }) {
  const api = useApi()
  const c = useCouleurs()
  const { reseau } = usePreferences()
  const [photosVisibles, setPhotosVisibles] = useState(reseau.chargerPhotosDetaillees)
  const etats = useDonnees(() => api.listerEtatsDesLieux(bailId), [api, bailId])
  const entree = etats.donnees?.find((e) => e.nature === 'ENTREE')
  return (
    <View style={{ gap: 8 }}>
      <Titre>État des lieux d’entrée</Titre>
      {etats.etat === 'chargement' ? <Chargement /> : null}
      {etats.etat === 'erreur' || (etats.etat === 'pret' && !entree) ? (
        <Text style={{ color: c.texte }}>Il sera établi par le bailleur à la remise des clés, avec photos.</Text>
      ) : null}
      {entree ? (
        <>
          <Text style={{ color: c.texte }}>Réalisé le {formaterDateHeure(entree.realiseLe)}</Text>
          {entree.observations ? <Text style={{ color: c.texte }}>{entree.observations}</Text> : null}
          {entree.photos.length && !photosVisibles ? (
            <Bouton libelle={`Afficher les ${entree.photos.length} photos`} variante="secondaire" onPress={() => setPhotosVisibles(true)} />
          ) : null}
          {photosVisibles ? (
            <ScrollView horizontal contentContainerStyle={{ gap: 8 }}>
              {entree.photos.map((url, i) => (
                <Image key={url} accessibilityLabel={`Photo ${i + 1} de l’état des lieux`} source={{ uri: url }} style={{ width: 200, height: 140, borderRadius: rayon }} />
              ))}
            </ScrollView>
          ) : null}
        </>
      ) : null}
    </View>
  )
}

function Contenu() {
  const api = useApi()
  const nav = useNav()
  const c = useCouleurs()
  const baux = useDonneesEcran(() => api.listerBaux(), [api])
  const [retour, setRetour] = useState<Retour | null>(null)
  const [pdfEnCours, setPdfEnCours] = useState(false)

  if (baux.etat === 'chargement') return <Chargement />
  if (baux.etat === 'erreur') return <Erreur message={baux.erreur} onReessayer={baux.recharger} />
  const bail = bailCourant(baux.donnees)
  if (!bail) return <Vide titre="Aucun bail pour le moment." conseil="Le bailleur prépare le bail après avoir accepté votre dossier." />

  const remplacer = (nouveau: Bail) => {
    baux.modifier(baux.donnees.map((b) => (b.id === nouveau.id ? nouveau : b)))
    setRetour({ type: 'succes', message: nouveau.statut === 'SIGNE' ? 'Bail signé par les deux parties.' : 'Signature enregistrée.' })
  }

  async function ouvrir() {
    setPdfEnCours(true)
    setRetour(await ouvrirPdf(() => api.telechargerBail(bail!.id)))
    setPdfEnCours(false)
  }

  const aSigner = bail.statut === 'EN_ATTENTE_SIGNATURES' && !bail.signeEtudiantLe

  return (
    <View style={{ gap: 12 }}>
      <Text style={{ color: c.texte, fontSize: 18, fontWeight: '700' }}>{bail.titreLogement}</Text>
      <PastilleStatut pastille={PASTILLE_BAIL[bail.statut]} />
      <CarteMontant libelle="Loyer mensuel" montantFcfa={bail.loyerMensuelFcfa} />
      <Text style={{ color: c.texte }}>Loyer annuel : {formaterFcfa(bail.loyerAnnuelFcfa)}</Text>
      <Text style={{ color: c.texte }}>Caution : {formaterFcfa(bail.cautionFcfa)}</Text>
      <Text style={{ color: c.texte }}>
        Durée : {bail.dureeMois} mois, à partir du {formaterDate(bail.dateDebut)}
      </Text>
      {bail.penaliteRetardFcfa ? <Text style={{ color: c.texte }}>Pénalité de retard : {formaterFcfa(bail.penaliteRetardFcfa)}</Text> : null}
      {bail.signeEtudiantLe ? <Text style={{ color: c.texte }}>Signé par vous le {formaterDateHeure(bail.signeEtudiantLe)}</Text> : null}
      {bail.signeBailleurLe ? <Text style={{ color: c.texte }}>Signé par le bailleur le {formaterDateHeure(bail.signeBailleurLe)}</Text> : null}
      <MessageRetour retour={retour} />
      {bail.statut !== 'BROUILLON' ? <Bouton libelle="Ouvrir le bail" variante="secondaire" onPress={ouvrir} occupe={pdfEnCours} /> : null}
      {bail.statut === 'BROUILLON' ? <Text style={{ color: c.texte }}>Le bailleur prépare le bail. Vous serez averti quand il sera à signer.</Text> : null}
      {aSigner ? <Signature bail={bail} onSigne={remplacer} /> : null}
      {bail.statut === 'SIGNE' ? (
        <View style={{ gap: 8 }}>
          <Text style={{ color: c.texte }}>Dernière étape : payez la caution pour activer le bail.</Text>
          <Bouton
            libelle={`Payer la caution (${formaterFcfa(bail.cautionFcfa)})`}
            onPress={() => nav.navigate('E04', { type: 'CAUTION', logementId: bail.logementId, titre: bail.titreLogement, montantFcfa: bail.cautionFcfa, bailId: bail.id })}
          />
        </View>
      ) : null}
      {bail.statut === 'ACTIF' || bail.statut === 'EN_RETARD' ? (
        <Bouton libelle="Payer le loyer" onPress={() => nav.navigate('Accueil', { screen: 'Paiements' })} />
      ) : null}
      {bail.statut !== 'BROUILLON' && bail.statut !== 'EN_ATTENTE_SIGNATURES' ? <EtatDesLieuxEntree bailId={bail.id} /> : null}
    </View>
  )
}

export default function E10MonBail() {
  const nav = useNav()
  return (
    <Ecran titre="Mon bail">
      <ExigeAcces niveau="inscrit" onInscrire={() => nav.navigate('E02')}>
        <Contenu />
      </ExigeAcces>
    </Ecran>
  )
}
