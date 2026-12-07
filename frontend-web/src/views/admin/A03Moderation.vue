<!-- A03 — Modération (EF-58, EF-60, RG-16). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { suspendreBailleur } from '@/api/services/comptes'
import { listerAnnoncesSignalees, suspendreAnnonce } from '@/api/services/logements'
import type { AnnonceSignalee } from '@/api/types'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import FenetreFlux, { type EtatFlux } from '@/components/FenetreFlux.vue'
import LigneListe from '@/components/LigneListe.vue'
import { messageErreur, useChargement } from '@/composables/useChargement'
import { formaterDateHeure } from '@/utils/dates'

const { donnee: signalees, chargement, erreur, vide, recharger } = useChargement(() => listerAnnoncesSignalees())
const action = reactive({ annonce: null as AnnonceSignalee | null, cible: 'ANNONCE' as 'ANNONCE' | 'BAILLEUR', motif: '', erreur: null as string | null, etat: 'SAISIE' as EtatFlux, message: '' })
const confirmation = ref('')

function ouvrir(annonce: AnnonceSignalee, cible: 'ANNONCE' | 'BAILLEUR') {
  Object.assign(action, { annonce, cible, motif: annonce.motif, erreur: null, etat: 'SAISIE' })
}

async function valider() {
  if (!action.annonce) return
  if (action.motif.trim().length < 3) {
    action.erreur = 'Le motif est obligatoire (3 caractères au moins).'
    return
  }
  action.etat = 'EN_ATTENTE'
  try {
    if (action.cible === 'BAILLEUR') {
      await suspendreBailleur(action.annonce.bailleurId, action.motif.trim())
      confirmation.value = `${action.annonce.nomBailleur} est suspendu : ses annonces sortent du catalogue, les baux en cours restent honorés.`
    } else {
      await suspendreAnnonce(action.annonce.logementId, action.motif.trim())
      confirmation.value = `Annonce « ${action.annonce.titre} » suspendue.`
    }
    action.etat = 'CONFIRME'
    await recharger()
  } catch (e) {
    action.message = messageErreur(e)
    action.etat = 'ECHEC'
  }
}
</script>

<template>
  <section>
    <h1>Modération</h1>
    <h2>Annonces signalées</h2>
    <EtatChargement :chargement="chargement" :erreur="erreur" :vide="vide" message-vide="Rien à modérer." @reessayer="recharger">
      <ul class="liste">
        <LigneListe v-for="a in signalees" :key="a.logementId" :titre="a.titre" :details="`Bailleur : ${a.nomBailleur} · ${a.nombreSignalements} signalement(s) · dernier le ${formaterDateHeure(a.signaleeLe)}`">
          <span>Motif : {{ a.motif }}</span>
          <template #pastille><span class="pastille-attente">À modérer</span></template>
          <template #action>
            <button type="button" class="bouton-discret" @click="ouvrir(a, 'ANNONCE')">Suspendre l’annonce</button>
            <button type="button" class="bouton-danger" @click="ouvrir(a, 'BAILLEUR')">Suspendre le bailleur</button>
          </template>
        </LigneListe>
      </ul>
    </EtatChargement>

    <FenetreFlux :titre="action.cible === 'BAILLEUR' ? 'Suspendre le bailleur' : 'Suspendre l’annonce'" :ouverte="action.annonce !== null" :etat="action.etat" :message-erreur="action.message" @fermer="action.annonce = null" @reessayer="action.etat = 'SAISIE'">
      <form novalidate @submit.prevent="valider">
        <p v-if="action.cible === 'BAILLEUR'">Toutes les annonces de {{ action.annonce?.nomBailleur }} seront retirées du catalogue. Les baux en cours restent honorés. Action tracée au journal d’audit.</p>
        <ChampFormulaire id="motifModeration" libelle="Motif" obligatoire :erreur="action.erreur">
          <textarea id="motifModeration" v-model="action.motif" maxlength="500" />
        </ChampFormulaire>
        <button type="submit" class="bouton-danger">Confirmer la suspension</button>
      </form>
      <template #confirme><p>{{ confirmation }}</p></template>
    </FenetreFlux>
  </section>
</template>

<style scoped>
.pastille-attente { display: inline-block; padding: 2px 10px; border-radius: 999px; font-size: 0.85rem; font-weight: 600; background: var(--pastille-attente-fond); color: var(--pastille-attente-texte); }
</style>
