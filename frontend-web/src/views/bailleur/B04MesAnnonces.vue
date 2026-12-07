<!-- B04 — Mes annonces (EF-12, EF-14). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink } from 'vue-router'
import { archiverLogement, listerMesAnnonces } from '@/api/services/logements'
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
      <RouterLink class="bouton" :to="{ name: 'B03' }">Publier un logement</RouterLink>
    </div>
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
</style>
