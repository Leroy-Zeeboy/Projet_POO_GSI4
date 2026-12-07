<!--
  Avis des locataires sur un logement et son bailleur (EF-08, RG-17). L'auteur n'est jamais affiché.
  Le dépôt est réservé au locataire ayant un bail avec ce bailleur : le serveur en décide (RG-17).
-->
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { deposerAvis, listerAvis, signalerAvis } from '@/api/services/logements'
import type { Avis } from '@/api/types'
import EtatChargement from '@/components/EtatChargement.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import { messageErreur, useChargement } from '@/composables/useChargement'
import { formaterDate } from '@/utils/dates'

const props = defineProps<{ logementId: string; peutDeposer: boolean; peutSignaler: boolean }>()

const { donnee: synthese, chargement, erreur, recharger } = useChargement(() => listerAvis(props.logementId), () => false)
const saisie = reactive({ note: '4', commentaire: '' })
const retour = ref<{ type: 'succes' | 'erreur'; message: string } | null>(null)

const note = (n: number | null) => (n === null ? '—' : n.toLocaleString('fr-FR', { minimumFractionDigits: 1, maximumFractionDigits: 1 }))
const etoiles = (n: number) => '★'.repeat(n) + '☆'.repeat(5 - n)

async function publier() {
  if (!saisie.commentaire.trim()) {
    retour.value = { type: 'erreur', message: 'Le commentaire est obligatoire.' }
    return
  }
  try {
    await deposerAvis(props.logementId, Number(saisie.note), saisie.commentaire.trim())
    retour.value = { type: 'succes', message: 'Merci, votre avis est publié.' }
    saisie.commentaire = ''
    await recharger()
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
  }
}

async function signaler(avis: Avis) {
  const motif = window.prompt('Pourquoi signaler cet avis ?')?.trim()
  if (!motif) return
  try {
    await signalerAvis(avis.id, motif)
    retour.value = { type: 'succes', message: 'Avis signalé à l’administrateur.' }
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
  }
}
</script>

<template>
  <section class="avis" aria-labelledby="titre-avis">
    <h2 id="titre-avis">Avis des locataires</h2>
    <EtatChargement :chargement="chargement" :erreur="erreur" @reessayer="recharger">
      <template v-if="synthese">
        <p class="moyennes">
          <span>Logement : {{ note(synthese.noteMoyenneLogement) }} / 5 ({{ synthese.nombreAvisLogement }} avis)</span>
          <span>Bailleur : {{ note(synthese.noteMoyenneBailleur) }} / 5 ({{ synthese.nombreAvisBailleur }} avis)</span>
        </p>
        <p v-if="!synthese.avis.length">Aucun avis pour ce logement.</p>
        <ul v-else class="liste-avis">
          <li v-for="a in synthese.avis" :key="a.id">
            <p><span :aria-label="`${a.note} sur 5`" class="etoiles">{{ etoiles(a.note) }}</span> · Locataire vérifié · {{ formaterDate(a.creeLe) }}</p>
            <p>{{ a.commentaire }}</p>
            <button v-if="peutSignaler" type="button" class="bouton-discret" @click="signaler(a)">Signaler</button>
          </li>
        </ul>
      </template>
    </EtatChargement>
    <MessageRetour v-if="retour" :type="retour.type" :message="retour.message" />
    <form v-if="peutDeposer" class="carte depot" data-formulaire="avis" novalidate @submit.prevent="publier">
      <h3>Donner mon avis</h3>
      <p class="aide">Réservé aux locataires ayant un bail avec ce bailleur. Aucun numéro de téléphone.</p>
      <label for="note-avis">Note</label>
      <select id="note-avis" v-model="saisie.note">
        <option v-for="n in [5, 4, 3, 2, 1]" :key="n" :value="String(n)">{{ n }} / 5</option>
      </select>
      <label for="commentaire-avis">Commentaire</label>
      <textarea id="commentaire-avis" v-model="saisie.commentaire" maxlength="500" rows="3"></textarea>
      <button type="submit" class="bouton">Publier mon avis</button>
    </form>
  </section>
</template>

<style scoped>
.avis { display: grid; gap: 12px; margin-top: 24px; }
.moyennes { display: flex; gap: 16px; flex-wrap: wrap; font-weight: 600; }
.liste-avis { list-style: none; padding: 0; display: grid; gap: 12px; }
.liste-avis li { border-top: 1px solid var(--bordure, #d5e6db); padding-top: 8px; }
.etoiles { color: var(--accent, #f3c96b); letter-spacing: 1px; }
.depot { display: grid; gap: 8px; }
.depot select, .depot textarea { min-height: 44px; }
.aide { font-size: 0.9rem; opacity: 0.85; }
</style>
