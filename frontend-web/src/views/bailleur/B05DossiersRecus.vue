<!-- B05 — Dossiers reçus (EF-28, EF-29). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { deciderDossier, listerDossiersRecus } from '@/api/services/bail'
import type { DecisionDossier, DossierRecu, StatutDossier } from '@/api/types'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import FenetreFlux, { type EtatFlux } from '@/components/FenetreFlux.vue'
import LigneListe from '@/components/LigneListe.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import PastilleStatut from '@/components/PastilleStatut.vue'
import { messageErreur, useChargement } from '@/composables/useChargement'
import { formaterDate, formaterDateHeure } from '@/utils/dates'
import { statutAffiche } from '@/utils/statuts'

const STATUTS: StatutDossier[] = ['DEPOSE', 'PIECES_DEMANDEES', 'ACCEPTE', 'REFUSE', 'BAIL_PREPARE']
const filtre = ref<StatutDossier | ''>('')
const { donnee: dossiers, chargement, erreur, vide, recharger } = useChargement(() => listerDossiersRecus(filtre.value || undefined))
const retour = ref<{ type: 'succes' | 'erreur'; message: string } | null>(null)
const decision = reactive({ dossier: null as DossierRecu | null, choix: 'ACCEPTER' as DecisionDossier['decision'], motif: '', erreur: null as string | null, etat: 'SAISIE' as EtatFlux, message: '' })

const aTraiter = (d: DossierRecu) => d.statut === 'DEPOSE' || d.statut === 'PIECES_DEMANDEES'

function ouvrir(dossier: DossierRecu, choix: DecisionDossier['decision']) {
  Object.assign(decision, { dossier, choix, motif: '', erreur: null, etat: 'SAISIE' })
}

async function valider() {
  if (!decision.dossier) return
  // Prudence : un refus ou une demande de pièces est toujours motivé pour l'étudiant.
  if (decision.choix !== 'ACCEPTER' && !decision.motif.trim()) {
    decision.erreur = 'Indiquez un motif pour l’étudiant.'
    return
  }
  decision.etat = 'EN_ATTENTE'
  try {
    await deciderDossier(decision.dossier.id, { decision: decision.choix, motif: decision.motif.trim() || undefined })
    decision.etat = 'CONFIRME'
    await recharger()
  } catch (e) {
    decision.message = messageErreur(e)
    decision.etat = 'ECHEC'
  }
}

const TITRES: Record<DecisionDossier['decision'], string> = { ACCEPTER: 'Accepter le dossier', REFUSER: 'Refuser le dossier', DEMANDER_PIECES: 'Demander des pièces' }
</script>

<template>
  <section>
    <h1>Dossiers reçus</h1>
    <label class="filtre">
      Statut
      <select v-model="filtre" @change="recharger">
        <option value="">Tous</option>
        <option v-for="s in STATUTS" :key="s" :value="s">{{ statutAffiche('dossier', s).libelle }}</option>
      </select>
    </label>
    <MessageRetour v-if="retour" :type="retour.type" :message="retour.message" />
    <EtatChargement :chargement="chargement" :erreur="erreur" :vide="vide" message-vide="Aucun dossier reçu." @reessayer="recharger">
      <ul class="liste">
        <LigneListe v-for="d in dossiers" :key="d.id" :titre="`${d.nomEtudiant} — ${d.titreLogement}`" :details="`Déposé le ${formaterDateHeure(d.deposeLe)} · entrée souhaitée le ${formaterDate(d.dateEntreeSouhaitee)}`">
          <span>Téléphone de l’étudiant : {{ d.contactEtudiant }}</span>
          <span v-if="d.message">« {{ d.message }} »</span>
          <span v-if="d.motifDecision">Motif : {{ d.motifDecision }}</span>
          <template #pastille><PastilleStatut domaine="dossier" :statut="d.statut" /></template>
          <template #action>
            <template v-if="aTraiter(d)">
              <button type="button" class="bouton" @click="ouvrir(d, 'ACCEPTER')">Accepter</button>
              <button type="button" class="bouton-discret" @click="ouvrir(d, 'DEMANDER_PIECES')">Demander des pièces</button>
              <button type="button" class="bouton-danger" @click="ouvrir(d, 'REFUSER')">Refuser</button>
            </template>
            <RouterLink v-else-if="d.statut === 'ACCEPTE'" class="bouton" :to="{ name: 'B07', query: { dossierId: d.id } }">Préparer le bail</RouterLink>
          </template>
        </LigneListe>
      </ul>
    </EtatChargement>

    <FenetreFlux :titre="TITRES[decision.choix]" :ouverte="decision.dossier !== null" :etat="decision.etat" :message-erreur="decision.message" @fermer="decision.dossier = null" @reessayer="decision.etat = 'SAISIE'">
      <form novalidate @submit.prevent="valider">
        <p>{{ decision.dossier?.nomEtudiant }} — {{ decision.dossier?.titreLogement }}</p>
        <ChampFormulaire id="motifDossier" :libelle="decision.choix === 'ACCEPTER' ? 'Message (facultatif)' : 'Motif'" :obligatoire="decision.choix !== 'ACCEPTER'" :erreur="decision.erreur">
          <textarea id="motifDossier" v-model="decision.motif" maxlength="500" />
        </ChampFormulaire>
        <button type="submit" class="bouton">Confirmer</button>
      </form>
      <template #confirme><p>Décision enregistrée. L’étudiant est notifié.</p></template>
    </FenetreFlux>
  </section>
</template>

<style scoped>
.filtre { display: inline-flex; flex-direction: column; gap: 4px; font-weight: 600; margin-bottom: 16px; }
</style>
