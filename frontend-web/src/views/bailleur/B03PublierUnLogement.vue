<!-- B03 — Publier un logement (EF-09 à 11, EF-13, RG-03, RG-05, RG-15). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { ErreurApi } from '@/api/client'
import { ajouterPhoto, publierLogement } from '@/api/services/logements'
import type { Campus, Equipement, LogementDetail, TypeLogement } from '@/api/types'
import { configuration } from '@/config'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import TeleversementPhotos from '@/components/TeleversementPhotos.vue'
import { useChargement } from '@/composables/useChargement'
import { useCompteBailleur } from '@/stores/compteBailleur'
import { formaterFcfa, loyerAnnuel } from '@/utils/argent'
import { CAMPUS, EQUIPEMENTS, TYPES_LOGEMENT } from '@/utils/libelles'
import { controlerPhotos } from '@/utils/validation'

const compteBailleur = useCompteBailleur()
const { chargement, erreur, recharger } = useChargement(() => compteBailleur.charger(), () => false)

const vierge = () => ({
  titre: '',
  type: 'CHAMBRE' as TypeLogement,
  campus: 'YAOUNDE_1' as Campus,
  adresse: '',
  distanceMinutes: null as number | null,
  nombrePieces: 1,
  loyerMensuelFcfa: null as number | null,
  cautionFcfa: null as number | null,
  placesTotal: 1,
  visiteDisponible: true,
  equipements: [] as Equipement[],
})
const saisie = reactive(vierge())
const photos = ref<File[]>([])
const erreurs = ref<Record<string, string>>({})
const erreurGenerale = ref<string | null>(null)
const envoi = ref(false)
const publie = ref<{ logement: LogementDetail; photosRefusees: string[] } | null>(null)

const entier = (v: number | null) => v !== null && Number.isInteger(v)

function controler(): boolean {
  const e: Record<string, string> = {}
  if (saisie.titre.trim().length < 3) e.titre = 'Le titre doit compter au moins 3 caractères.'
  if (!entier(saisie.loyerMensuelFcfa) || saisie.loyerMensuelFcfa! < 1000) e.loyerMensuelFcfa = 'Le loyer mensuel est un nombre entier d’au moins 1 000 FCFA.'
  if (saisie.cautionFcfa !== null && (!entier(saisie.cautionFcfa) || saisie.cautionFcfa < 1)) e.cautionFcfa = 'La caution est un nombre entier positif.'
  if (!saisie.adresse.trim()) e.adresse = 'L’adresse est obligatoire.'
  if (!entier(saisie.distanceMinutes) || saisie.distanceMinutes! < 0) e.distanceMinutes = 'Indiquez la distance en minutes.'
  const photo = controlerPhotos(photos.value, configuration.photosMax, configuration.photoTailleMaxMo)
  if (photo) e.photos = photo
  erreurs.value = e
  return Object.keys(e).length === 0
}

async function publier() {
  erreurGenerale.value = null
  if (!controler()) return
  envoi.value = true
  try {
    const logement = await publierLogement({
      titre: saisie.titre.trim(),
      type: saisie.type,
      campus: saisie.campus,
      adresse: saisie.adresse.trim(),
      distanceMinutes: saisie.distanceMinutes!,
      nombrePieces: saisie.nombrePieces,
      loyerMensuelFcfa: saisie.loyerMensuelFcfa!,
      cautionFcfa: saisie.cautionFcfa ?? undefined,
      placesTotal: saisie.placesTotal,
      visiteDisponible: saisie.visiteDisponible,
      equipements: saisie.equipements,
    })
    const photosRefusees: string[] = []
    for (const fichier of photos.value) {
      try {
        await ajouterPhoto(logement.id, fichier)
      } catch {
        photosRefusees.push(fichier.name)
      }
    }
    publie.value = { logement, photosRefusees }
    Object.assign(saisie, vierge())
    photos.value = []
  } catch (e) {
    if (e instanceof ErreurApi) {
      erreurs.value = e.champs
      erreurGenerale.value = e.detail
    } else {
      erreurGenerale.value = 'Publication impossible. Réessayez.'
    }
  } finally {
    envoi.value = false
  }
}
</script>

<template>
  <section>
    <h1>Publier un logement</h1>
    <EtatChargement :chargement="chargement" :erreur="erreur" @reessayer="recharger">
      <div v-if="!compteBailleur.valide" class="carte" role="status">
        <p><strong>Compte non validé.</strong> Vous pourrez publier dès que l’administrateur aura validé vos pièces.</p>
        <RouterLink class="bouton" :to="{ name: compteBailleur.inexistant ? 'B01' : 'B02' }">
          {{ compteBailleur.inexistant ? 'Créer mon compte' : 'Voir mon statut' }}
        </RouterLink>
      </div>
      <div v-else-if="publie" class="carte" role="status">
        <p><strong>Annonce publiée :</strong> {{ publie.logement.titre }}.</p>
        <MessageRetour
          v-if="publie.photosRefusees.length"
          type="erreur"
          :message="`Photos refusées : ${publie.photosRefusees.join(', ')}. Une annonce sans photo n’apparaît pas au catalogue.`"
        />
        <div class="actions">
          <RouterLink class="bouton" :to="{ name: 'B04' }">Voir mes annonces</RouterLink>
          <button type="button" class="bouton-discret" @click="publie = null">Publier un autre logement</button>
        </div>
      </div>
      <form v-else class="formulaire" novalidate @submit.prevent="publier">
        <MessageRetour type="erreur" :message="erreurGenerale" />
        <ChampFormulaire id="titre" libelle="Nom du logement" obligatoire :erreur="erreurs.titre">
          <input id="titre" v-model="saisie.titre" maxlength="120" required />
        </ChampFormulaire>
        <ChampFormulaire id="type" libelle="Type" obligatoire>
          <select id="type" v-model="saisie.type">
            <option v-for="(libelle, code) in TYPES_LOGEMENT" :key="code" :value="code">{{ libelle }}</option>
          </select>
        </ChampFormulaire>
        <ChampFormulaire id="campus" libelle="Campus proche" obligatoire>
          <select id="campus" v-model="saisie.campus">
            <option v-for="(libelle, code) in CAMPUS" :key="code" :value="code">{{ libelle }}</option>
          </select>
        </ChampFormulaire>
        <ChampFormulaire id="adresse" libelle="Adresse (visible des seuls étudiants inscrits)" obligatoire :erreur="erreurs.adresse">
          <input id="adresse" v-model="saisie.adresse" maxlength="255" required />
        </ChampFormulaire>
        <ChampFormulaire id="distanceMinutes" libelle="Distance du campus (minutes)" obligatoire :erreur="erreurs.distanceMinutes">
          <input id="distanceMinutes" v-model.number="saisie.distanceMinutes" type="number" min="0" step="1" required />
        </ChampFormulaire>
        <ChampFormulaire
          id="loyerMensuelFcfa"
          libelle="Loyer mensuel (FCFA)"
          obligatoire
          :aide="entier(saisie.loyerMensuelFcfa) ? `Soit ${formaterFcfa(loyerAnnuel(saisie.loyerMensuelFcfa!))} par an.` : 'Au moins 1 000 FCFA.'"
          :erreur="erreurs.loyerMensuelFcfa"
        >
          <input id="loyerMensuelFcfa" v-model.number="saisie.loyerMensuelFcfa" type="number" min="1000" step="1" required />
        </ChampFormulaire>
        <ChampFormulaire id="cautionFcfa" libelle="Caution ou montant de réservation (FCFA)" aide="Facultative. Sans caution, la réservation en ligne n’est pas proposée." :erreur="erreurs.cautionFcfa">
          <input id="cautionFcfa" v-model.number="saisie.cautionFcfa" type="number" min="1" step="1" />
        </ChampFormulaire>
        <ChampFormulaire id="nombrePieces" libelle="Nombre de pièces">
          <input id="nombrePieces" v-model.number="saisie.nombrePieces" type="number" min="1" step="1" />
        </ChampFormulaire>
        <ChampFormulaire id="placesTotal" libelle="Nombre de places">
          <input id="placesTotal" v-model.number="saisie.placesTotal" type="number" min="1" step="1" />
        </ChampFormulaire>
        <div class="choix"><label><input v-model="saisie.visiteDisponible" type="checkbox" /> Visite disponible</label></div>
        <fieldset>
          <legend>Équipements</legend>
          <div class="choix">
            <label v-for="(libelle, code) in EQUIPEMENTS" :key="code"><input v-model="saisie.equipements" type="checkbox" :value="code" /> {{ libelle }}</label>
          </div>
        </fieldset>
        <TeleversementPhotos id="photos" v-model="photos" libelle="Photos (au moins une)" />
        <p v-if="erreurs.photos" class="message-erreur" role="alert">{{ erreurs.photos }}</p>
        <p class="rappel-contact">Aucun appel ni échange direct : les étudiants passent par LogeCampus.</p>
        <div class="actions">
          <button type="submit" class="bouton" :disabled="envoi">{{ envoi ? 'Publication…' : 'Publier' }}</button>
        </div>
      </form>
    </EtatChargement>
  </section>
</template>

<style scoped>
.message-erreur { color: var(--erreur); font-weight: 600; }
</style>
