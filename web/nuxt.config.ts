// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  devtools: { enabled: true },

  srcDir: 'app/',

  modules: [
    '@pinia/nuxt',
    '@nuxtjs/tailwindcss',
  ],

  css: [
    '~/assets/css/main.css',
    'leaflet/dist/leaflet.css',
  ],

  runtimeConfig: {
    public: {
      apiBase: process.env.NUXT_PUBLIC_API_BASE || 'http://localhost:8080/api/v1',
      mockApiBase: process.env.NUXT_PUBLIC_MOCK_API_BASE || 'http://localhost:4010',
      useMock: process.env.NUXT_PUBLIC_USE_MOCK === 'true',
      keycloak: {
        url: process.env.NUXT_PUBLIC_KEYCLOAK_URL || 'http://localhost:8180',
        realm: process.env.NUXT_PUBLIC_KEYCLOAK_REALM || 'voyagecam',
        clientId: process.env.NUXT_PUBLIC_KEYCLOAK_CLIENT_ID || 'voyagecam-web',
      },
    },
  },

  app: {
    head: {
      title: 'VoyageCam - Billetterie Transport Interurbain',
      meta: [
        { charset: 'utf-8' },
        { name: 'viewport', content: 'width=device-width, initial-scale=1' },
        { name: 'description', content: 'Réservation de billets, embarquement et suivi colis pour agences de transport camerounaises' },
      ],
      link: [
        { rel: 'icon', type: 'image/svg+xml', href: '/favicon.svg' },
      ],
    },
  },

  typescript: {
    strict: true,
    typeCheck: false,
  },

  vite: {
    optimizeDeps: {
      include: ['leaflet', 'keycloak-js'],
    },
  },

  compatibilityDate: '2024-07-15',
})