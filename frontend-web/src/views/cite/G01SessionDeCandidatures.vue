<!-- G01 — Session de candidatures (EF-49, RG-14). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { reactive, ref } from 'vue'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import LigneListe from '@/components/LigneListe.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import PastilleStatut from '@/components/PastilleStatut.vue'
import SousNavigation from '@/components/SousNavigation.vue'
import { messageErreur, useChargement } from '@/composables/useChargement'
import { formaterFcfa } from '@/utils/argent'
import { formaterDateHeure } from '@/utils/dates'
import {
  anneeAcademiqueValide,
  cloturerSession,
  creerSession,
  LIENS_CITE,
  listerSessions,
  ouvrirSession,
  type Session,
} from './cite'

const { donnee: sessions, chargement, erreur, vide, recharger } = useChargement(listerSessions)
const formulaire = reactive({ residence: '', anneeAcademique: '', chambresDisponibles: '', cautionFcfa: '' })
const erreurs = reactive<Record<string, string | null>>({})
const retour = ref<{ type: 'succes' | 'erreur'; message: string } | null>(null)
const envoi = ref(false)

function entierPositif(valeur: string | number, minimum: number): number | null {
  const n = Number(valeur)
  return String(valeur).trim() !== '' && Number.isInteger(n) && n >= minimum ? n : null
}

function valider(): boolean {
  erreurs.residence = formulaire.residence.trim() ? null : 'La résidence est obligatoire.'
  erreurs.anneeAcademique = anneeAcademiqueValide(formulaire.anneeAcademique) ? null : 'Format attendu : 2026-2027.'
  erreurs.chambresDisponibles = entierPositif(formulaire.chambresDisponibles, 1) === null ? 'Indiquez au moins une chambre.' : null
  erreurs.cautionFcfa = entierPositif(formulaire.cautionFcfa, 0) === null ? 'La caution est un montant entier en FCFA.' : null
  return Object.values(erreurs).every((e) => !e)
}

async function creer() {
  if (!valider()) return
  envoi.value = true
  try {
    const session = await creerSession({
      residence: formulaire.residence.trim(),
      anneeAcademique: formulaire.anneeAcademique.trim(),
      chambresDisponibles: Number(formulaire.chambresDisponibles),
      cautionFcfa: Number(formulaire.cautionFcfa),
    })
    retour.value = { type: 'succes', message: `Session créée : ${session.residence}. Les critères sont publiés.` }
    Object.assign(formulaire, { residence: '', anneeAcademique: '', chambresDisponibles: '', cautionFcfa: '' })
    await recharger()
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
  } finally {
    envoi.value = false
  }
}

async function agir(session: Session, action: 'ouvrir' | 'cloturer') {
  const texte = action === 'ouvrir'
    ? `Ouvrir « ${session.residence} » aux candidatures ?`
    : `Clôturer « ${session.residence} » ? Plus aucune candidature ne sera reçue.`
  if (!window.confirm(texte)) return
  try {
    await (action === 'ouvrir' ? ouvrirSession(session.id) : cloturerSession(session.id))
    retour.value = { type: 'succes', message: action === 'ouvrir' ? 'Session ouverte.' : 'Session clôturée : classement en étude.' }
    await recharger()
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
  }
}

function criteres(s: Session): string {
  const k = s.criteres
  return `Inscription active ${k.poidsInscriptionActive} · Éloignement ${k.poidsEloignement} (maximum à ${k.plafondEloignementKm} km) · Situation sociale ${k.poidsSituationSociale}`
}
</script>

<template>
  <section>
    <SousNavigation libelle="Espace cité universitaire" :liens="LIENS_CITE" />
    <h1>Session de candidatures</h1>
    <MessageRetour v-if="retour" :type="retour.type" :message="retour.message" />

    <form class="carte" novalidate @submit.prevent="creer">
      <h2>Nouvelle session</h2>
      <p class="aide">Les critères (inscription active, éloignement, situation sociale) et leurs poids sont publiés dès la création, avant l’ouverture. Ils ne changent plus ensuite.</p>
      <ChampFormulaire id="residence" libelle="Résidence" :erreur="erreurs.residence" obligatoire>
        <input id="residence" v-model="formulaire.residence" maxlength="150" />
      </ChampFormulaire>
      <ChampFormulaire id="anneeAcademique" libelle="Année académique" aide="Par exemple 2026-2027" :erreur="erreurs.anneeAcademique" obligatoire>
        <input id="anneeAcademique" v-model="formulaire.anneeAcademique" placeholder="2026-2027" />
      </ChampFormulaire>
      <ChampFormulaire id="chambresDisponibles" libelle="Chambres disponibles" :erreur="erreurs.chambresDisponibles" obligatoire>
        <input id="chambresDisponibles" v-model="formulaire.chambresDisponibles" type="number" min="1" step="1" />
      </ChampFormulaire>
      <ChampFormulaire id="cautionFcfa" libelle="Caution (FCFA)" :erreur="erreurs.cautionFcfa" obligatoire>
        <input id="cautionFcfa" v-model="formulaire.cautionFcfa" type="number" min="0" step="1" />
      </ChampFormulaire>
      <button type="submit" class="bouton" :disabled="envoi">Créer la session</button>
    </form>

    <h2>Sessions</h2>
    <EtatChargement :chargement="chargement" :erreur="erreur" :vide="vide" message-vide="Aucune session pour le moment." @reessayer="recharger">
      <ul class="liste">
        <LigneListe
          v-for="s in sessions ?? []"
          :key="s.id"
          :titre="`${s.residence} — ${s.anneeAcademique}`"
          :details="`${s.chambresDisponibles} chambre(s) · caution ${formaterFcfa(s.cautionFcfa)} · critères publiés le ${formaterDateHeure(s.criteres.publiesLe)}`"
        >
          <small>{{ criteres(s) }}</small>
          <template #pastille><PastilleStatut domaine="sessionCite" :statut="s.etat" /></template>
          <template #action>
            <button v-if="s.etat === 'FERMEE'" type="button" class="bouton" @click="agir(s, 'ouvrir')">Ouvrir</button>
            <button v-else-if="s.etat === 'OUVERTE'" type="button" class="bouton" @click="agir(s, 'cloturer')">Clôturer</button>
            <RouterLink v-else :to="{ name: 'G02', query: { session: s.id } }">Voir le classement</RouterLink>
          </template>
        </LigneListe>
      </ul>
    </EtatChargement>
  </section>
</template>

<style scoped>
.liste { padding: 0; }
.aide { opacity: 0.85; }
form { margin-bottom: 24px; max-width: 560px; }
</style>
