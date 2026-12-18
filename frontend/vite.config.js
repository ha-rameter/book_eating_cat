import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    host: true,
    proxy: {
      '/books': 'http://localhost:8080',
      '/api/covers': 'http://localhost:8080',
      '/auth': 'http://localhost:8080',
      '/members': 'http://localhost:8080',
      '/reviews': 'http://localhost:8080',
      '/boards': 'http://localhost:8080',
      '/posts': 'http://localhost:8080',
      '/comments': 'http://localhost:8080',
      '/writers': 'http://localhost:8080',
      '/notifications': 'http://localhost:8080',
      '/reports': 'http://localhost:8080',
    },
  },
});
