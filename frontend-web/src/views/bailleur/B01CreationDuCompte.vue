<!-- B01 — Création du compte (EF-05). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { RouterLink, useRouter } from 'vue-router'
import type { CompteBailleur } from '@/api/types'
import EtatChargement from '@/components/EtatChargement.vue'
import FormulaireCompteBailleur from '@/components/FormulaireCompteBailleur.vue'
import { useChargement } from '@/composables/useChargement'
import { useCompteBailleur } from '@/stores/compteBailleur'
import { useSession } from '@/stores/session'

const compteBailleur = useCompteBailleur()
const session = useSession()
const router = useRouter()
const { chargement, erreur, recharger } = useChargement(() => compteBailleur.charger(), () => false)

async function enregistre(compte: CompteBailleur) {
  compteBailleur.definir(compte)
  const cible = router.resolve({ name: 'B02' }).fullPath
  if (session.a('BAILLEUR') || (await session.devenirBailleur(cible))) await router.push(cible)
}
</script>

<template>
  <section>
    <h1>Création du compte bailleur</h1>
    <EtatChargement :chargement="chargement" :erreur="erreur" @reessayer="recharger">
      <div v-if="session.a('ETUDIANT_INSCRIT')" class="carte" role="alert">
        <p>Un étudiant inscrit ne peut pas ouvrir de compte bailleur. Utilisez un autre compte.</p>
      </div>
      <div v-else-if="compteBailleur.compte" class="carte">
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
