<!-- B01 — Création du compte (EF-05). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { RouterLink, useRouter } from 'vue-router'
import type { CompteBailleur } from '@/api/types'
import EtatChargement from '@/components/EtatChargement.vue'
import FormulaireCompteBailleur from '@/components/FormulaireCompteBailleur.vue'
import { useChargement } from '@/composables/useChargement'
import { useCompteBailleur } from '@/stores/compteBailleur'

const compteBailleur = useCompteBailleur()
const router = useRouter()
const { chargement, erreur, recharger } = useChargement(() => compteBailleur.charger(), () => false)

async function enregistre(compte: CompteBailleur) {
  compteBailleur.definir(compte)
  await router.push({ name: 'B02' })
}
</script>

<template>
  <section>
    <h1>Création du compte bailleur</h1>
    <EtatChargement :chargement="chargement" :erreur="erreur" @reessayer="recharger">
      <div v-if="compteBailleur.compte" class="carte">
        <p>Votre compte bailleur existe déjà.</p>
        <RouterLink class="bouton" :to="{ name: 'B02' }">Voir le statut de vérification</RouterLink>
      </div>
      <template v-else>
        <p>Vos pièces sont vérifiées par l’administrateur avant toute publication. Champs marqués * obligatoires.</p>
        <FormulaireCompteBailleur mode="creation" @enregistre="enregistre" />
      </template>
    </EtatChargement>
  </section>
</template>
