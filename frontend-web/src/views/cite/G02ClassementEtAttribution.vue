<!-- G02 — Classement et attribution (EF-52, 53, 55). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import EtatChargement from '@/components/EtatChargement.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import PastilleStatut from '@/components/PastilleStatut.vue'
import SousNavigation from '@/components/SousNavigation.vue'
import { messageErreur, useChargement } from '@/composables/useChargement'
import { formaterDateHeure } from '@/utils/dates'
import {
  attribuerChambre,
  LIBELLES_NIVEAU,
  LIBELLES_SITUATION,
  LIENS_CITE,
  listerSessions,
  obtenirClassement,
  rejeterCandidature,
  validerListe,
  type LigneClassement,
} from './cite'

const route = useRoute()
const router = useRouter()
const { donnee: sessions, chargement: chargementSessions, erreur: erreurSessions, recharger: rechargerSessions } = useChargement(listerSessions)
const sessionId = ref<string>(String(route.query.session ?? ''))
const session = computed(() => sessions.value?.find((s) => s.id === sessionId.value) ?? null)
const classables = computed(() => (sessions.value ?? []).filter((s) => s.etat !== 'FERMEE'))

const lignes = ref<LigneClassement[]>([])
const chargement = ref(false)
const erreur = ref<string | null>(null)
const retour = ref<{ type: 'succes' | 'erreur'; message: string } | null>(null)
const chambres = ref<Record<string, string>>({})
const motifs = ref<Record<string, string>>({})
const enRejet = ref<string | null>(null)

watch(sessions, (liste) => {
  if (!sessionId.value && liste) sessionId.value = liste.find((s) => s.etat !== 'FERMEE')?.id ?? ''
})

watch(sessionId, async (id) => {
  void router.replace({ query: id ? { session: id } : {} })
  await chargerClassement()
}, { immediate: true })

async function chargerClassement() {
  if (!sessionId.value) {
    lignes.value = []
    return
  }
  chargement.value = true
  erreur.value = null
  try {
    lignes.value = await obtenirClassement(sessionId.value)
  } catch (e) {
    erreur.value = messageErreur(e)
  } finally {
    chargement.value = false
  }
}

const liste = computed(() => lignes.value.filter((l) => l.etat !== 'LISTE_ATTENTE'))
const attente = computed(() => lignes.value.filter((l) => l.etat === 'LISTE_ATTENTE'))
const attribuees = computed(() => lignes.value.filter((l) => l.etat === 'ATTRIBUEE').length)
const listeValidee = computed(() => session.value?.etat === 'LISTE_VALIDEE')
const peutAttribuer = (l: LigneClassement) =>
  listeValidee.value && (l.etat === 'EN_ETUDE' || l.etat === 'LISTE_ATTENTE') && attribuees.value < (session.value?.chambresDisponibles ?? 0)
const peutRejeter = (l: LigneClassement) => ['DEPOSEE', 'EN_ETUDE', 'LISTE_ATTENTE'].includes(l.etat)

async function executer(action: () => Promise<unknown>, succes: string) {
  retour.value = null
  try {
    await action()
    retour.value = { type: 'succes', message: succes }
    await Promise.all([chargerClassement(), rechargerSessions()])
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
  }
}

async function valider() {
  if (!session.value || !window.confirm('Valider la liste ? Les rangs seront figés ; au-delà des chambres disponibles, les candidatures passent en liste d’attente.')) return
  await executer(() => validerListe(session.value!.id), 'Liste validée. Vous pouvez attribuer les chambres.')
}

async function attribuer(l: LigneClassement) {
  const chambre = (chambres.value[l.candidatureId] ?? '').trim()
  if (!chambre) {
    retour.value = { type: 'erreur', message: 'Indiquez le numéro de chambre.' }
    return
  }
  await executer(() => attribuerChambre(l.candidatureId, chambre), `Chambre ${chambre} attribuée à ${l.matricule}. L’étudiant est notifié et a un délai pour accepter.`)
}

async function rejeter(l: LigneClassement) {
  const motif = (motifs.value[l.candidatureId] ?? '').trim()
  if (!motif) {
    retour.value = { type: 'erreur', message: 'Le motif du rejet est obligatoire.' }
    return
  }
  enRejet.value = null
  await executer(() => rejeterCandidature(l.candidatureId, motif), `Candidature ${l.matricule} rejetée.`)
}

function criteres(l: LigneClassement): string {
  return `${l.inscriptionActive ? 'Inscription active' : 'Inscription non active'} · ${l.eloignementKm} km · ${LIBELLES_SITUATION[l.situationSociale]}`
}
</script>

<template>
  <section>
    <SousNavigation libelle="Espace cité universitaire" :liens="LIENS_CITE" />
    <h1>Classement et attribution</h1>
    <EtatChargement :chargement="chargementSessions" :erreur="erreurSessions" :vide="classables.length === 0" message-vide="Aucune session ouverte ou clôturée." @reessayer="rechargerSessions">
      <label for="session">Session</label>
      <select id="session" v-model="sessionId">
        <option v-for="s in classables" :key="s.id" :value="s.id">{{ s.residence }} — {{ s.anneeAcademique }}</option>
      </select>

      <div v-if="session" class="entete carte">
        <p>
          <strong>{{ session.chambresDisponibles }} chambre(s)</strong> · {{ attribuees }} attribuée(s) ·
          liste <PastilleStatut domaine="sessionCite" :statut="session.etat" />
        </p>
        <p class="aide">Score = somme des poids × notes sur 100 (inscription active {{ session.criteres.poidsInscriptionActive }}, éloignement {{ session.criteres.poidsEloignement }}, situation sociale {{ session.criteres.poidsSituationSociale }}). À score égal, la candidature déposée la première passe devant : le classement est reproductible.</p>
        <p v-if="session.etat === 'OUVERTE'" class="aide">Classement provisoire : la session est encore ouverte.</p>
        <button v-if="session.etat === 'CLOTUREE'" type="button" class="bouton" @click="valider">Valider la liste</button>
      </div>

      <MessageRetour v-if="retour" :type="retour.type" :message="retour.message" />

      <EtatChargement :chargement="chargement" :erreur="erreur" :vide="lignes.length === 0" message-vide="Aucune candidature classée dans cette session." @reessayer="chargerClassement">
        <h2>Classement</h2>
        <table class="carte">
          <caption class="sr-only">Classement par score</caption>
          <thead>
            <tr><th scope="col">Rang</th><th scope="col">Matricule</th><th scope="col">Niveau</th><th scope="col">Critères</th><th scope="col">Score</th><th scope="col">Statut</th><th scope="col">Chambre</th><th scope="col">Actions</th></tr>
          </thead>
          <tbody>
            <tr v-for="l in liste" :key="l.candidatureId" :class="{ retenue: l.retenue }">
              <td>{{ l.rang }}</td>
              <td>{{ l.matricule }}</td>
              <td>{{ LIBELLES_NIVEAU[l.niveau] }}</td>
              <td>{{ criteres(l) }}</td>
              <td>{{ l.score }}</td>
              <td><PastilleStatut domaine="candidatureCite" :statut="l.etat" /></td>
              <td>
                <template v-if="l.chambre">
                  {{ l.chambre }}
                  <small v-if="l.accepteeLe">Acceptée le {{ formaterDateHeure(l.accepteeLe) }}</small>
                  <small v-else-if="l.dateLimiteAcceptation">À accepter avant le {{ formaterDateHeure(l.dateLimiteAcceptation) }}</small>
                </template>
                <template v-else>—</template>
              </td>
              <td class="actions">
                <template v-if="peutAttribuer(l)">
                  <label class="sr-only" :for="`chambre-${l.candidatureId}`">Chambre pour {{ l.matricule }}</label>
                  <input :id="`chambre-${l.candidatureId}`" v-model="chambres[l.candidatureId]" placeholder="B-104" maxlength="30" />
                  <button type="button" class="bouton" @click="attribuer(l)">Attribuer</button>
                </template>
                <template v-if="peutRejeter(l)">
                  <button v-if="enRejet !== l.candidatureId" type="button" class="bouton-discret" @click="enRejet = l.candidatureId">Rejeter</button>
                  <template v-else>
                    <label class="sr-only" :for="`motif-${l.candidatureId}`">Motif du rejet</label>
                    <input :id="`motif-${l.candidatureId}`" v-model="motifs[l.candidatureId]" placeholder="Motif" maxlength="500" @keydown.esc="enRejet = null" />
                    <button type="button" class="bouton" @click="rejeter(l)">Confirmer le rejet</button>
                  </template>
                </template>
              </td>
            </tr>
          </tbody>
        </table>

        <h2>Liste d’attente</h2>
        <p v-if="attente.length === 0">Personne en liste d’attente.</p>
        <template v-else>
          <p class="aide">En cas de désistement ou de délai dépassé, la chambre libérée passe automatiquement au premier de la liste.</p>
          <ol class="carte">
            <li v-for="l in attente" :key="l.candidatureId">
              Rang {{ l.rang }} — {{ l.matricule }} (score {{ l.score }})
              <template v-if="peutAttribuer(l)">
                <label class="sr-only" :for="`attente-${l.candidatureId}`">Chambre pour {{ l.matricule }}</label>
                <input :id="`attente-${l.candidatureId}`" v-model="chambres[l.candidatureId]" placeholder="B-104" maxlength="30" />
                <button type="button" class="bouton" @click="attribuer(l)">Attribuer</button>
              </template>
            </li>
          </ol>
        </template>
      </EtatChargement>
    </EtatChargement>
  </section>
</template>

<style scoped>
table { width: 100%; border-collapse: collapse; overflow-x: auto; display: block; }
th, td { text-align: left; padding: 8px; vertical-align: top; border-bottom: 1px solid var(--pastille-neutre-fond); }
tr.retenue td:first-child { font-weight: 700; color: var(--vert); }
.actions { display: flex; gap: 6px; flex-wrap: wrap; align-items: center; }
.actions input, li input { max-width: 120px; }
.entete { margin: 16px 0; }
.aide { opacity: 0.85; }
small { display: block; opacity: 0.85; }
</style>
