<!-- E01 — Catalogue (EF-01, EF-17 à 20, EF-22). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { RouterLink } from 'vue-router'
import { listerCampus, rechercherCatalogue, rechercherInscrit } from '@/api/services/catalogue'
import { creerAlerte, listerAlertes, supprimerAlerte } from '@/api/services/notifications'
import type { Alerte, CampusResume, CartePublique, Conseil, Equipement } from '@/api/types'
import BandeauVerrouillage from '@/components/BandeauVerrouillage.vue'
import CarteLogement from '@/components/CarteLogement.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import { messageErreur } from '@/composables/useChargement'
import { useFiltresCatalogue } from '@/stores/catalogue'
import { useFavoris } from '@/stores/favoris'
import { useSession } from '@/stores/session'
import { formaterFcfa } from '@/utils/argent'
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

// EF-24 : comparaison de 2 à 3 logements, sur les seuls champs publics (EF-01).
const MAX_COMPARAISON = 3
const aComparer = ref<string[]>([])
const comparaisonOuverte = ref(false)
const comparees = computed(() => aComparer.value.map((id) => cartes.value.find((c) => c.logementId === id)).filter((c): c is CartePublique => !!c))

// EF-24 : alertes sur les nouvelles annonces, à partir des filtres courants (loyer ramené au mois).
const etudiant = computed(() => session.a('ETUDIANT') || inscrit.value)
const alertes = ref<Alerte[]>([])
const retourAlerte = ref<{ type: 'succes' | 'erreur'; message: string } | null>(null)

function libelleAlerte(a: Alerte): string {
  const parties = [a.campus ? libelleCampus(a.campus) : null, a.type ? TYPES_LOGEMENT[a.type] : null, a.loyerMaxFcfa ? `jusqu’à ${formaterFcfa(a.loyerMaxFcfa)} / mois` : null]
  return parties.filter(Boolean).join(' · ')
}

async function chargerAlertes() {
  if (!etudiant.value) return
  try {
    alertes.value = await listerAlertes()
  } catch {
    alertes.value = []
  }
}

async function alerter() {
  const loyerMax = filtres.budgetMax ? (filtres.annuel ? Math.floor(filtres.budgetMax / 12) : filtres.budgetMax) : undefined
  if (!filtres.campus && !filtres.type && !loyerMax) {
    retourAlerte.value = { type: 'erreur', message: 'Choisissez au moins un campus, un type ou un budget pour créer une alerte.' }
    return
  }
  try {
    await creerAlerte({ campus: filtres.campus || undefined, type: filtres.type || undefined, loyerMaxFcfa: loyerMax })
    retourAlerte.value = { type: 'succes', message: 'Alerte créée : vous serez prévenu des nouvelles annonces correspondantes.' }
    await chargerAlertes()
  } catch (e) {
    retourAlerte.value = { type: 'erreur', message: messageErreur(e) }
  }
}

async function retirerAlerte(a: Alerte) {
  try {
    await supprimerAlerte(a.id)
    retourAlerte.value = { type: 'succes', message: 'Alerte supprimée.' }
    await chargerAlertes()
  } catch (e) {
    retourAlerte.value = { type: 'erreur', message: messageErreur(e) }
  }
}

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
  void chargerAlertes()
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

    <div v-if="etudiant" class="alertes">
      <button type="button" class="bouton-discret" data-action="creer-alerte" @click="alerter">Créer une alerte avec ces filtres</button>
      <MessageRetour v-if="retourAlerte" :type="retourAlerte.type" :message="retourAlerte.message" />
      <ul v-if="alertes.length" class="liste-alertes" aria-label="Mes alertes">
        <li v-for="a in alertes" :key="a.id">
          <span>{{ libelleAlerte(a) }}</span>
          <button type="button" class="bouton-discret" data-action="supprimer-alerte" :aria-label="`Supprimer l’alerte ${libelleAlerte(a)}`" @click="retirerAlerte(a)">Supprimer</button>
        </li>
      </ul>
    </div>

    <MessageRetour type="erreur" :message="retour" />
    <p class="compteur" role="status" aria-live="polite">{{ chargement ? '' : compteur }}</p>

    <div v-if="aComparer.length >= 2" class="barre-comparaison">
      <span>{{ aComparer.length }} logements sélectionnés (3 au plus)</span>
      <button type="button" class="bouton" data-action="comparer" @click="comparaisonOuverte = true">Comparer</button>
      <button type="button" class="bouton-discret" @click="aComparer = []; comparaisonOuverte = false">Effacer</button>
    </div>
    <section v-if="comparaisonOuverte && comparees.length >= 2" class="carte comparaison" aria-labelledby="titre-comparaison">
      <h2 id="titre-comparaison">Comparaison</h2>
      <div class="defilement">
        <table data-tableau="comparaison" tabindex="0" @keydown.esc="comparaisonOuverte = false">
          <thead>
            <tr><th scope="col">Critère</th><th v-for="c in comparees" :key="c.logementId" scope="col">{{ c.titre }}</th></tr>
          </thead>
          <tbody>
            <tr><th scope="row">Campus</th><td v-for="c in comparees" :key="c.logementId">{{ libelleCampus(c.campus) }}</td></tr>
            <tr><th scope="row">Type</th><td v-for="c in comparees" :key="c.logementId">{{ TYPES_LOGEMENT[c.type] ?? c.type }}</td></tr>
            <tr><th scope="row">Distance</th><td v-for="c in comparees" :key="c.logementId">{{ c.distanceMinutes }} min</td></tr>
            <tr><th scope="row">Loyer mensuel</th><td v-for="c in comparees" :key="c.logementId">{{ formaterFcfa(c.loyerMensuelFcfa) }}</td></tr>
            <tr><th scope="row">Loyer annuel</th><td v-for="c in comparees" :key="c.logementId">{{ formaterFcfa(c.loyerAnnuelFcfa) }}</td></tr>
            <tr><th scope="row">Vérifié</th><td v-for="c in comparees" :key="c.logementId">{{ c.verifie ? 'Oui' : 'Non' }}</td></tr>
            <tr><th scope="row">Visite</th><td v-for="c in comparees" :key="c.logementId">{{ c.visiteDisponible ? 'Disponible' : 'Non' }}</td></tr>
            <tr><th scope="row">Places restantes</th><td v-for="c in comparees" :key="c.logementId">{{ c.placesRestantes }}</td></tr>
          </tbody>
        </table>
      </div>
      <button type="button" class="bouton-discret" @click="comparaisonOuverte = false">Fermer la comparaison</button>
    </section>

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
          <label class="case">
            <input v-model="aComparer" data-comparer type="checkbox" :value="carte.logementId" :disabled="!aComparer.includes(carte.logementId) && aComparer.length >= MAX_COMPARAISON" />
            Comparer
          </label>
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
.case { display: flex; align-items: center; gap: 6px; min-height: 44px; }
.alertes { display: grid; gap: 8px; margin-bottom: 12px; }
.liste-alertes { list-style: none; padding: 0; display: grid; gap: 4px; }
.liste-alertes li { display: flex; justify-content: space-between; align-items: center; gap: 8px; }
.barre-comparaison { display: flex; gap: 12px; align-items: center; flex-wrap: wrap; margin: 8px 0; }
.comparaison { margin: 12px 0; }
.defilement { overflow-x: auto; }
.comparaison table { border-collapse: collapse; width: 100%; }
.comparaison th, .comparaison td { text-align: left; padding: 6px 10px; border-bottom: 1px solid var(--bordure, #d5e6db); }
</style>
