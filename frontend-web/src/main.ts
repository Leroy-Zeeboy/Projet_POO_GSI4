import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import { configuration } from './config'
import { definirTransportBouchons } from './api/client'
import { brancherSessionSurClient, useSession } from './stores/session'
import './styles/theme.css'

async function demarrer() {
  if (configuration.bouchons) {
    // Chargé à la demande : les bouchons ne partent pas dans le paquet de production sans VITE_BOUCHONS.
    const { definirDelaiBouchons, transportBouchons } = await import('./api/bouchons')
    definirDelaiBouchons(300)
    definirTransportBouchons(transportBouchons)
  }
  const app = createApp(App).use(createPinia())
  const session = useSession()
  brancherSessionSurClient(session)
  // Session restée ouverte (onglet fermé, navigateur relancé) : jeton renouvelé avant le premier écran.
  await session.reprendre()
  app.use(router).mount('#app')
}

void demarrer()
