// Verantwortlich: TODO (Name eintragen)
// Hauptautor: KI (Claude, Anthropic). Eigene Änderungen bitte mit Beginn/Ende kennzeichnen.
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Normalfall: Quarkus startet Vite über Quinoa mit (mvnw quarkus:dev, alles auf http://localhost:8085).
// Wer nur "npm run dev" startet (http://localhost:5173), braucht die Web-App trotzdem auf 8085:
// Der Proxy leitet die API-Aufrufe unter /resources dorthin weiter, so gibt es kein CORS-Problem.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/resources': 'http://localhost:8085',
    },
  },
})
