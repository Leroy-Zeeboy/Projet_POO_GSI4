<!-- Retour de Keycloak : échange du code contre un jeton (PKCE). -->
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { lireSuite } from '@/api/auth'
import { useSession } from '@/stores/session'

const route = useRoute()
const router = useRouter()
const session = useSession()
const erreur = ref<string | null>(null)

onMounted(async () => {
  try {
    await session.terminerConnexion(String(route.query.code ?? ''), String(route.query.state ?? ''))
    await router.replace(lireSuite())
  } catch (e) {
    erreur.value = e instanceof Error ? e.message : 'Connexion impossible.'
  }
})
</script>

<template>
  <section class="carte">
    <p v-if="!erreur" role="status">Connexion en cours…</p>
    <div v-else role="alert">
      <p>{{ erreur }}</p>
      <button type="button" class="bouton" @click="session.connecter()">Réessayer</button>
    </div>
  </section>
</template>
