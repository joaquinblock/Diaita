import react from '@vitejs/plugin-react'
import { VitePWA } from 'vite-plugin-pwa'
import { defineConfig } from 'vitest/config'
import { APP_MANIFEST } from './src/app/pwa/appManifest.ts'

export default defineConfig({
  plugins: [
    react(),
    VitePWA({
      registerType: 'autoUpdate',
      includeAssets: [
        'favicon.svg',
        'favicon.ico',
        'apple-touch-icon-180x180.png',
      ],
      manifest: APP_MANIFEST,
      workbox: {
        // Lo que el service worker precachea para abrir offline; wasm es el motor de SQLite.
        globPatterns: ['**/*.{js,css,html,svg,png,ico,wasm}'],
      },
    }),
  ],
  optimizeDeps: {
    // El prebundle de Vite rompe la ruta con que sqlite-wasm carga su .wasm.
    exclude: ['@sqlite.org/sqlite-wasm'],
  },
  worker: {
    // Worker como módulo ES, porque usa import (el default 'iife' no los admite al dividir código).
    format: 'es',
  },
  test: {
    environment: 'node',
    sequence: { shuffle: true },
    restoreMocks: true,
  },
})
