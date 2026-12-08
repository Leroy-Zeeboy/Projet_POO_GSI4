<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { configuration } from '@/config'
import { useTheme } from '@/stores/theme'
import { PROFILS_DEMO, useSession } from '@/stores/session'

const theme = useTheme()
const session = useSession()
const router = useRouter()
onMounted(() => theme.choisir(theme.theme))

const profilDemo = computed({
  get: () => PROFILS_DEMO.findIndex((p) => p.roles.join(',') === session.roles.join(',')),
  set: (index: number) => {
    session.choisirProfilDemo(PROFILS_DEMO[index]?.roles ?? [])
    void router.push('/')
  },
})
</script>

<template>
  <a class="sr-only" href="#contenu">Aller au contenu</a>
  <header class="barre">
    <RouterLink to="/" class="logo">LogeCampus</RouterLink>
    <nav aria-label="Navigation principale">
      <RouterLink to="/catalogue">Catalogue</RouterLink>
      <RouterLink v-if="session.a('BAILLEUR')" to="/bailleur">Espace bailleur</RouterLink>
      <RouterLink v-if="session.a('ADMIN')" to="/admin">Administration</RouterLink>
      <RouterLink v-if="session.a('GESTIONNAIRE_CITE')" to="/cite">Cité</RouterLink>
    </nav>
    <span class="espace" />
    <div class="profil">
      <span class="badge" :class="{ 'badge-accent': session.a('ETUDIANT_INSCRIT') }" aria-label="Statut du profil">{{ session.statutProfil }}</span>
      <label v-if="configuration.bouchons" class="sr-only" for="profil-demo">Profil de démonstration</label>
      <select v-if="configuration.bouchons" id="profil-demo" v-model="profilDemo" title="Profil de démonstration (bouchons)">
        <option v-for="(profil, index) in PROFILS_DEMO" :key="profil.libelle" :value="index">{{ profil.libelle }}</option>
      </select>
      <template v-else>
        <button v-if="session.connecte" type="button" class="bouton-discret" @click="session.deconnecter()">Se déconnecter</button>
        <template v-else>
          <RouterLink class="bouton-discret" :to="{ name: 'C01' }">Créer un compte</RouterLink>
          <button type="button" class="bouton" @click="session.connecter()">Se connecter</button>
        </template>
      </template>
      <button type="button" class="bouton-discret" aria-label="Changer de thème (clair ou sombre)" @click="theme.basculer()">Thème</button>
    </div>
  </header>
  <main id="contenu" class="contenu" tabindex="-1">
    <RouterView />
  </main>
</template>
