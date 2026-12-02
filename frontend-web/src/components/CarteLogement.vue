<!-- Carte logement (E01, E15, B04). Version visiteur : ni adresse, ni équipements, ni caution. -->
<script setup lang="ts">
import { formaterFcfa, loyerAnnuel } from '@/utils/argent'

defineProps<{
  titre: string
  type: string
  distanceMinutes: number
  loyerMensuelFcfa: number
  verifie: boolean
  annuel?: boolean
}>()
</script>

<template>
  <article class="carte">
    <h3>{{ titre }}</h3>
    <p>{{ type }} · {{ distanceMinutes }} min du campus</p>
    <p>
      <strong>{{ formaterFcfa(annuel ? loyerAnnuel(loyerMensuelFcfa) : loyerMensuelFcfa) }}</strong>
      / {{ annuel ? 'an' : 'mois' }}
    </p>
    <span v-if="verifie">Vérifié</span>
  </article>
</template>
