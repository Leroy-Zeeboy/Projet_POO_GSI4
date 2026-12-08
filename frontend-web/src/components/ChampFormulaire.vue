<!--
  Champ avec validation : étiquette, aide, état obligatoire manquant ou erreur serveur.
  Le champ réel est passé en slot et reçoit l'identifiant `id` et `aria-describedby`.
-->
<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{ id: string; libelle: string; erreur?: string | null; aide?: string; obligatoire?: boolean }>(), {
  erreur: null,
  aide: undefined,
  obligatoire: false,
})

const decrit = computed(() => [props.aide ? `${props.id}-aide` : null, props.erreur ? `${props.id}-erreur` : null].filter(Boolean).join(' ') || undefined)
</script>

<template>
  <div class="champ" :class="{ 'champ-erreur': erreur }">
    <label :for="id">{{ libelle }}<span v-if="obligatoire" aria-hidden="true"> *</span></label>
    <slot :id="id" :decrit="decrit" :invalide="!!erreur" />
    <small v-if="aide" :id="`${id}-aide`" class="aide">{{ aide }}</small>
    <small v-if="erreur" :id="`${id}-erreur`" class="message-erreur" role="alert">{{ erreur }}</small>
  </div>
</template>

<style scoped>
.champ { display: flex; flex-direction: column; gap: 4px; margin-bottom: 14px; }
label { font-weight: 600; }
.aide { opacity: 0.8; }
.message-erreur { color: var(--erreur); font-weight: 600; }
.champ-erreur :slotted(input), .champ-erreur :slotted(select), .champ-erreur :slotted(textarea) { border-color: var(--erreur); }
</style>
