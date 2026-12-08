import { defineConfig } from 'vitest/config'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath } from 'node:url'

const appDir = fileURLToPath(new URL('./app', import.meta.url))
const mockNuxtApp = fileURLToPath(
  new URL('./tests/unit/mocks/nuxt-app.ts', import.meta.url)
)

export default defineConfig({
  plugins: [vue()],

  resolve: {
    alias: {
      '~': appDir,
      '~/': `${appDir}/`,
      '#': appDir,
      '#/': `${appDir}/`,
      '#app': mockNuxtApp,
    },
  },

  test: {
    environment: 'jsdom',
    globals: true,
    include: ['tests/unit/**/*.{test,spec}.{js,ts,vue}'],
    coverage: {
      provider: 'v8',
      reporter: ['text', 'json', 'html', 'lcov'],
      thresholds: {
        lines: 0,
        functions: 0,
        branches: 0,
        statements: 0,
      },
    },
  },
})
