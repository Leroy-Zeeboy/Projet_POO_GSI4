import { defineConfig } from 'vitest/config'
import path from 'path'

export default defineConfig({
  plugins: [
    // Use dynamic import for ESM-only @vitejs/plugin-vue
    {
      name: 'vite-plugin-vue',
      async config() {
        const vue = (await import('@vitejs/plugin-vue')).default
        return { plugins: [vue()] }
      },
    },
  ],
  resolve: {
    alias: {
      '~': path.resolve(__dirname, './app'),
      '~/': path.resolve(__dirname, './app/'),
      '#': path.resolve(__dirname, './app'),
      '#/': path.resolve(__dirname, './app/'),
      '#app': path.resolve(__dirname, './tests/unit/mocks/nuxt-app.ts'),
    },
  },
  test: {
    environment: 'jsdom',
    globals: true,
    include: ['tests/unit/**/*.{test,spec}.{js,ts,vue}'],
    coverage: {
      provider: 'v8',
      reporter: ['text', 'json', 'html', 'lcov'],
      lines: 0,
      functions: 0,
      branches: 0,
      statements: 0,
    },
  },
})