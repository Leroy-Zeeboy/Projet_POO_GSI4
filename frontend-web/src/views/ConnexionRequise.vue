<!-- Connexion requise ou accès refusé ; en mode bouchons, choix d'un profil de démonstration. -->
<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { configuration } from '@/config'
import { PROFILS_DEMO, useSession } from '@/stores/session'

const route = useRoute()
const router = useRouter()
const session = useSession()
const refus = computed(() => route.query.refus === '1')
const suite = computed(() => (typeof route.query.suite === 'string' ? route.query.suite : '/'))

async function choisir(roles: (typeof PROFILS_DEMO)[number]['roles']) {
  session.choisirProfilDemo(roles)
  await router.replace(suite.value)
}
</script>

<template>
  <section class="carte formulaire">
    <h1>{{ refus ? 'Accès refusé' : 'Connexion requise' }}</h1>
    <p v-if="refus">Votre profil ({{ session.statutProfil }}) ne donne pas accès à cette page.</p>
    <p v-else>Connectez-vous pour continuer.</p>
    <template v-if="configuration.bouchons">
      <p>Mode démonstration : choisissez un profil.</p>
      <div class="actions">
        <button v-for="profil in PROFILS_DEMO.slice(1)" :key="profil.libelle" type="button" class="bouton-discret" @click="choisir(profil.roles)">
          {{ profil.libelle }}
        </button>
      </div>
    </template>
    <button v-else type="button" class="bouton" @click="session.connecter(suite)">Se connecter</button>
    <p v-if="!session.connecte">Pas encore de compte ? <RouterLink :to="{ name: 'C01' }">Créer un compte</RouterLink></p>
  </section>
</template>
