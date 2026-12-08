<!-- E03 — Fiche détaillée (EF-21, EF-10, EF-25, EF-28, EF-30, RG-01, RG-02, RG-05). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { ErreurApi } from '@/api/client'
import { demanderVisite, deposerDossier, ouvrirReservation } from '@/api/services/bail'
import { lireCartePublique } from '@/api/services/catalogue'
import { lireLogement } from '@/api/services/logements'
import type { CartePublique, Creneau, LogementDetail } from '@/api/types'
import BandeauVerrouillage from '@/components/BandeauVerrouillage.vue'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import AvisLogement from '@/components/AvisLogement.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import FenetreFlux, { type EtatFlux } from '@/components/FenetreFlux.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import { messageErreur, useChargement } from '@/composables/useChargement'
import { useFavoris } from '@/stores/favoris'
import { useSession } from '@/stores/session'
import { formaterFcfa } from '@/utils/argent'
import { aujourdhuiDouala } from '@/utils/dates'
import { CRENEAUX, EQUIPEMENTS, TYPES_LOGEMENT, libelleCampus } from '@/utils/libelles'
import { normaliserNumero, numeroMobileMoneyValide } from '@/utils/validation'

const props = defineProps<{ logementId: string }>()
const session = useSession()
const favoris = useFavoris()
const router = useRouter()
const inscrit = computed(() => session.a('ETUDIANT_INSCRIT'))
const accesComplet = computed(() => inscrit.value || session.a('BAILLEUR'))

type Fiche = { complet: true; logement: LogementDetail } | { complet: false; carte: CartePublique }

const { donnee: fiche, chargement, erreur, recharger } = useChargement<Fiche>(async () => {
  if (accesComplet.value) {
    try {
      return { complet: true, logement: await lireLogement(props.logementId) }
    } catch (e) {
      if (!(e instanceof ErreurApi && e.statut === 403)) throw e
    }
  }
  return { complet: false, carte: await lireCartePublique(props.logementId) }
}, () => false)

const logement = computed(() => (fiche.value?.complet ? fiche.value.logement : null))
const carte = computed(() => (fiche.value && !fiche.value.complet ? fiche.value.carte : null))
const photoActive = ref(0)
const retour = ref<{ type: 'succes' | 'erreur'; message: string } | null>(null)

async function reserver() {
  if (!logement.value) return
  try {
    const reservation = await ouvrirReservation(logement.value.id)
    await router.push({ name: 'E04', query: { type: 'CAUTION', logementId: logement.value.id, reservationId: reservation.id } })
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
  }
}

// Demande de visite gratuite (EF-25, RG-04).
const visite = reactive({ ouverte: false, etat: 'SAISIE' as EtatFlux, date: '', creneau: 'H09_11' as Creneau, erreur: null as string | null, message: '' })
async function envoyerVisite() {
  visite.erreur = null
  if (!visite.date || visite.date < aujourdhuiDouala()) {
    visite.erreur = 'Choisissez une date à partir d’aujourd’hui.'
    return
  }
  visite.etat = 'EN_ATTENTE'
  try {
    await demanderVisite({ logementId: props.logementId, date: visite.date, creneau: visite.creneau })
    visite.etat = 'CONFIRME'
  } catch (e) {
    visite.message = messageErreur(e)
    visite.etat = 'ECHEC'
  }
}

// Dépôt de dossier (EF-28) : le téléphone est celui de l'étudiant, transmis au seul bailleur de l'annonce.
const dossier = reactive({ ouverte: false, etat: 'SAISIE' as EtatFlux, contact: '', dateEntree: '', texte: '', erreurs: {} as Record<string, string>, message: '' })
async function envoyerDossier() {
  dossier.erreurs = {}
  if (!numeroMobileMoneyValide(dossier.contact)) dossier.erreurs.contact = 'Saisissez votre numéro de téléphone (ex. 677123456).'
  if (!dossier.dateEntree || dossier.dateEntree < aujourdhuiDouala()) dossier.erreurs.dateEntree = 'Choisissez une date d’entrée à partir d’aujourd’hui.'
  if (Object.keys(dossier.erreurs).length) return
  dossier.etat = 'EN_ATTENTE'
  try {
    await deposerDossier({ logementId: props.logementId, contactEtudiant: normaliserNumero(dossier.contact), dateEntreeSouhaitee: dossier.dateEntree, message: dossier.texte.trim() || undefined })
    dossier.etat = 'CONFIRME'
  } catch (e) {
    dossier.message = messageErreur(e)
    dossier.etat = 'ECHEC'
  }
}

function fermer(flux: typeof visite | typeof dossier) {
  flux.ouverte = false
  flux.etat = 'SAISIE'
}
</script>

<template>
  <section>
    <RouterLink :to="{ name: 'E01' }">← Retour au catalogue</RouterLink>
    <EtatChargement :chargement="chargement" :erreur="erreur" @reessayer="recharger">
      <!-- Fiche verrouillée (visiteur) : champs publics d'EF-01 seulement. -->
      <article v-if="carte" class="fiche">
        <h1>{{ carte.titre }}</h1>
        <p>{{ TYPES_LOGEMENT[carte.type] ?? carte.type }} · {{ libelleCampus(carte.campus) }} · {{ carte.distanceMinutes }} min du campus</p>
        <p class="loyers">
          <strong>{{ formaterFcfa(carte.loyerMensuelFcfa) }}</strong> / mois · <strong>{{ formaterFcfa(carte.loyerAnnuelFcfa) }}</strong> / an
        </p>
        <p><span v-if="carte.verifie" class="badge">Vérifié</span></p>
        <ul class="verrouille" aria-label="Informations verrouillées">
          <li>Adresse : verrouillée</li>
          <li>Équipements : verrouillés</li>
          <li>Photos détaillées : verrouillées</li>
          <li>Caution : verrouillée</li>
        </ul>
        <BandeauVerrouillage />
      </article>

      <!-- Fiche complète (inscrit). -->
      <article v-else-if="logement" class="fiche">
        <header class="entete">
          <h1>{{ logement.titre }}</h1>
          <button
            v-if="inscrit"
            type="button"
            class="bouton-discret"
            :aria-pressed="favoris.est(logement.id)"
            @click="favoris.basculer(logement.id).catch((e) => (retour = { type: 'erreur', message: messageErreur(e) }))"
          >
            {{ favoris.est(logement.id) ? '♥ Retirer des favoris' : '♡ Ajouter aux favoris' }}
          </button>
        </header>
        <MessageRetour v-if="retour" :type="retour.type" :message="retour.message" />
        <div v-if="logement.photos.length" class="galerie">
          <img :src="logement.photos[photoActive]?.url" :alt="`Photo ${photoActive + 1} sur ${logement.photos.length} : ${logement.titre}`" loading="lazy" />
          <div v-if="logement.photos.length > 1" class="miniatures">
            <button v-for="(photo, index) in logement.photos" :key="photo.id" type="button" :aria-label="`Voir la photo ${index + 1}`" :aria-current="index === photoActive" @click="photoActive = index">
              <img :src="photo.urlVignette ?? photo.url" alt="" loading="lazy" />
            </button>
          </div>
        </div>
        <p>{{ TYPES_LOGEMENT[logement.type] }} · {{ libelleCampus(logement.campus) }} · {{ logement.distanceMinutes }} min du campus · {{ logement.nombrePieces }} pièce(s)</p>
        <p><strong>Adresse :</strong> {{ logement.adresse }}</p>
        <p class="loyers">
          <strong>{{ formaterFcfa(logement.loyerMensuelFcfa) }}</strong> / mois · <strong>{{ formaterFcfa(logement.loyerAnnuelFcfa) }}</strong> / an
        </p>
        <p v-if="logement.cautionFcfa"><strong>Caution :</strong> {{ formaterFcfa(logement.cautionFcfa) }}</p>
        <p v-else><strong>Caution :</strong> non configurée — la réservation en ligne n’est pas proposée.</p>
        <p class="badges">
          <span v-if="logement.verifie" class="badge">Vérifié</span>
          <span v-if="logement.visiteDisponible" class="badge">Visite disponible</span>
          <span class="badge badge-accent">{{ logement.placesRestantes }} {{ logement.placesRestantes > 1 ? 'places restantes' : 'place restante' }}</span>
        </p>
        <h2>Équipements</h2>
        <ul v-if="logement.equipements.length" class="equipements">
          <li v-for="e in logement.equipements" :key="e">{{ EQUIPEMENTS[e] ?? e }}</li>
        </ul>
        <p v-else>Aucun équipement indiqué.</p>

        <div v-if="inscrit" class="actions">
          <button v-if="logement.reservationEnLigne" type="button" class="bouton" @click="reserver">Réserver (caution {{ formaterFcfa(logement.cautionFcfa ?? 0) }})</button>
          <button v-if="logement.visiteDisponible" type="button" class="bouton-discret" @click="visite.ouverte = true">Demander une visite</button>
          <button type="button" class="bouton-discret" @click="dossier.ouverte = true">Déposer un dossier</button>
        </div>
        <p class="rappel-contact">Aucun appel ni échange direct : tout passe par LogeCampus.</p>
        <AvisLogement v-if="accesComplet" :logement-id="logementId" :peut-deposer="inscrit" :peut-signaler="accesComplet" />
      </article>
    </EtatChargement>

    <FenetreFlux titre="Demander une visite gratuite" :ouverte="visite.ouverte" :etat="visite.etat" :message-erreur="visite.message" @fermer="fermer(visite)" @reessayer="visite.etat = 'SAISIE'">
      <form novalidate @submit.prevent="envoyerVisite">
        <ChampFormulaire id="dateVisite" libelle="Date" obligatoire :erreur="visite.erreur">
          <input id="dateVisite" v-model="visite.date" type="date" :min="aujourdhuiDouala()" required />
        </ChampFormulaire>
        <fieldset>
          <legend>Créneau</legend>
          <div class="choix">
            <label v-for="(libelle, code) in CRENEAUX" :key="code"><input v-model="visite.creneau" type="radio" name="creneau" :value="code" /> {{ libelle }}</label>
          </div>
        </fieldset>
        <p>La visite est gratuite : ne payez jamais de frais de visite.</p>
        <button type="submit" class="bouton">Envoyer la demande</button>
      </form>
      <template #confirme><p>Demande envoyée. Le bailleur va confirmer, reporter ou refuser la visite.</p></template>
    </FenetreFlux>

    <FenetreFlux titre="Déposer un dossier" :ouverte="dossier.ouverte" :etat="dossier.etat" :message-erreur="dossier.message" @fermer="fermer(dossier)" @reessayer="dossier.etat = 'SAISIE'">
      <form novalidate @submit.prevent="envoyerDossier">
        <ChampFormulaire id="contactEtudiant" libelle="Votre téléphone" obligatoire aide="Transmis au seul bailleur de ce logement." :erreur="dossier.erreurs.contact">
          <input id="contactEtudiant" v-model="dossier.contact" type="tel" inputmode="numeric" autocomplete="tel" required aria-describedby="contactEtudiant-aide" />
        </ChampFormulaire>
        <ChampFormulaire id="dateEntree" libelle="Date d’entrée souhaitée" obligatoire :erreur="dossier.erreurs.dateEntree">
          <input id="dateEntree" v-model="dossier.dateEntree" type="date" :min="aujourdhuiDouala()" required />
        </ChampFormulaire>
        <ChampFormulaire id="messageDossier" libelle="Message au bailleur (facultatif)">
          <textarea id="messageDossier" v-model="dossier.texte" maxlength="500" />
        </ChampFormulaire>
        <button type="submit" class="bouton">Déposer le dossier</button>
      </form>
      <template #confirme><p>Dossier transmis. Vous serez notifié de la décision du bailleur.</p></template>
    </FenetreFlux>
  </section>
</template>

<style scoped>
.fiche { margin-top: 12px; }
.entete { display: flex; justify-content: space-between; align-items: center; gap: 12px; flex-wrap: wrap; }
.loyers { font-size: 1.1rem; }
.verrouille { list-style: none; padding: 0; opacity: 0.8; }
.galerie img { width: 100%; max-height: 420px; object-fit: cover; border-radius: var(--rayon); }
.miniatures { display: flex; gap: 8px; flex-wrap: wrap; margin-top: 8px; }
.miniatures button { padding: 0; border: 2px solid transparent; border-radius: 10px; background: none; cursor: pointer; width: 72px; height: 54px; }
.miniatures button[aria-current='true'] { border-color: var(--vert); }
.miniatures img { width: 100%; height: 100%; object-fit: cover; border-radius: 8px; }
.equipements { columns: 2 200px; }
.badges { display: flex; gap: 6px; flex-wrap: wrap; }
</style>
