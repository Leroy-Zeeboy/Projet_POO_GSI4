<!-- A04 — Tableau de bord (EF-59). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { computed } from 'vue'
import { lireStatistiques } from '@/api/services/statistiques'
import EtatChargement from '@/components/EtatChargement.vue'
import { useChargement } from '@/composables/useChargement'
import { formaterFcfa } from '@/utils/argent'
import { libelleCampus } from '@/utils/libelles'

const { donnee: stats, chargement, erreur, recharger } = useChargement(() => lireStatistiques(), () => false)

const loyerMax = computed(() => Math.max(1, ...(stats.value?.loyersMoyensParCampus.map((l) => l.loyerMoyenFcfa) ?? [])))

function delai(minutes?: number): string {
  if (minutes === undefined) return '—'
  if (minutes < 60) return `${minutes} min`
  const heures = Math.round(minutes / 60)
  return heures < 48 ? `${heures} h` : `${Math.round(heures / 24)} j`
}
</script>

<template>
  <section>
    <h1>Tableau de bord</h1>
    <EtatChargement :chargement="chargement" :erreur="erreur" @reessayer="recharger">
      <template v-if="stats">
        <div class="grille indicateurs">
          <div class="carte"><p>Taux d’occupation</p><p class="valeur">{{ stats.tauxOccupationPourcent }} %</p></div>
          <div class="carte"><p>Incidents ouverts</p><p class="valeur">{{ stats.incidentsOuverts }}</p></div>
          <div class="carte"><p>Délai moyen de résolution</p><p class="valeur">{{ delai(stats.delaiMoyenResolutionMinutes) }}</p></div>
        </div>
        <h2>Loyer mensuel moyen par campus</h2>
        <p v-if="!stats.loyersMoyensParCampus.length">Aucune annonce.</p>
        <table v-else>
          <caption class="sr-only">Loyer mensuel moyen par campus</caption>
          <thead><tr><th scope="col">Campus</th><th scope="col">Loyer moyen</th><th scope="col"><span class="sr-only">Comparaison</span></th></tr></thead>
          <tbody>
            <tr v-for="l in stats.loyersMoyensParCampus" :key="l.campus">
              <td>{{ libelleCampus(l.campus) }}</td>
              <td>{{ formaterFcfa(l.loyerMoyenFcfa) }}</td>
              <td class="cellule-barre" aria-hidden="true"><span class="barre-valeur" :style="{ width: `${(l.loyerMoyenFcfa * 100) / loyerMax}%` }" /></td>
            </tr>
          </tbody>
        </table>
      </template>
    </EtatChargement>
  </section>
</template>

<style scoped>
.valeur { font-size: 1.8rem; font-weight: 700; color: var(--vert); margin: 0; }
.cellule-barre { width: 40%; }
.barre-valeur { display: block; height: 12px; border-radius: 6px; background: var(--vert); }
h2 { margin-top: 24px; }
</style>
