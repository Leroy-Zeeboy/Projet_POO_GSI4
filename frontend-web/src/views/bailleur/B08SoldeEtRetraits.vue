<!-- B08 — Solde et retraits (EF-40, EF-41, RG-02, RG-10). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { ref } from 'vue'
import { ErreurApi, nouvelleCle } from '@/api/client'
import { demanderRetrait, lireMonSolde, lireRetrait, listerMesMouvements, listerMesRetraits } from '@/api/services/paiements'
import type { Retrait } from '@/api/types'
import CarteMontant from '@/components/CarteMontant.vue'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import LigneListe from '@/components/LigneListe.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import PastilleStatut from '@/components/PastilleStatut.vue'
import { useChargement } from '@/composables/useChargement'
import { useSuivi } from '@/composables/useSuivi'
import { formaterFcfa } from '@/utils/argent'
import { formaterDateHeure } from '@/utils/dates'
import { NATURES_MOUVEMENT, OPERATEURS } from '@/utils/libelles'
import { controlerRetrait } from '@/utils/validation'

const { donnee: solde, chargement, erreur, recharger } = useChargement(() => lireMonSolde(), () => false)
const { donnee: mouvements, chargement: chargementMouvements, erreur: erreurMouvements, recharger: rechargerMouvements } = useChargement(
  () => listerMesMouvements(),
  (p) => p.elements.length === 0,
)
const { donnee: retraits, recharger: rechargerRetraits } = useChargement(() => listerMesRetraits(), (p) => p.elements.length === 0)

const montant = ref<number | null>(null)
const erreurMontant = ref<string | null>(null)
const retour = ref<{ type: 'succes' | 'erreur' | 'info'; message: string } | null>(null)
const envoi = ref(false)
let cle = nouvelleCle()
const { suivre } = useSuivi(lireRetrait)

async function toutRecharger() {
  await Promise.all([recharger(), rechargerMouvements(), rechargerRetraits()])
}

function finRetrait(r: Retrait) {
  retour.value =
    r.statut === 'CONFIRME'
      ? { type: 'succes', message: `Retrait de ${formaterFcfa(r.montantFcfa)} versé sur le ${r.numeroRetraitMasque}.` }
      : { type: 'erreur', message: `Retrait en échec : ${r.motifEchec ?? 'l’opérateur a refusé le versement'}. Le montant a été recrédité.` }
  void toutRecharger()
}

async function retirer() {
  if (!solde.value) return
  erreurMontant.value = controlerRetrait(montant.value ?? 0, solde.value.soldeFcfa)
  if (erreurMontant.value) return
  envoi.value = true
  try {
    const r = await demanderRetrait(montant.value!, cle)
    cle = nouvelleCle()
    montant.value = null
    retour.value = { type: 'info', message: `Retrait de ${formaterFcfa(r.montantFcfa)} en attente de l’opérateur.` }
    await toutRecharger()
    suivre(r.id, finRetrait, () => undefined)
  } catch (e) {
    // Après une coupure réseau, on garde la clé : un nouvel envoi ne crée pas un second retrait.
    if (!(e instanceof ErreurApi && e.statut === 0)) cle = nouvelleCle()
    const liquidites = e instanceof ErreurApi && e.type?.endsWith('liquidites-insuffisantes')
    const insuffisant = e instanceof ErreurApi && e.type?.endsWith('solde-insuffisant')
    retour.value = {
      type: 'erreur',
      message: insuffisant ? 'Solde insuffisant.' : liquidites ? 'Retrait momentanément impossible : réessayez plus tard.' : e instanceof ErreurApi ? e.detail : 'Retrait impossible.',
    }
  } finally {
    envoi.value = false
  }
}
</script>

<template>
  <section>
    <h1>Solde et retraits</h1>
    <MessageRetour v-if="retour" :type="retour.type" :message="retour.message" />
    <EtatChargement :chargement="chargement" :erreur="erreur" @reessayer="recharger">
      <div v-if="solde" class="grille">
        <CarteMontant libelle="Solde virtuel" :montant-fcfa="solde.soldeFcfa" />
        <div class="carte">
          <p>Numéro de retrait</p>
          <p class="numero">{{ solde.numeroRetraitMasque }}</p>
          <p>{{ OPERATEURS[solde.operateurRetrait] }} · seul numéro autorisé pour les retraits</p>
        </div>
      </div>
      <form v-if="solde" class="carte formulaire espace-haut" novalidate @submit.prevent="retirer">
        <h2>Retirer</h2>
        <p v-if="solde.soldeFcfa === 0" role="status">Solde nul : aucun retrait possible pour le moment.</p>
        <template v-else>
          <ChampFormulaire id="montantRetrait" libelle="Montant à retirer (FCFA)" obligatoire :aide="`Au plus ${formaterFcfa(solde.soldeFcfa)}.`" :erreur="erreurMontant">
            <input id="montantRetrait" v-model.number="montant" type="number" min="1" :max="solde.soldeFcfa" step="1" inputmode="numeric" aria-describedby="montantRetrait-aide" />
          </ChampFormulaire>
          <button type="submit" class="bouton" :disabled="envoi">{{ envoi ? 'Envoi…' : `Retirer vers le ${solde.numeroRetraitMasque}` }}</button>
        </template>
      </form>
    </EtatChargement>

    <h2>Retraits</h2>
    <ul v-if="retraits?.elements.length" class="liste">
      <LigneListe v-for="r in retraits.elements" :key="r.id" :titre="formaterFcfa(r.montantFcfa)" :details="`Demandé le ${formaterDateHeure(r.demandeLe)} · vers le ${r.numeroRetraitMasque}`">
        <template #pastille><PastilleStatut domaine="paiement" :statut="r.statut" /></template>
      </LigneListe>
    </ul>
    <p v-else>Aucun retrait.</p>

    <h2>Mouvements</h2>
    <EtatChargement :chargement="chargementMouvements" :erreur="erreurMouvements" :vide="(mouvements?.elements.length ?? 0) === 0" message-vide="Aucun mouvement." @reessayer="rechargerMouvements">
      <div class="tableau-defilant">
        <table>
          <caption class="sr-only">Mouvements du solde virtuel</caption>
          <thead><tr><th scope="col">Date</th><th scope="col">Nature</th><th scope="col">Référence</th><th scope="col">Montant</th></tr></thead>
          <tbody>
            <tr v-for="m in mouvements?.elements" :key="m.id">
              <td>{{ formaterDateHeure(m.le) }}</td>
              <td>{{ NATURES_MOUVEMENT[m.nature] }}</td>
              <td>{{ m.reference ?? '—' }}</td>
              <td :class="m.sens === 'CREDIT' ? 'credit' : 'debit'">{{ m.sens === 'CREDIT' ? '+' : '−' }} {{ formaterFcfa(m.montantFcfa) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </EtatChargement>
  </section>
</template>

<style scoped>
.numero { font-size: 1.4rem; font-weight: 700; letter-spacing: 1px; }
.credit { color: var(--vert); font-weight: 600; }
.debit { color: var(--erreur); font-weight: 600; }
h2 { margin-top: 24px; }
</style>
