// E11 — Paiements et quittances (EF-35 à EF-37, RG-11) : prochain loyer et échéance, payer, dernière quittance, historique.
import { useState } from 'react'
import { Text, View } from 'react-native'
import type { Bail, Echeancier, Quittance } from '../api/types'
import Bouton from '../components/Bouton'
import CarteMontant from '../components/CarteMontant'
import Ecran, { Titre } from '../components/Ecran'
import { Chargement, Erreur, Vide } from '../components/EtatsEcran'
import ExigeAcces from '../components/ExigeAcces'
import LigneListe from '../components/LigneListe'
import MessageRetour, { type Retour } from '../components/MessageRetour'
import PastilleStatut from '../components/PastilleStatut'
import { ouvrirPdf } from '../documents/ouvrirPdf'
import { useDonneesEcran } from '../hooks/useDonneesEcran'
import { useNav } from '../navigation/types'
import { useApi } from '../services/Services'
import { useCouleurs } from '../theme'
import { formaterFcfa } from '../utils/argent'
import { formaterDate, formaterDateHeure, formaterMois } from '../utils/dates'
import { LIBELLES_TYPE_PAIEMENT, PASTILLE_ECHEANCE } from '../utils/libelles'

type Donnees = { bail?: Bail; echeancier?: Echeancier; derniereQuittance?: Quittance }

function Contenu() {
  const api = useApi()
  const nav = useNav()
  const c = useCouleurs()
  const [retour, setRetour] = useState<Retour | null>(null)
  const donnees = useDonneesEcran<Donnees>(async () => {
    const [baux, quittances] = await Promise.all([api.listerBaux(), api.listerQuittances(0, 1)])
    const bail = baux.find((b) => b.statut === 'ACTIF' || b.statut === 'EN_RETARD')
    const echeancier = bail ? await api.lireEcheancier(bail.id) : undefined
    return { bail, echeancier, derniereQuittance: quittances.elements[0] }
  }, [api])

  if (donnees.etat === 'chargement') return <Chargement />
  if (donnees.etat === 'erreur') return <Erreur message={donnees.erreur} onReessayer={donnees.recharger} />
  const { bail, echeancier, derniereQuittance } = donnees.donnees
  const prochaine = echeancier?.prochaineEcheance

  return (
    <View style={{ gap: 12 }}>
      {!bail || !echeancier ? (
        <Vide titre="Aucun loyer à payer." conseil="Le prochain loyer apparaîtra ici quand votre bail sera actif." />
      ) : prochaine ? (
        <View style={{ gap: 8 }}>
          <Titre>Prochain loyer</Titre>
          <CarteMontant libelle={`${formaterMois(prochaine.mois)} · échéance le ${formaterDate(prochaine.dateEcheance)}`} montantFcfa={prochaine.montantFcfa + prochaine.penaliteFcfa} />
          {prochaine.penaliteFcfa ? <Text style={{ color: '#8A1C1C' }}>Dont pénalité de retard : {formaterFcfa(prochaine.penaliteFcfa)}</Text> : null}
          <PastilleStatut pastille={PASTILLE_ECHEANCE[prochaine.statut]} />
          <Bouton
            libelle="Payer le loyer"
            onPress={() => nav.navigate('E04', { type: 'LOYER', bailId: bail.id, titre: bail.titreLogement, loyerMensuelFcfa: echeancier.loyerMensuelFcfa })}
          />
        </View>
      ) : (
        <Text style={{ color: c.texte }}>Tous les loyers de ce bail sont payés.</Text>
      )}

      <Titre>Dernière quittance</Titre>
      {derniereQuittance ? (
        <LigneListe
          titre={`Quittance n° ${derniereQuittance.numero}`}
          details={[
            `${LIBELLES_TYPE_PAIEMENT[derniereQuittance.type]} · ${formaterFcfa(derniereQuittance.montantFcfa)}`,
            `Émise le ${formaterDateHeure(derniereQuittance.emiseLe)}`,
          ]}
        >
          <Bouton
            libelle="Télécharger"
            variante="secondaire"
            onPress={async () => setRetour(await ouvrirPdf(() => api.telechargerQuittance(derniereQuittance.numero)))}
          />
        </LigneListe>
      ) : (
        <Text style={{ color: c.texte }}>Aucune quittance pour le moment.</Text>
      )}
      <MessageRetour retour={retour} />

      {echeancier?.echeances.length ? (
        <>
          <Titre>Historique des loyers</Titre>
          {echeancier.echeances.map((e) => (
            <LigneListe
              key={e.mois}
              titre={formaterMois(e.mois)}
              details={[`${formaterFcfa(e.montantFcfa + e.penaliteFcfa)} · échéance le ${formaterDate(e.dateEcheance)}`, ...(e.quittanceNumero ? [`Quittance n° ${e.quittanceNumero}`] : [])]}
              pastille={PASTILLE_ECHEANCE[e.statut]}
            />
          ))}
        </>
      ) : null}
      <Bouton libelle="Toutes mes transactions" variante="secondaire" onPress={() => nav.navigate('E05')} />
    </View>
  )
}

export default function E11PaiementsQuittances() {
  const nav = useNav()
  return (
    <Ecran titre="Paiements et quittances">
      <ExigeAcces niveau="inscrit" onInscrire={() => nav.navigate('E02')}>
        <Contenu />
      </ExigeAcces>
    </Ecran>
  )
}
