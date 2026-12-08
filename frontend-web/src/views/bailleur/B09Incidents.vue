<!-- B09 — Incidents (EF-45 à 48, RG-13). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { listerIncidentsRecus, marquerResolu, planifierIntervention } from '@/api/services/incidents'
import type { Incident, StatutIncident } from '@/api/types'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import FenetreFlux, { type EtatFlux } from '@/components/FenetreFlux.vue'
import LigneListe from '@/components/LigneListe.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import PastilleStatut from '@/components/PastilleStatut.vue'
import { messageErreur, useChargement } from '@/composables/useChargement'
import { formaterDateHeure } from '@/utils/dates'
import { TYPES_INCIDENT } from '@/utils/libelles'
import { statutAffiche } from '@/utils/statuts'

const STATUTS: StatutIncident[] = ['RECU', 'PLANIFIE', 'RESOLU', 'CONFIRME', 'ROUVERT']
const filtre = ref<StatutIncident | ''>('')
const { donnee: incidents, chargement, erreur, vide, recharger } = useChargement(() => listerIncidentsRecus(filtre.value || undefined))
const retour = ref<{ type: 'succes' | 'erreur'; message: string } | null>(null)
const action = reactive({ incident: null as Incident | null, nature: 'PLANIFIER' as 'PLANIFIER' | 'RESOUDRE', reponse: '', date: '', erreur: null as string | null, etat: 'SAISIE' as EtatFlux, message: '' })

function ouvrir(incident: Incident, nature: 'PLANIFIER' | 'RESOUDRE') {
  Object.assign(action, { incident, nature, reponse: '', date: '', erreur: null, etat: 'SAISIE' })
}

async function valider() {
  if (!action.incident) return
  if (action.nature === 'PLANIFIER' && action.reponse.trim().length < 2) {
    action.erreur = 'Écrivez une réponse au locataire (ex. « intervention prévue demain »).'
    return
  }
  action.etat = 'EN_ATTENTE'
  try {
    if (action.nature === 'PLANIFIER') {
      // La date saisie est locale (Africa/Douala) ; elle est envoyée en UTC.
      await planifierIntervention(action.incident.id, action.reponse.trim(), action.date ? new Date(`${action.date}:00+01:00`).toISOString() : undefined)
    } else {
      await marquerResolu(action.incident.id, action.reponse.trim() || undefined)
    }
    action.etat = 'CONFIRME'
    await recharger()
  } catch (e) {
    action.message = messageErreur(e)
    action.etat = 'ECHEC'
  }
}

function details(i: Incident): string {
  const base = `Signalé le ${formaterDateHeure(i.dateSignalement)}${i.avecPhoto ? ' · avec photo' : ''}`
  return i.dateIntervention ? `${base} · intervention le ${formaterDateHeure(i.dateIntervention)}` : base
}
</script>

<template>
  <section>
    <h1>Incidents des locataires</h1>
    <label class="filtre">
      Statut
      <select v-model="filtre" @change="recharger">
        <option value="">Tous</option>
        <option v-for="s in STATUTS" :key="s" :value="s">{{ statutAffiche('incident', s).libelle }}</option>
      </select>
    </label>
    <MessageRetour v-if="retour" :type="retour.type" :message="retour.message" />
    <EtatChargement :chargement="chargement" :erreur="erreur" :vide="vide" message-vide="Aucun incident signalé." @reessayer="recharger">
      <ul class="liste">
        <LigneListe v-for="i in incidents" :key="i.id" :titre="TYPES_INCIDENT[i.type]" :details="details(i)">
          <span>{{ i.description }}</span>
          <span v-if="i.reponseBailleur" class="reponse">Votre réponse : {{ i.reponseBailleur }}</span>
          <template #pastille><PastilleStatut domaine="incident" :statut="i.statut" /></template>
          <template #action>
            <button v-if="i.statut === 'RECU' || i.statut === 'ROUVERT'" type="button" class="bouton" @click="ouvrir(i, 'PLANIFIER')">Répondre et planifier</button>
            <button v-if="i.statut === 'PLANIFIE'" type="button" class="bouton" @click="ouvrir(i, 'RESOUDRE')">Marquer résolu</button>
          </template>
        </LigneListe>
      </ul>
    </EtatChargement>

    <FenetreFlux :titre="action.nature === 'PLANIFIER' ? 'Répondre et planifier' : 'Marquer résolu'" :ouverte="action.incident !== null" :etat="action.etat" :message-erreur="action.message" @fermer="action.incident = null" @reessayer="action.etat = 'SAISIE'">
      <form novalidate @submit.prevent="valider">
        <ChampFormulaire id="reponseIncident" :libelle="action.nature === 'PLANIFIER' ? 'Réponse au locataire' : 'Message (facultatif)'" :obligatoire="action.nature === 'PLANIFIER'" :erreur="action.erreur">
          <textarea id="reponseIncident" v-model="action.reponse" maxlength="500" />
        </ChampFormulaire>
        <ChampFormulaire v-if="action.nature === 'PLANIFIER'" id="dateIntervention" libelle="Date de l’intervention (facultative)">
          <input id="dateIntervention" v-model="action.date" type="datetime-local" />
        </ChampFormulaire>
        <p v-if="action.nature === 'RESOUDRE'">Le locataire devra confirmer la résolution ou rouvrir l’incident.</p>
        <button type="submit" class="bouton">Confirmer</button>
      </form>
      <template #confirme><p>Le locataire est notifié.</p></template>
    </FenetreFlux>
  </section>
</template>

<style scoped>
.filtre { display: inline-flex; flex-direction: column; gap: 4px; font-weight: 600; margin-bottom: 16px; }
.reponse { font-style: italic; }
</style>
