<!-- A01 — Validation des bailleurs (EF-56, EF-06, RG-03). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { ref } from 'vue'
import { listerComptesBailleurs, obtenirUrlPiece, deciderCompteBailleur } from '@/api/services/comptes'
import type { DecisionBailleur, DossierBailleur } from '@/api/types'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import LigneListe from '@/components/LigneListe.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import PastilleStatut from '@/components/PastilleStatut.vue'
import { messageErreur, useChargement } from '@/composables/useChargement'
import { formaterDateHeure } from '@/utils/dates'

const { donnee, chargement, erreur, recharger } = useChargement(() => listerComptesBailleurs('EN_ATTENTE'), (p) => p.contenu.length === 0)
const selection = ref<DossierBailleur | null>(null)
const motif = ref('')
const erreurMotif = ref<string | null>(null)
const retour = ref<{ type: 'succes' | 'erreur'; message: string } | null>(null)
const envoi = ref(false)

const LIBELLES_DECISION: Record<DecisionBailleur['decision'], string> = {
  VALIDER: 'Compte validé.',
  DEMANDER_CORRECTION: 'Correction demandée au bailleur.',
  REFUSER: 'Compte refusé.',
}

function ouvrir(dossier: DossierBailleur) {
  selection.value = dossier
  motif.value = ''
  erreurMotif.value = null
  retour.value = null
}

async function voirPiece(pieceId: string) {
  if (!selection.value) return
  try {
    const { url } = await obtenirUrlPiece(selection.value.id, pieceId)
    window.open(url, '_blank', 'noopener')
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
  }
}

async function decider(decision: DecisionBailleur['decision']) {
  if (!selection.value) return
  if (decision !== 'VALIDER' && !motif.value.trim()) {
    erreurMotif.value = 'Le motif est obligatoire pour demander une correction ou refuser.'
    return
  }
  envoi.value = true
  try {
    await deciderCompteBailleur(selection.value.id, { decision, motif: motif.value.trim() || undefined })
    retour.value = { type: 'succes', message: `${selection.value.nomComplet} : ${LIBELLES_DECISION[decision]}` }
    selection.value = null
    await recharger()
  } catch (e) {
    retour.value = { type: 'erreur', message: messageErreur(e) }
  } finally {
    envoi.value = false
  }
}
</script>

<template>
  <section>
    <h1>Validation des bailleurs</h1>
    <MessageRetour v-if="retour" :type="retour.type" :message="retour.message" />
    <EtatChargement :chargement="chargement" :erreur="erreur" :vide="!selection && (donnee?.contenu.length ?? 0) === 0" message-vide="Aucun dossier à vérifier." @reessayer="recharger">
      <div v-if="selection" class="carte">
        <h2>{{ selection.nomComplet }} <PastilleStatut domaine="bailleur" :statut="selection.statut" /></h2>
        <p role="note" class="mise-en-garde">
          Contrôlez que le nom figure à l’identique sur la pièce d’identité et sur la preuve de propriété ou le mandat.
        </p>
        <dl>
          <dt>Pièce</dt><dd>{{ selection.typePiece === 'CNI' ? 'CNI' : 'Passeport' }} n° {{ selection.numeroPiece }}</dd>
          <dt>Adresse</dt><dd>{{ selection.adresse }}</dd>
          <dt>Numéro de retrait</dt><dd>{{ selection.numeroRetraitMasque }}</dd>
          <dt>Soumis le</dt><dd>{{ formaterDateHeure(selection.soumisLe) }}</dd>
        </dl>
        <h3>Pièces reçues</h3>
        <ul>
          <li v-for="piece in selection.pieces" :key="piece.id">
            {{ piece.nature === 'IDENTITE' ? 'Pièce d’identité' : 'Preuve de propriété ou mandat' }} ({{ piece.typeMime }})
            <button type="button" class="bouton-discret" @click="voirPiece(piece.id)">Consulter</button>
          </li>
        </ul>
        <ChampFormulaire id="motif" libelle="Motif (obligatoire pour une correction ou un refus)" :erreur="erreurMotif">
          <textarea id="motif" v-model="motif" maxlength="500" />
        </ChampFormulaire>
        <div class="actions">
          <button type="button" class="bouton" :disabled="envoi" @click="decider('VALIDER')">Valider</button>
          <button type="button" class="bouton-discret" :disabled="envoi" @click="decider('DEMANDER_CORRECTION')">Demander une correction</button>
          <button type="button" class="bouton-danger" :disabled="envoi" @click="decider('REFUSER')">Refuser</button>
          <button type="button" class="bouton-discret" @click="selection = null">Retour à la file</button>
        </div>
      </div>
      <ul v-else class="liste">
        <LigneListe v-for="dossier in donnee?.contenu" :key="dossier.id" :titre="dossier.nomComplet" :details="`Soumis le ${formaterDateHeure(dossier.soumisLe)} · ${dossier.pieces.length} pièce(s)`">
          <template #pastille><PastilleStatut domaine="bailleur" :statut="dossier.statut" /></template>
          <template #action><button type="button" class="bouton" @click="ouvrir(dossier)">Vérifier</button></template>
        </LigneListe>
      </ul>
    </EtatChargement>
  </section>
</template>

<style scoped>
.mise-en-garde { border-left: 4px solid var(--accent); padding-left: 10px; }
dl { display: grid; grid-template-columns: max-content 1fr; gap: 6px 16px; }
dt { font-weight: 600; }
dd { margin: 0; }
</style>
