import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));

export default defineConfig({
  plugins: [react()],
  base: './',
  build: {
    target: 'esnext',
  },
  resolve: {
    alias: {
      '@app-assets': path.resolve(__dirname, '../app/src/main/res/drawable-nodpi'),
    },
  },
  server: {
    fs: {
      allow: ['..'],
    },
  },
});
