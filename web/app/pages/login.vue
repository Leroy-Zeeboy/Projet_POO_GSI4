<script setup lang="ts">
const { login, isLoading } = useAuth()

const handleLogin = async () => {
  await login({ redirectUri: window.location.origin })
}

const handleLoginGuichetier = async () => {
  await login({ redirectUri: window.location.origin + '/backoffice' })
}

const handleLoginControleur = async () => {
  await login({ redirectUri: window.location.origin + '/controleur' })
}

const handleLoginChauffeur = async () => {
  await login({ redirectUri: window.location.origin + '/chauffeur' })
}
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-gray-50 py-12 px-4 sm:px-6 lg:px-8">
    <div class="max-w-md w-full space-y-8 card p-8">
      <div class="text-center">
        <h1 class="text-3xl font-bold text-blue-600">VoyageCam</h1>
        <p class="mt-2 text-gray-600">Billetterie & Embarquement Transport Interurbain</p>
      </div>

      <div class="space-y-4">
        <button
          @click="handleLogin"
          :disabled="isLoading"
          class="btn-primary w-full py-3 text-lg"
        >
          <span v-if="isLoading" class="flex items-center justify-center gap-2">
            <svg class="animate-spin h-5 w-5" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" fill="none"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            Connexion en cours...
          </span>
          <span v-else>Connexion Voyageur</span>
        </button>

        <hr class="relative">
        <p class="text-sm text-gray-500 text-center">Ou se connecter en tant que :</p>

        <button
          @click="handleLoginGuichetier"
          :disabled="isLoading"
          class="btn-secondary w-full"
        >
          Guichetier / Admin Agence
        </button>

        <button
          @click="handleLoginControleur"
          :disabled="isLoading"
          class="btn-secondary w-full"
        >
          Contrôleur
        </button>

        <button
          @click="handleLoginChauffeur"
          :disabled="isLoading"
          class="btn-secondary w-full"
        >
          Chauffeur
        </button>
      </div>

      <div class="text-center text-sm text-gray-500">
        <p>Utilisateurs de test : voyageur1 / controleur1 / chauffeur1 / admin1</p>
        <p class="mt-1">Mot de passe : test123</p>
      </div>
    </div>
  </div>
</template>