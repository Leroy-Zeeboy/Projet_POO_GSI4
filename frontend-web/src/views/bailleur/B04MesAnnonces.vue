<!-- B04 — Mes annonces (EF-12, EF-14, EF-16). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { archiverLogement, dupliquerLogement, listerMesAnnonces, modifierLoyersEnLot } from '@/api/services/logements'
import type { ResumeAnnonce, StatutAnnonce } from '@/api/types'
import EtatChargement from '@/components/EtatChargement.vue'
import LigneListe from '@/components/LigneListe.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import PastilleStatut from '@/components/PastilleStatut.vue'
import { messageErreur, useChargement } from '@/composables/useChargement'
import { formaterFcfa } from '@/utils/argent'
import { TYPES_LOGEMENT, libelleCampus } from '@/utils/libelles'
import { statutAffiche } from '@/utils/statuts'

const STATUTS: StatutAnnonce[] = ['PUBLIEE', 'RESERVEE', 'LOUEE', 'ARCHIVEE', 'SUSPENDUE']
const filtre = ref<StatutAnnonce | ''>('')
const { donnee: annonces, chargement, erreur, vide, recharger } = useChargement(() => listerMesAnnonces(filtre.value || undefined))
const retour = ref<{ type: 'succes' | 'erreur'; message: string } | null>(null)

async function dupliquer(annonce: ResumeAnnonce) {
  try {
    await dupliquerLogement(annonce.id)
    retour.value = { type: 'succes', message: 'Annonce dupliquée. Ajoutez au moins une photo pour la publier au catalogue.' }
    await recharger()
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
  }
}

// EF-16 : loyers en lot. Seules les annonces modifiables (ni louées ni archivées) sont proposées.
const enLot = ref(false)
const nouveauxLoyers = ref<Record<string, string>>({})
const modifiables = computed(() => (annonces.value ?? []).filter((a) => a.statut === 'PUBLIEE' || a.statut === 'SUSPENDUE'))

function ouvrirLoyers() {
  nouveauxLoyers.value = Object.fromEntries(modifiables.value.map((a) => [a.id, String(a.loyerMensuelFcfa)]))
  enLot.value = true
}

async function enregistrerLoyers() {
  const loyers = modifiables.value
    .filter((a) => Number(nouveauxLoyers.value[a.id]) !== a.loyerMensuelFcfa)
    .map((a) => ({ logementId: a.id, loyerMensuelFcfa: Number(nouveauxLoyers.value[a.id]) }))
  if (loyers.some((l) => !Number.isInteger(l.loyerMensuelFcfa) || l.loyerMensuelFcfa < 1000)) {
    retour.value = { type: 'erreur', message: 'Chaque loyer mensuel doit être un nombre entier d’au moins 1 000 FCFA.' }
    return
  }
  if (!loyers.length) {
    enLot.value = false
    return
  }
  try {
    await modifierLoyersEnLot(loyers)
    retour.value = { type: 'succes', message: 'Loyers mis à jour. Les baux déjà signés gardent leur loyer.' }
    enLot.value = false
    await recharger()
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
  }
}

async function archiver(annonce: ResumeAnnonce) {
  if (!window.confirm(`Archiver « ${annonce.titre} » ? Elle sortira du catalogue.`)) return
  try {
    await archiverLogement(annonce.id)
    retour.value = { type: 'succes', message: 'Annonce archivée.' }
    await recharger()
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
  }
}
</script>

<template>
  <section>
    <div class="entete">
      <h1>Mes annonces</h1>
      <div class="actions">
        <button v-if="modifiables.length > 1 && !enLot" type="button" class="bouton-discret" data-action="loyers-en-lot" @click="ouvrirLoyers">Modifier les loyers en lot</button>
        <RouterLink class="bouton" :to="{ name: 'B03' }">Publier un logement</RouterLink>
      </div>
    </div>
    <form v-if="enLot" class="carte lot" data-formulaire="loyers" novalidate @submit.prevent="enregistrerLoyers" @keydown.esc="enLot = false">
      <h2>Loyers mensuels (FCFA)</h2>
      <label v-for="a in modifiables" :key="a.id" class="ligne-loyer">
        <span>{{ a.titre }}</span>
        <input v-model="nouveauxLoyers[a.id]" data-loyer type="number" min="1000" step="500" inputmode="numeric" />
        <span class="annuel">{{ Number(nouveauxLoyers[a.id]) >= 1000 ? `${formaterFcfa(Number(nouveauxLoyers[a.id]) * 12)} / an` : '' }}</span>
      </label>
      <div class="actions">
        <button type="button" class="bouton-discret" @click="enLot = false">Annuler</button>
        <button type="submit" class="bouton">Enregistrer les loyers</button>
      </div>
    </form>
    <label class="filtre">
      Statut
      <select v-model="filtre" @change="recharger">
        <option value="">Tous</option>
        <option v-for="s in STATUTS" :key="s" :value="s">{{ statutAffiche('annonce', s).libelle }}</option>
      </select>
    </label>
    <MessageRetour v-if="retour" :type="retour.type" :message="retour.message" />
    <EtatChargement :chargement="chargement" :erreur="erreur" :vide="vide" message-vide="Aucune annonce. Publiez votre premier logement." @reessayer="recharger">
      <ul class="liste">
        <LigneListe
          v-for="annonce in annonces"
          :key="annonce.id"
          :titre="annonce.titre"
          :details="`${TYPES_LOGEMENT[annonce.type]} · ${libelleCampus(annonce.campus)} · ${formaterFcfa(annonce.loyerMensuelFcfa)} / mois · ${formaterFcfa(annonce.loyerAnnuelFcfa)} / an`"
        >
          <span class="places">{{ annonce.placesRestantes }} place(s) restante(s)<span v-if="!annonce.vignette"> · sans photo, absente du catalogue</span></span>
          <template #pastille><PastilleStatut domaine="annonce" :statut="annonce.statut" /></template>
          <template #action>
            <button v-if="annonce.statut !== 'ARCHIVEE'" type="button" class="bouton-discret" data-action="dupliquer" @click="dupliquer(annonce)">Dupliquer</button>
            <button v-if="annonce.statut === 'PUBLIEE'" type="button" class="bouton-discret" @click="archiver(annonce)">Archiver</button>
          </template>
        </LigneListe>
      </ul>
    </EtatChargement>
  </section>
</template>

<style scoped>
.entete { display: flex; justify-content: space-between; align-items: center; gap: 12px; flex-wrap: wrap; }
.filtre { display: inline-flex; flex-direction: column; gap: 4px; font-weight: 600; margin-bottom: 16px; }
.places { font-size: 0.9rem; opacity: 0.85; }
.actions { display: flex; gap: 8px; flex-wrap: wrap; align-items: center; }
.lot { display: grid; gap: 12px; margin-bottom: 16px; }
.ligne-loyer { display: grid; grid-template-columns: 1fr 140px 140px; gap: 8px; align-items: center; }
.ligne-loyer input { min-height: 44px; }
.annuel { font-size: 0.9rem; opacity: 0.85; }
@media (max-width: 600px) { .ligne-loyer { grid-template-columns: 1fr; } }
</style>
