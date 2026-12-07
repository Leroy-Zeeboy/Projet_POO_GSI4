<!-- E01 — Catalogue (EF-01, EF-17 à 20, EF-22). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { RouterLink } from 'vue-router'
import { listerCampus, rechercherCatalogue, rechercherInscrit } from '@/api/services/catalogue'
import type { CampusResume, CartePublique, Conseil, Equipement } from '@/api/types'
import BandeauVerrouillage from '@/components/BandeauVerrouillage.vue'
import CarteLogement from '@/components/CarteLogement.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import { messageErreur } from '@/composables/useChargement'
import { useFiltresCatalogue } from '@/stores/catalogue'
import { useFavoris } from '@/stores/favoris'
import { useSession } from '@/stores/session'
import { CAMPUS, EQUIPEMENTS, TYPES_LOGEMENT, libelleCampus } from '@/utils/libelles'

const TAILLE = 12
const CONSEILS: Record<Conseil, string> = {
  AUGMENTER_BUDGET: 'Augmentez votre budget.',
  CHANGER_TYPE: 'Essayez un autre type de logement.',
  ELARGIR_DISTANCE: 'Élargissez la distance au campus.',
  RETIRER_EQUIPEMENTS: 'Retirez un ou plusieurs équipements.',
}

const filtres = useFiltresCatalogue()
const session = useSession()
const favoris = useFavoris()
const inscrit = computed(() => session.a('ETUDIANT_INSCRIT'))
const equipements = ref<Equipement[]>([])

const campus = ref<CampusResume[]>([])
const cartes = ref<CartePublique[]>([])
const total = ref(0)
const conseils = ref<Conseil[]>([])
const chargement = ref(true)
const erreur = ref<string | null>(null)
const retour = ref<string | null>(null)

const titre = computed(() => (filtres.campus ? `Logements près de ${libelleCampus(filtres.campus)}` : 'Logements près des campus'))
const compteur = computed(() => `${total.value} ${total.value > 1 ? 'logements trouvés' : 'logement trouvé'}`)

async function chercher(suite = false) {
  chargement.value = !suite
  erreur.value = null
  try {
    const parametres = {
      campus: filtres.campus || undefined,
      type: filtres.type || undefined,
      budgetMax: filtres.budgetMax ?? undefined,
      periode: filtres.periode,
      distanceMax: filtres.distanceMax ?? undefined,
      disponible: filtres.disponible || undefined,
      tri: filtres.tri,
      page: filtres.page,
      taille: TAILLE,
    }
    const page = inscrit.value ? await rechercherInscrit({ ...parametres, equipements: equipements.value }) : await rechercherCatalogue(parametres)
    cartes.value = suite ? [...cartes.value, ...page.elements] : page.elements
    total.value = page.total
    conseils.value = page.conseils
  } catch (e) {
    erreur.value = messageErreur(e)
  } finally {
    chargement.value = false
  }
}

function relancer() {
  filtres.page = 0
  void chercher()
}

function voirPlus() {
  filtres.page += 1
  void chercher(true)
}

async function basculerFavori(id: string) {
  try {
    await favoris.basculer(id)
  } catch (e) {
    retour.value = messageErreur(e)
  }
}

watch(() => [filtres.campus, filtres.type, filtres.periode, filtres.disponible, filtres.tri, equipements.value.length], relancer)

onMounted(async () => {
  void chercher()
  listerCampus().then((liste) => (campus.value = liste)).catch(() => undefined)
  if (inscrit.value && !favoris.charge) favoris.charger().catch(() => undefined)
})
</script>

<template>
  <section>
    <h1>{{ titre }}</h1>
    <BandeauVerrouillage v-if="!inscrit" />

    <form class="filtres carte" role="search" aria-label="Filtres du catalogue" @submit.prevent="relancer">
      <label>
        Campus
        <select v-model="filtres.campus">
          <option value="">Tous les campus</option>
          <option v-for="c in campus" :key="c.code" :value="c.code">{{ libelleCampus(c.code) }} ({{ c.nombreAnnonces }})</option>
          <template v-if="!campus.length">
            <option v-for="(libelle, code) in CAMPUS" :key="code" :value="code">{{ libelle }}</option>
          </template>
        </select>
      </label>
      <label>
        Type
        <select v-model="filtres.type">
          <option value="">Tous les types</option>
          <option v-for="(libelle, code) in TYPES_LOGEMENT" :key="code" :value="code">{{ libelle }}</option>
        </select>
      </label>
      <label>
        {{ filtres.libelleBudget }}
        <input v-model.number="filtres.budgetMax" type="number" min="0" step="1" inputmode="numeric" @change="relancer" />
      </label>
      <label>
        Distance max. (minutes)
        <input v-model.number="filtres.distanceMax" type="number" min="0" step="1" @change="relancer" />
      </label>
      <label>
        Trier par
        <select v-model="filtres.tri">
          <option value="PERTINENCE">Pertinence</option>
          <option value="PRIX_CROISSANT">Prix croissant</option>
          <option value="PRIX_DECROISSANT">Prix décroissant</option>
          <option value="DISTANCE">Distance</option>
        </select>
      </label>
      <div class="bascules">
        <button type="button" class="bouton-discret" role="switch" :aria-checked="filtres.annuel" @click="filtres.basculerPeriode()">
          Prix {{ filtres.annuel ? 'annuel' : 'mensuel' }} — afficher le prix {{ filtres.annuel ? 'mensuel' : 'annuel' }}
        </button>
        <label class="case"><input v-model="filtres.disponible" type="checkbox" /> Places disponibles</label>
      </div>
      <fieldset v-if="inscrit" class="equipements">
        <legend>Équipements</legend>
        <div class="choix">
          <label v-for="(libelle, code) in EQUIPEMENTS" :key="code"><input v-model="equipements" type="checkbox" :value="code" /> {{ libelle }}</label>
        </div>
      </fieldset>
    </form>

    <MessageRetour type="erreur" :message="retour" />
    <p class="compteur" role="status" aria-live="polite">{{ chargement ? '' : compteur }}</p>

    <EtatChargement :chargement="chargement" :erreur="erreur" :vide="cartes.length === 0" @reessayer="chercher()">
      <template #vide>
        <p><strong>Aucun logement ne correspond.</strong></p>
        <ul>
          <li v-for="c in conseils" :key="c">{{ CONSEILS[c] }}</li>
          <li v-if="!conseils.length">Augmentez le budget ou changez de type.</li>
        </ul>
      </template>
      <div class="grille">
        <CarteLogement
          v-for="carte in cartes"
          :key="carte.logementId"
          :titre="carte.titre"
          :type="TYPES_LOGEMENT[carte.type] ?? carte.type"
          :distance-minutes="carte.distanceMinutes"
          :loyer-mensuel-fcfa="carte.loyerMensuelFcfa"
          :verifie="carte.verifie"
          :annuel="filtres.annuel"
          :visite-disponible="carte.visiteDisponible"
          :places-restantes="carte.placesRestantes"
          :favori="inscrit ? favoris.est(carte.logementId) : undefined"
          @basculer-favori="basculerFavori(carte.logementId)"
        >
          <p class="campus">{{ libelleCampus(carte.campus) }}</p>
          <RouterLink class="bouton" :to="{ name: 'E03', params: { logementId: carte.logementId } }" :aria-label="`Voir les infos : ${carte.titre}`">Voir les infos</RouterLink>
        </CarteLogement>
      </div>
      <div v-if="cartes.length < total" class="actions">
        <button type="button" class="bouton-discret" @click="voirPlus">Voir plus de logements</button>
      </div>
    </EtatChargement>
  </section>
</template>

<style scoped>
.filtres { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 12px; margin: 16px 0; }
.filtres label { display: flex; flex-direction: column; gap: 4px; font-weight: 600; }
.bascules { display: flex; gap: 12px; align-items: center; flex-wrap: wrap; grid-column: 1 / -1; }
.filtres .case { flex-direction: row; align-items: center; gap: 6px; min-height: 44px; }
.equipements { grid-column: 1 / -1; }
.equipements label { flex-direction: row; font-weight: 400; }
.compteur { font-weight: 600; min-height: 1.2em; }
.campus { opacity: 0.8; margin: 0 0 8px; }
</style>
