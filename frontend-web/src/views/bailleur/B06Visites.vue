<!-- B06 — Visites (EF-25, EF-26, RG-04). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { deciderVisite, listerVisitesRecues } from '@/api/services/bail'
import type { Creneau, DecisionVisite, StatutVisite, Visite } from '@/api/types'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import FenetreFlux, { type EtatFlux } from '@/components/FenetreFlux.vue'
import LigneListe from '@/components/LigneListe.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import PastilleStatut from '@/components/PastilleStatut.vue'
import { messageErreur, useChargement } from '@/composables/useChargement'
import { aujourdhuiDouala, formaterDate } from '@/utils/dates'
import { CRENEAUX } from '@/utils/libelles'
import { statutAffiche } from '@/utils/statuts'

const STATUTS: StatutVisite[] = ['EN_ATTENTE', 'CONFIRMEE', 'REPORTEE', 'REFUSEE']
const filtre = ref<StatutVisite | ''>('')
const { donnee: visites, chargement, erreur, vide, recharger } = useChargement(() => listerVisitesRecues(filtre.value || undefined))
const retour = ref<{ type: 'succes' | 'erreur'; message: string } | null>(null)
const report = reactive({ visite: null as Visite | null, etat: 'SAISIE' as EtatFlux, date: '', creneau: 'H09_11' as Creneau, erreur: null as string | null, message: '' })

const MESSAGES: Record<DecisionVisite['decision'], string> = { CONFIRMER: 'Visite confirmée.', REPORTER: 'Visite reportée.', REFUSER: 'Visite refusée.' }

function details(v: Visite): string {
  const base = `${formaterDate(v.date)} · ${CRENEAUX[v.creneau]}`
  return v.dateReportee && v.creneauReporte ? `${base} → reportée au ${formaterDate(v.dateReportee)} · ${CRENEAUX[v.creneauReporte]}` : base
}

async function decider(visite: Visite, decision: DecisionVisite) {
  try {
    await deciderVisite(visite.id, decision)
    retour.value = { type: 'succes', message: `${visite.titreLogement} : ${MESSAGES[decision.decision]}` }
    await recharger()
    return true
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
    return false
  }
}

function ouvrirReport(visite: Visite) {
  Object.assign(report, { visite, etat: 'SAISIE', date: '', creneau: visite.creneau, erreur: null })
}

async function reporter() {
  if (!report.visite) return
  if (!report.date || report.date < aujourdhuiDouala()) {
    report.erreur = 'Choisissez une nouvelle date à partir d’aujourd’hui.'
    return
  }
  report.etat = 'EN_ATTENTE'
  const ok = await decider(report.visite, { decision: 'REPORTER', nouvelleDate: report.date, nouveauCreneau: report.creneau })
  report.etat = ok ? 'CONFIRME' : 'ECHEC'
  report.message = retour.value?.message ?? ''
}
</script>

<template>
  <section>
    <h1>Demandes de visite</h1>
    <label class="filtre">
      Statut
      <select v-model="filtre" @change="recharger">
        <option value="">Toutes</option>
        <option v-for="s in STATUTS" :key="s" :value="s">{{ statutAffiche('visite', s).libelle }}</option>
      </select>
    </label>
    <MessageRetour v-if="retour" :type="retour.type" :message="retour.message" />
    <EtatChargement :chargement="chargement" :erreur="erreur" :vide="vide" message-vide="Aucune demande de visite." @reessayer="recharger">
      <ul class="liste">
        <LigneListe v-for="visite in visites" :key="visite.id" :titre="visite.titreLogement" :details="details(visite)">
          <template #pastille><PastilleStatut domaine="visite" :statut="visite.statut" /></template>
          <template v-if="visite.statut === 'EN_ATTENTE' || visite.statut === 'REPORTEE'" #action>
            <button type="button" class="bouton" @click="decider(visite, { decision: 'CONFIRMER' })">Confirmer</button>
            <button type="button" class="bouton-discret" @click="ouvrirReport(visite)">Reporter</button>
            <button type="button" class="bouton-danger" @click="decider(visite, { decision: 'REFUSER' })">Refuser</button>
          </template>
        </LigneListe>
      </ul>
    </EtatChargement>

    <FenetreFlux titre="Reporter la visite" :ouverte="report.visite !== null" :etat="report.etat" :message-erreur="report.message" @fermer="report.visite = null" @reessayer="report.etat = 'SAISIE'">
      <form novalidate @submit.prevent="reporter">
        <ChampFormulaire id="nouvelleDate" libelle="Nouvelle date" obligatoire :erreur="report.erreur">
          <input id="nouvelleDate" v-model="report.date" type="date" :min="aujourdhuiDouala()" required />
        </ChampFormulaire>
        <fieldset>
          <legend>Nouveau créneau</legend>
          <div class="choix">
            <label v-for="(libelle, code) in CRENEAUX" :key="code"><input v-model="report.creneau" type="radio" name="nouveauCreneau" :value="code" /> {{ libelle }}</label>
          </div>
        </fieldset>
        <button type="submit" class="bouton">Proposer ce créneau</button>
      </form>
      <template #confirme><p>Nouveau créneau envoyé à l’étudiant.</p></template>
    </FenetreFlux>
  </section>
</template>

<style scoped>
.filtre { display: inline-flex; flex-direction: column; gap: 4px; font-weight: 600; margin-bottom: 16px; }
</style>
