<!-- A02 — Compte de collecte (EF-57, EF-40, RG-09). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { ref } from 'vue'
import { lireCompteCollecte, listerTransactionsCollecte } from '@/api/services/paiements'
import type { NatureTransaction, StatutPaiement } from '@/api/types'
import CarteMontant from '@/components/CarteMontant.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import PastilleStatut from '@/components/PastilleStatut.vue'
import { useChargement } from '@/composables/useChargement'
import { formaterFcfa } from '@/utils/argent'
import { formaterDateHeure } from '@/utils/dates'
import { NATURES_TRANSACTION, OPERATEURS } from '@/utils/libelles'
import { statutAffiche } from '@/utils/statuts'

const nature = ref<NatureTransaction | ''>('')
const statut = ref<StatutPaiement | ''>('')
const { donnee: compte, chargement, erreur, recharger } = useChargement(() => lireCompteCollecte(), () => false)
const { donnee: transactions, chargement: chargementT, erreur: erreurT, vide, recharger: rechargerT } = useChargement(
  () => listerTransactionsCollecte({ nature: nature.value || undefined, statut: statut.value || undefined }),
  (p) => p.elements.length === 0,
)
const STATUTS: StatutPaiement[] = ['EN_ATTENTE', 'CONFIRME', 'ECHEC', 'REMBOURSE']
</script>

<template>
  <section>
    <h1>Compte de collecte</h1>
    <EtatChargement :chargement="chargement" :erreur="erreur" @reessayer="recharger">
      <div v-if="compte" class="grille">
        <CarteMontant libelle="Liquidités" :montant-fcfa="compte.liquiditesFcfa" />
        <CarteMontant libelle="Soldes dus aux bailleurs" :montant-fcfa="compte.soldesDusBailleursFcfa" />
        <CarteMontant libelle="Encaissements nets" :montant-fcfa="compte.encaissementsNetsFcfa" />
      </div>
      <p v-if="compte" class="maj">Mis à jour le {{ formaterDateHeure(compte.misAJourLe) }}</p>
    </EtatChargement>

    <h2>Transactions</h2>
    <div class="filtres">
      <label>Type
        <select v-model="nature" @change="rechargerT">
          <option value="">Tous</option>
          <option v-for="(libelle, code) in NATURES_TRANSACTION" :key="code" :value="code">{{ libelle }}</option>
        </select>
      </label>
      <label>Statut
        <select v-model="statut" @change="rechargerT">
          <option value="">Tous</option>
          <option v-for="s in STATUTS" :key="s" :value="s">{{ statutAffiche('paiement', s).libelle }}</option>
        </select>
      </label>
    </div>
    <EtatChargement :chargement="chargementT" :erreur="erreurT" :vide="vide" message-vide="Aucune transaction." @reessayer="rechargerT">
      <div class="tableau-defilant">
        <table>
          <caption class="sr-only">Transactions du compte de collecte</caption>
          <thead>
            <tr><th scope="col">Date</th><th scope="col">Type</th><th scope="col">Montant</th><th scope="col">Référence</th><th scope="col">Logement</th><th scope="col">Opérateur</th><th scope="col">Bailleur</th><th scope="col">Statut</th></tr>
          </thead>
          <tbody>
            <tr v-for="t in transactions?.elements" :key="t.id">
              <td>{{ formaterDateHeure(t.le) }}</td>
              <td>{{ NATURES_TRANSACTION[t.nature] }}</td>
              <td>{{ formaterFcfa(t.montantFcfa) }}</td>
              <td>{{ t.referenceOperateur ?? '—' }}</td>
              <td>{{ t.logementId ? t.logementId.slice(-6) : '—' }}</td>
              <td>{{ OPERATEURS[t.operateur] }}</td>
              <td>{{ t.bailleurId ? t.bailleurId.slice(-6) : '—' }}</td>
              <td><PastilleStatut domaine="paiement" :statut="t.statut" /></td>
            </tr>
          </tbody>
        </table>
      </div>
    </EtatChargement>
  </section>
</template>

<style scoped>
.maj { opacity: 0.8; }
.filtres { display: flex; gap: 12px; flex-wrap: wrap; margin-bottom: 12px; }
.filtres label { display: flex; flex-direction: column; gap: 4px; font-weight: 600; }
h2 { margin-top: 24px; }
</style>
