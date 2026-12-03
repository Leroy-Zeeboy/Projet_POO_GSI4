// Keycloak initialization plugin - runs on client side only
export default defineNuxtPlugin(async (nuxtApp) => {
  // Only run on client side
  if (import.meta.server) return

  const { initKeycloak } = useAuth()

  // Initialize Keycloak on app start
  await initKeycloak()

  // Listen for Keycloak events
  const { state } = useAuth()

  if (state.value.keycloak) {
    state.value.keycloak.onAuthRefreshSuccess = () => {
      const { updateTokens } = useAuth()
      updateTokens()
    }

    state.value.keycloak.onAuthRefreshError = async () => {
      const { logout } = useAuth()
      const authStore = useAuthStore()
      await logout()
      authStore.clearUser()
      await nuxtApp.runWithContext(() => navigateTo('/login'))
    }

    state.value.keycloak.onTokenExpired = async () => {
      try {
        const refreshed = await state.value.keycloak?.updateToken(30)
        if (refreshed) {
          const { updateTokens } = useAuth()
          updateTokens()
        } else {
          const { logout } = useAuth()
          const authStore = useAuthStore()
          await logout()
          authStore.clearUser()
          await nuxtApp.runWithContext(() => navigateTo('/login'))
        }
      } catch {
        const { logout } = useAuth()
        const authStore = useAuthStore()
        await logout()
        authStore.clearUser()
        await nuxtApp.runWithContext(() => navigateTo('/login'))
      }
    }
  }

  // Provide Keycloak instance globally for components that need direct access
  return {
    provide: {
      keycloak: () => state.value.keycloak,
    },
  }
})