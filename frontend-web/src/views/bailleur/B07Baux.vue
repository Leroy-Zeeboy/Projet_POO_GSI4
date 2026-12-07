<!-- B07 — Baux (EF-33, EF-34, EF-42, EF-54, RG-08, RG-12). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ErreurApi } from '@/api/client'
import { enregistrerEtatDesLieux, envoyerEnSignature, listerDossiersRecus, listerMesBaux, ouvrirBailPdf, preparerBail, signerBail, terminerBail } from '@/api/services/bail'
import { demanderOtpSignature } from '@/api/services/comptes'
import type { Bail, DossierRecu } from '@/api/types'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import FenetreFlux, { type EtatFlux } from '@/components/FenetreFlux.vue'
import LigneListe from '@/components/LigneListe.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import PastilleStatut from '@/components/PastilleStatut.vue'
import TeleversementPhotos from '@/components/TeleversementPhotos.vue'
import { messageErreur, useChargement } from '@/composables/useChargement'
import { formaterFcfa } from '@/utils/argent'
import { aujourdhuiDouala, formaterDate, formaterDateHeure } from '@/utils/dates'

const route = useRoute()
const { donnee: baux, chargement, erreur, vide, recharger } = useChargement(() => listerMesBaux())
const { donnee: acceptes, recharger: rechargerDossiers } = useChargement(() => listerDossiersRecus('ACCEPTE'))
const retour = ref<{ type: 'succes' | 'erreur'; message: string } | null>(null)

function succes(message: string) {
  retour.value = { type: 'succes', message }
}
function echec(e: unknown) {
  retour.value = { type: 'erreur', message: messageErreur(e) }
}

// Préparation du bail en brouillon après acceptation (EF-33) : loyer et caution repris par le serveur.
const preparation = reactive({
  dossierId: typeof route.query.dossierId === 'string' ? route.query.dossierId : '',
  dureeMois: 12,
  dateDebut: '',
  penaliteRetardFcfa: 0,
  erreurs: {} as Record<string, string>,
})
const dossierChoisi = computed<DossierRecu | undefined>(() => acceptes.value?.find((d) => d.id === preparation.dossierId))

async function preparer() {
  const e: Record<string, string> = {}
  if (!preparation.dossierId) e.dossierId = 'Choisissez un dossier accepté.'
  if (!Number.isInteger(preparation.dureeMois) || preparation.dureeMois < 1) e.dureeMois = 'Durée d’au moins 1 mois.'
  if (!preparation.dateDebut) e.dateDebut = 'Indiquez la date de début.'
  if (!Number.isInteger(preparation.penaliteRetardFcfa) || preparation.penaliteRetardFcfa < 0) e.penaliteRetardFcfa = 'Montant entier, 0 ou plus.'
  preparation.erreurs = e
  if (Object.keys(e).length) return
  try {
    await preparerBail({ dossierId: preparation.dossierId, dureeMois: preparation.dureeMois, dateDebut: preparation.dateDebut, penaliteRetardFcfa: preparation.penaliteRetardFcfa })
    preparation.dossierId = ''
    succes('Bail préparé en brouillon.')
    await Promise.all([recharger(), rechargerDossiers()])
  } catch (err) {
    if (err instanceof ErreurApi) preparation.erreurs = err.champs
    echec(err)
  }
}

async function ouvrirPdf(bail: Bail) {
  try {
    const pdf = await ouvrirBailPdf(bail.id)
    window.open(URL.createObjectURL(pdf), '_blank', 'noopener')
  } catch (e) {
    echec(e)
  }
}

async function envoyer(bail: Bail) {
  try {
    await envoyerEnSignature(bail.id)
    succes('Bail envoyé en signature.')
    await recharger()
  } catch (e) {
    echec(e)
  }
}

// Signature OTP (EF-34) : code envoyé par SMS et par e-mail, signature horodatée par le serveur.
const signature = reactive({ bail: null as Bail | null, otpId: '', canaux: '', code: '', erreur: null as string | null, etat: 'SAISIE' as EtatFlux, message: '' })

async function ouvrirSignature(bail: Bail) {
  Object.assign(signature, { bail, otpId: '', code: '', erreur: null, etat: 'SAISIE' })
  try {
    const otp = await demanderOtpSignature(bail.id)
    signature.otpId = otp.otpId
    signature.canaux = otp.canaux.map((c) => (c === 'SMS' ? 'SMS' : 'e-mail')).join(' et ')
  } catch (e) {
    signature.message = messageErreur(e)
    signature.etat = 'ECHEC'
  }
}

async function signer() {
  if (!signature.bail) return
  if (!/^\d{6}$/.test(signature.code)) {
    signature.erreur = 'Le code compte 6 chiffres.'
    return
  }
  try {
    await signerBail(signature.bail.id, signature.otpId, signature.code)
    signature.etat = 'CONFIRME'
    await recharger()
  } catch (e) {
    const restants = e instanceof ErreurApi ? e.probleme.essaisRestants : undefined
    signature.erreur = restants !== undefined ? `Code incorrect. Essais restants : ${restants}.` : messageErreur(e)
  }
}

// État des lieux (EF-54) et fin du bail (EF-42).
const edl = reactive({ bail: null as Bail | null, nature: 'ENTREE' as 'ENTREE' | 'SORTIE', observations: '', degradationsFcfa: 0, photos: [] as File[], erreur: null as string | null, etat: 'SAISIE' as EtatFlux, message: '' })

function ouvrirEdl(bail: Bail, nature: 'ENTREE' | 'SORTIE') {
  Object.assign(edl, { bail, nature, observations: '', degradationsFcfa: 0, photos: [], erreur: null, etat: 'SAISIE' })
}

async function enregistrerEdl() {
  if (!edl.bail) return
  if (!Number.isInteger(edl.degradationsFcfa) || edl.degradationsFcfa < 0) {
    edl.erreur = 'Montant des dégradations : nombre entier, 0 ou plus.'
    return
  }
  const formulaire = new FormData()
  formulaire.append('nature', edl.nature)
  formulaire.append('observations', edl.observations.trim())
  formulaire.append('degradationsFcfa', String(edl.degradationsFcfa))
  formulaire.append('realiseLe', new Date().toISOString())
  edl.photos.forEach((p) => formulaire.append('photos', p))
  edl.etat = 'EN_ATTENTE'
  try {
    await enregistrerEtatDesLieux(edl.bail.id, formulaire)
    edl.etat = 'CONFIRME'
  } catch (e) {
    edl.message = messageErreur(e)
    edl.etat = 'ECHEC'
  }
}

async function terminer(bail: Bail) {
  if (!window.confirm(`Terminer le bail de « ${bail.titreLogement} » à la date d’aujourd’hui ?`)) return
  try {
    await terminerBail(bail.id, aujourdhuiDouala())
    succes('Bail terminé. Le décompte de la caution est calculé par LogeCampus.')
    await recharger()
  } catch (e) {
    echec(e)
  }
}

function details(b: Bail): string {
  return `${formaterFcfa(b.loyerMensuelFcfa)} / mois · caution ${formaterFcfa(b.cautionFcfa)} · ${b.dureeMois} mois dès le ${formaterDate(b.dateDebut)}`
}
</script>

<template>
  <section>
    <h1>Baux</h1>
    <MessageRetour v-if="retour" :type="retour.type" :message="retour.message" />

    <form v-if="acceptes?.length" class="carte formulaire" novalidate @submit.prevent="preparer">
      <h2>Préparer un bail</h2>
      <ChampFormulaire id="dossierId" libelle="Dossier accepté" obligatoire :erreur="preparation.erreurs.dossierId">
        <select id="dossierId" v-model="preparation.dossierId">
          <option value="">Choisir…</option>
          <option v-for="d in acceptes" :key="d.id" :value="d.id">{{ d.nomEtudiant }} — {{ d.titreLogement }}</option>
        </select>
      </ChampFormulaire>
      <p v-if="dossierChoisi">Entrée souhaitée : {{ formaterDate(dossierChoisi.dateEntreeSouhaitee) }}. Loyer et caution sont repris de l’annonce.</p>
      <ChampFormulaire id="dureeMois" libelle="Durée (mois)" obligatoire :erreur="preparation.erreurs.dureeMois">
        <input id="dureeMois" v-model.number="preparation.dureeMois" type="number" min="1" step="1" />
      </ChampFormulaire>
      <ChampFormulaire id="dateDebut" libelle="Date de début" obligatoire :erreur="preparation.erreurs.dateDebut">
        <input id="dateDebut" v-model="preparation.dateDebut" type="date" />
      </ChampFormulaire>
      <ChampFormulaire id="penaliteRetardFcfa" libelle="Pénalité de retard (FCFA)" aide="Appliquée après le délai de grâce." :erreur="preparation.erreurs.penaliteRetardFcfa">
        <input id="penaliteRetardFcfa" v-model.number="preparation.penaliteRetardFcfa" type="number" min="0" step="1" />
      </ChampFormulaire>
      <button type="submit" class="bouton">Préparer le brouillon</button>
    </form>

    <h2>Mes baux</h2>
    <EtatChargement :chargement="chargement" :erreur="erreur" :vide="vide" message-vide="Aucun bail. Acceptez un dossier pour préparer un bail." @reessayer="recharger">
      <ul class="liste">
        <LigneListe v-for="bail in baux" :key="bail.id" :titre="bail.titreLogement" :details="details(bail)">
          <span v-if="bail.signeBailleurLe || bail.signeEtudiantLe" class="signatures">
            Bailleur : {{ bail.signeBailleurLe ? `signé le ${formaterDateHeure(bail.signeBailleurLe)}` : 'à signer' }} ·
            Étudiant : {{ bail.signeEtudiantLe ? `signé le ${formaterDateHeure(bail.signeEtudiantLe)}` : 'à signer' }}
          </span>
          <template #pastille><PastilleStatut domaine="bail" :statut="bail.statut" /></template>
          <template #action>
            <button type="button" class="bouton-discret" @click="ouvrirPdf(bail)">Ouvrir le bail</button>
            <button v-if="bail.statut === 'BROUILLON'" type="button" class="bouton" @click="envoyer(bail)">Envoyer en signature</button>
            <button v-if="bail.statut === 'EN_ATTENTE_SIGNATURES' && !bail.signeBailleurLe" type="button" class="bouton" @click="ouvrirSignature(bail)">Signer</button>
            <template v-if="bail.statut === 'SIGNE' || bail.statut === 'ACTIF' || bail.statut === 'EN_RETARD'">
              <button type="button" class="bouton-discret" @click="ouvrirEdl(bail, 'ENTREE')">État des lieux d’entrée</button>
              <button type="button" class="bouton-discret" @click="ouvrirEdl(bail, 'SORTIE')">État des lieux de sortie</button>
              <button type="button" class="bouton-danger" @click="terminer(bail)">Terminer</button>
            </template>
          </template>
        </LigneListe>
      </ul>
    </EtatChargement>

    <FenetreFlux titre="Signer le bail" :ouverte="signature.bail !== null" :etat="signature.etat" :message-erreur="signature.message" @fermer="signature.bail = null" @reessayer="signature.bail && ouvrirSignature(signature.bail)">
      <form novalidate @submit.prevent="signer">
        <p v-if="signature.canaux">Un code à 6 chiffres vous a été envoyé par {{ signature.canaux }}.</p>
        <p v-else role="status">Envoi du code…</p>
        <ChampFormulaire id="codeOtp" libelle="Code reçu" obligatoire :erreur="signature.erreur">
          <input id="codeOtp" v-model="signature.code" inputmode="numeric" autocomplete="one-time-code" maxlength="6" />
        </ChampFormulaire>
        <button type="submit" class="bouton" :disabled="!signature.otpId">Signer</button>
      </form>
      <template #confirme><p>Signature enregistrée et horodatée.</p></template>
    </FenetreFlux>

    <FenetreFlux :titre="edl.nature === 'ENTREE' ? 'État des lieux d’entrée' : 'État des lieux de sortie'" :ouverte="edl.bail !== null" :etat="edl.etat" :message-erreur="edl.message" @fermer="edl.bail = null" @reessayer="edl.etat = 'SAISIE'">
      <form novalidate @submit.prevent="enregistrerEdl">
        <ChampFormulaire id="observations" libelle="Observations">
          <textarea id="observations" v-model="edl.observations" maxlength="2000" />
        </ChampFormulaire>
        <ChampFormulaire v-if="edl.nature === 'SORTIE'" id="degradationsFcfa" libelle="Dégradations constatées (FCFA)" :erreur="edl.erreur">
          <input id="degradationsFcfa" v-model.number="edl.degradationsFcfa" type="number" min="0" step="1" />
        </ChampFormulaire>
        <TeleversementPhotos id="photosEdl" v-model="edl.photos" facultatif />
        <button type="submit" class="bouton">Enregistrer</button>
      </form>
      <template #confirme><p>État des lieux enregistré.</p></template>
    </FenetreFlux>
  </section>
</template>

<style scoped>
.signatures { font-size: 0.9rem; opacity: 0.85; }
h2 { margin-top: 24px; }
</style>
