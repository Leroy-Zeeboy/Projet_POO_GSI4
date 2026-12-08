<!-- G03 — États des lieux (EF-54). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import CarteMontant from '@/components/CarteMontant.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import LigneListe from '@/components/LigneListe.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import PastilleStatut from '@/components/PastilleStatut.vue'
import SousNavigation from '@/components/SousNavigation.vue'
import TeleversementPhotos from '@/components/TeleversementPhotos.vue'
import { messageErreur, useChargement } from '@/composables/useChargement'
import { configuration } from '@/config'
import { formaterFcfa } from '@/utils/argent'
import { formaterDateHeure } from '@/utils/dates'
import {
  ajouterPhotoEtatDesLieux,
  LIBELLES_ELEMENT,
  LIENS_CITE,
  listerChambresRemises,
  listerSessions,
  ouvrirEtatDesLieux,
  renseignerEtatDesLieux,
  signerEtatDesLieux,
  type ChambreRemise,
  type EtatDesLieux,
  type EtatElement,
  type TypeEtatDesLieux,
} from './cite'

interface Saisie {
  etat: EtatElement | ''
  commentaire: string
  retenueFcfa: string | number
}

const { donnee: sessions, chargement: chargementSessions, erreur: erreurSessions, recharger: rechargerSessions } = useChargement(listerSessions)
const avecAttributions = computed(() => (sessions.value ?? []).filter((s) => s.etat === 'LISTE_VALIDEE'))
const sessionId = ref('')
watch(avecAttributions, (liste) => {
  if (!sessionId.value) sessionId.value = liste[0]?.id ?? ''
})

const chambres = ref<ChambreRemise[]>([])
const chargement = ref(false)
const erreur = ref<string | null>(null)
const retour = ref<{ type: 'succes' | 'erreur'; message: string } | null>(null)
const courant = ref<EtatDesLieux | null>(null)
const chambreCourante = ref<ChambreRemise | null>(null)
const saisies = ref<Record<string, Saisie>>({})
const photos = ref<File[]>([])
const envoi = ref(false)

watch(sessionId, () => {
  fermer()
  void charger()
})

async function charger() {
  if (!sessionId.value) return
  chargement.value = true
  erreur.value = null
  try {
    chambres.value = await listerChambresRemises(sessionId.value)
  } catch (e) {
    erreur.value = messageErreur(e)
  } finally {
    chargement.value = false
  }
}

function editer(chambre: ChambreRemise, edl: EtatDesLieux) {
  chambreCourante.value = chambre
  courant.value = edl
  photos.value = []
  saisies.value = Object.fromEntries(edl.elements.map((e) => [e.code, {
    etat: e.etat ?? '',
    commentaire: e.commentaire ?? '',
    retenueFcfa: e.retenueFcfa ? String(e.retenueFcfa) : '',
  }]))
}

function fermer() {
  courant.value = null
  chambreCourante.value = null
}

async function commencer(chambre: ChambreRemise, type: TypeEtatDesLieux) {
  retour.value = null
  try {
    editer(chambre, await ouvrirEtatDesLieux(chambre.candidatureId, type))
    await charger()
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
  }
}

function constats() {
  return Object.entries(saisies.value)
    .filter(([, s]) => s.etat !== '')
    .map(([code, s]) => ({
      code,
      etat: s.etat as EtatElement,
      commentaire: s.commentaire.trim() || undefined,
      retenueFcfa: courant.value?.type === 'SORTIE' && s.etat === 'DEGRADE' ? Number(s.retenueFcfa || 0) : undefined,
    }))
}

function retenuesInvalides(): boolean {
  return Object.values(saisies.value).some((s) => s.etat === 'DEGRADE' && s.retenueFcfa !== '' && !(Number.isInteger(Number(s.retenueFcfa)) && Number(s.retenueFcfa) >= 0))
}

async function enregistrer(): Promise<boolean> {
  if (!courant.value) return false
  if (retenuesInvalides()) {
    retour.value = { type: 'erreur', message: 'Une retenue est un montant entier en FCFA.' }
    return false
  }
  envoi.value = true
  try {
    const elements = constats()
    let edl = courant.value
    if (elements.length > 0) edl = await renseignerEtatDesLieux(edl.id, elements)
    for (const photo of photos.value) edl = await ajouterPhotoEtatDesLieux(edl.id, photo)
    photos.value = []
    courant.value = edl
    retour.value = { type: 'succes', message: 'État des lieux enregistré.' }
    await charger()
    return true
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
    return false
  } finally {
    envoi.value = false
  }
}

const complet = computed(() => Object.values(saisies.value).every((s) => s.etat !== ''))

async function signer() {
  if (!courant.value) return
  if (!complet.value) {
    retour.value = { type: 'erreur', message: 'Renseignez tous les éléments de la checklist avant de signer.' }
    return
  }
  if (!window.confirm('Signer l’état des lieux ? Il ne pourra plus être modifié.')) return
  if (!(await enregistrer())) return
  try {
    const signe = await signerEtatDesLieux(courant.value.id)
    courant.value = signe
    retour.value = {
      type: 'succes',
      message: signe.type === 'SORTIE'
        ? `État des lieux de sortie signé. Caution restituée : ${formaterFcfa(signe.cautionRestitueeFcfa ?? 0)}.`
        : 'État des lieux d’entrée signé.',
    }
    await charger()
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
  }
}

const statut = (edl: EtatDesLieux | null) => edl?.statut ?? 'A_FAIRE'
</script>

<template>
  <section>
    <SousNavigation libelle="Espace cité universitaire" :liens="LIENS_CITE" />
    <h1>États des lieux</h1>
    <MessageRetour v-if="retour" :type="retour.type" :message="retour.message" />
    <EtatChargement :chargement="chargementSessions" :erreur="erreurSessions" :vide="avecAttributions.length === 0" message-vide="Aucune session avec une liste validée." @reessayer="rechargerSessions">
      <label for="session-edl">Session</label>
      <select id="session-edl" v-model="sessionId">
        <option v-for="s in avecAttributions" :key="s.id" :value="s.id">{{ s.residence }} — {{ s.anneeAcademique }}</option>
      </select>

      <EtatChargement :chargement="chargement" :erreur="erreur" :vide="chambres.length === 0" message-vide="Aucune chambre acceptée pour le moment." @reessayer="charger">
        <ul class="liste">
          <LigneListe v-for="c in chambres" :key="c.candidatureId" :titre="`Chambre ${c.chambre} — ${c.matricule}`" :details="`Acceptée le ${formaterDateHeure(c.accepteeLe)} · caution ${formaterFcfa(c.cautionFcfa)}`">
            <span>Entrée : <PastilleStatut domaine="etatDesLieux" :statut="statut(c.entree)" /> · Sortie : <PastilleStatut domaine="etatDesLieux" :statut="statut(c.sortie)" /></span>
            <span v-if="c.sortie?.cautionRestitueeFcfa !== null && c.sortie?.cautionRestitueeFcfa !== undefined">Caution restituée : {{ formaterFcfa(c.sortie.cautionRestitueeFcfa) }}</span>
            <template #action>
              <button v-if="!c.entree" type="button" class="bouton" @click="commencer(c, 'ENTREE')">Faire l’entrée</button>
              <button v-else-if="c.entree.statut === 'A_FAIRE'" type="button" class="bouton" @click="editer(c, c.entree)">Reprendre l’entrée</button>
              <button v-else-if="!c.sortie" type="button" class="bouton" @click="commencer(c, 'SORTIE')">Faire la sortie</button>
              <button v-else-if="c.sortie.statut === 'A_FAIRE'" type="button" class="bouton" @click="editer(c, c.sortie)">Reprendre la sortie</button>
            </template>
          </LigneListe>
        </ul>
      </EtatChargement>

      <form v-if="courant && chambreCourante" class="carte" novalidate @submit.prevent="enregistrer" @keydown.esc="fermer">
        <h2>
          État des lieux {{ courant.type === 'ENTREE' ? 'd’entrée' : 'de sortie' }} — chambre {{ chambreCourante.chambre }}
          <PastilleStatut domaine="etatDesLieux" :statut="courant.statut" />
        </h2>
        <p v-if="courant.type === 'SORTIE'" class="aide">Seule une dégradation absente à l’entrée est retenue sur la caution ; l’usure normale ne l’est jamais.</p>
        <table>
          <caption class="sr-only">Checklist</caption>
          <thead>
            <tr><th scope="col">Élément</th><th scope="col">État</th><th scope="col">Commentaire</th><th v-if="courant.type === 'SORTIE'" scope="col">Retenue (FCFA)</th></tr>
          </thead>
          <tbody>
            <tr v-for="e in courant.elements" :key="e.code">
              <th scope="row"><label :for="`etat-${e.code}`">{{ e.libelle }}</label></th>
              <td>
                <select :id="`etat-${e.code}`" v-model="saisies[e.code].etat" :disabled="courant.statut === 'SIGNE'">
                  <option value="">À constater</option>
                  <option v-for="(libelle, code) in LIBELLES_ELEMENT" :key="code" :value="code">{{ libelle }}</option>
                </select>
              </td>
              <td>
                <label class="sr-only" :for="`commentaire-${e.code}`">Commentaire pour {{ e.libelle }}</label>
                <input :id="`commentaire-${e.code}`" v-model="saisies[e.code].commentaire" maxlength="500" :disabled="courant.statut === 'SIGNE'" />
              </td>
              <td v-if="courant.type === 'SORTIE'">
                <label class="sr-only" :for="`retenue-${e.code}`">Retenue pour {{ e.libelle }}</label>
                <input :id="`retenue-${e.code}`" v-model="saisies[e.code].retenueFcfa" type="number" min="0" step="1" :disabled="courant.statut === 'SIGNE' || saisies[e.code].etat !== 'DEGRADE'" />
              </td>
            </tr>
          </tbody>
        </table>
        <p>{{ courant.nombrePhotos }} photo(s) enregistrée(s).</p>
        <TeleversementPhotos v-if="courant.statut === 'A_FAIRE'" id="photos-edl" v-model="photos" :max="Math.max(0, configuration.photosMax - courant.nombrePhotos)" facultatif />
        <CarteMontant v-if="courant.cautionRestitueeFcfa !== null" libelle="Caution restituée" :montant-fcfa="courant.cautionRestitueeFcfa" />
        <p v-if="courant.signeLe">Signé le {{ formaterDateHeure(courant.signeLe) }}.</p>
        <div class="boutons">
          <template v-if="courant.statut === 'A_FAIRE'">
            <button type="submit" class="bouton-discret" :disabled="envoi">Enregistrer</button>
            <button type="button" class="bouton" :disabled="envoi" @click="signer">Signer</button>
          </template>
          <button type="button" class="bouton-discret" @click="fermer">Fermer</button>
        </div>
      </form>
    </EtatChargement>
  </section>
</template>

<style scoped>
.liste { padding: 0; }
table { width: 100%; border-collapse: collapse; margin-bottom: 12px; }
th, td { text-align: left; padding: 6px; }
.boutons { display: flex; gap: 8px; flex-wrap: wrap; }
.aide { opacity: 0.85; }
form { margin-top: 20px; }
</style>
