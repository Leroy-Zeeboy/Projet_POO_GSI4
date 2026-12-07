<!--
  Carte logement (E01, E15, B04 ; documentation/interfaces.md, section 5).
  Version visiteur : titre, type, distance, loyer et badge seulement (EF-01) ;
  ni adresse, ni équipements, ni caution, ni coordonnée du bailleur (RG-02).
-->
<script setup lang="ts">
import { formaterFcfa, loyerAnnuel } from '@/utils/argent'

withDefaults(
  defineProps<{
    titre: string
    type: string
    distanceMinutes: number
    loyerMensuelFcfa: number
    verifie: boolean
    annuel?: boolean
    visiteDisponible?: boolean
    placesRestantes?: number
    /** Absent : le cœur n'est pas affiché (visiteur). */
    favori?: boolean
  }>(),
  { annuel: false, visiteDisponible: false, placesRestantes: undefined, favori: undefined },
)

const emit = defineEmits<{ basculerFavori: [] }>()
</script>

<template>
  <article class="carte carte-logement">
    <header class="entete">
      <h3>{{ titre }}</h3>
      <button
        v-if="favori !== undefined"
        type="button"
        class="coeur"
        :aria-pressed="favori"
        :aria-label="favori ? 'Retirer des favoris' : 'Ajouter aux favoris'"
        @click="emit('basculerFavori')"
      >
        {{ favori ? '♥' : '♡' }}
      </button>
    </header>
    <p>{{ type }} · {{ distanceMinutes }} min du campus</p>
    <p>
      <strong>{{ formaterFcfa(annuel ? loyerAnnuel(loyerMensuelFcfa) : loyerMensuelFcfa) }}</strong>
      / {{ annuel ? 'an' : 'mois' }}
    </p>
    <p class="badges">
      <span v-if="verifie" class="badge">Vérifié</span>
      <span v-if="visiteDisponible" class="badge">Visite disponible</span>
      <span v-if="placesRestantes !== undefined" class="badge badge-accent">
        {{ placesRestantes }} {{ placesRestantes > 1 ? 'places restantes' : 'place restante' }}
      </span>
    </p>
    <slot />
  </article>
</template>

<style scoped>
.entete { display: flex; justify-content: space-between; align-items: start; gap: 8px; }
.entete h3 { margin: 0; }
.coeur { min-width: 44px; min-height: 44px; border: 0; background: transparent; color: var(--vert); font-size: 1.4rem; cursor: pointer; }
.badges { display: flex; gap: 6px; flex-wrap: wrap; }
</style>
