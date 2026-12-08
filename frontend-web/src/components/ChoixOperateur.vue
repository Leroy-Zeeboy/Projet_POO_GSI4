<!-- Choix de l'opérateur Mobile Money et du numéro payeur (E02, E04). -->
<script setup lang="ts">
import type { Operateur } from '@/api/types'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import { OPERATEURS } from '@/utils/libelles'

defineProps<{ erreurNumero?: string | null }>()
const operateur = defineModel<Operateur>('operateur', { required: true })
const numero = defineModel<string>('numero', { required: true })
</script>

<template>
  <fieldset>
    <legend>Opérateur</legend>
    <div class="choix">
      <label v-for="(libelle, code) in OPERATEURS" :key="code"><input v-model="operateur" type="radio" name="operateur" :value="code" /> {{ libelle }}</label>
    </div>
  </fieldset>
  <ChampFormulaire id="numeroPayeur" libelle="Numéro Mobile Money" obligatoire aide="Exemple : 677123456" :erreur="erreurNumero">
    <input id="numeroPayeur" v-model="numero" type="tel" inputmode="numeric" autocomplete="tel" required aria-describedby="numeroPayeur-aide" />
  </ChampFormulaire>
</template>
