import type { ManifestOptions } from 'vite-plugin-pwa'

export const APP_MANIFEST = {
  name: 'Diaita',
  short_name: 'Diaita',
  description: 'Registro de comidas y gasto energético',
  lang: 'es',
  start_url: '/',
  display: 'standalone',
  theme_color: '#9C5418',
  background_color: '#F8F5F0',
  icons: [
    { src: 'pwa-64x64.png', sizes: '64x64', type: 'image/png' },
    { src: 'pwa-192x192.png', sizes: '192x192', type: 'image/png' },
    { src: 'pwa-512x512.png', sizes: '512x512', type: 'image/png' },
    {
      src: 'maskable-icon-512x512.png',
      sizes: '512x512',
      type: 'image/png',
      purpose: 'maskable',
    },
  ],
} as const satisfies Partial<ManifestOptions>
