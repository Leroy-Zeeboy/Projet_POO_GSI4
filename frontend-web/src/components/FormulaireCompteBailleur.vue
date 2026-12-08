<!--
  Formulaire du compte bailleur (B01, nouvelle soumission en B02 ; EF-05, EF-06).
  RG-02 : le téléphone de retrait est saisi ici et envoyé une seule fois ; il n'est jamais réaffiché.
-->
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ErreurApi } from '@/api/client'
import { creerCompteBailleur, soumettreANouveau } from '@/api/services/comptes'
import type { CompteBailleur, Operateur } from '@/api/types'
import { configuration } from '@/config'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import { OPERATEURS } from '@/utils/libelles'
import { controlerPiece, normaliserNumero, numeroMobileMoneyValide } from '@/utils/validation'

const props = withDefaults(defineProps<{ mode?: 'creation' | 'correction' }>(), { mode: 'creation' })
const emit = defineEmits<{ enregistre: [compte: CompteBailleur] }>()

const saisie = reactive({
  nomComplet: '',
  telephoneRetrait: '',
  operateurRetrait: 'MTN' as Operateur,
  typePiece: 'CNI' as 'CNI' | 'PASSEPORT',
  numeroPiece: '',
  adresse: '',
})
const fichiers = reactive<{ pieceIdentite: File | null; preuvePropriete: File | null }>({ pieceIdentite: null, preuvePropriete: null })
const erreurs = ref<Record<string, string>>({})
const erreurGenerale = ref<string | null>(null)
const envoi = ref(false)

function choisirFichier(cle: 'pieceIdentite' | 'preuvePropriete', evenement: Event) {
  fichiers[cle] = (evenement.target as HTMLInputElement).files?.[0] ?? null
}

function controler(): boolean {
  const e: Record<string, string> = {}
  if (saisie.nomComplet.trim().length < 3) e.nomComplet = 'Le nom complet est obligatoire.'
  if (!numeroMobileMoneyValide(saisie.telephoneRetrait)) e.telephoneRetrait = 'Saisissez un numéro Mobile Money camerounais (ex. 677123456).'
  if (!saisie.numeroPiece.trim()) e.numeroPiece = 'Le numéro de pièce est obligatoire.'
  if (!saisie.adresse.trim()) e.adresse = 'L’adresse est obligatoire.'
  const piece = controlerPiece(fichiers.pieceIdentite, configuration.photoTailleMaxMo)
  if (piece) e.pieceIdentite = piece
  const preuve = controlerPiece(fichiers.preuvePropriete, configuration.photoTailleMaxMo)
  if (preuve) e.preuvePropriete = preuve
  erreurs.value = e
  return Object.keys(e).length === 0
}

async function envoyer() {
  erreurGenerale.value = null
  if (!controler()) return
  const formulaire = new FormData()
  formulaire.append('nomComplet', saisie.nomComplet.trim())
  formulaire.append('telephoneRetrait', normaliserNumero(saisie.telephoneRetrait))
  formulaire.append('operateurRetrait', saisie.operateurRetrait)
  formulaire.append('typePiece', saisie.typePiece)
  formulaire.append('numeroPiece', saisie.numeroPiece.trim())
  formulaire.append('adresse', saisie.adresse.trim())
  formulaire.append('pieceIdentite', fichiers.pieceIdentite!)
  formulaire.append('preuvePropriete', fichiers.preuvePropriete!)
  envoi.value = true
  try {
    const compte = props.mode === 'creation' ? await creerCompteBailleur(formulaire) : await soumettreANouveau(formulaire)
    saisie.telephoneRetrait = ''
    emit('enregistre', compte)
  } catch (e) {
    if (e instanceof ErreurApi) {
      erreurs.value = e.champs
      erreurGenerale.value = e.detail
    } else {
      erreurGenerale.value = 'Envoi impossible. Réessayez.'
    }
  } finally {
    envoi.value = false
  }
}
</script>

<template>
  <form class="formulaire" novalidate @submit.prevent="envoyer">
    <MessageRetour type="erreur" :message="erreurGenerale" />
    <ChampFormulaire id="nomComplet" libelle="Nom complet" obligatoire :erreur="erreurs.nomComplet">
      <input id="nomComplet" v-model="saisie.nomComplet" autocomplete="name" required />
    </ChampFormulaire>
    <ChampFormulaire
      id="telephoneRetrait"
      libelle="Téléphone d’inscription et de retrait Mobile Money"
      obligatoire
      aide="Il sert seulement à l’inscription et aux retraits : il n’est jamais montré aux étudiants."
      :erreur="erreurs.telephoneRetrait"
    >
      <input id="telephoneRetrait" v-model="saisie.telephoneRetrait" type="tel" inputmode="numeric" autocomplete="tel" required aria-describedby="telephoneRetrait-aide" />
    </ChampFormulaire>
    <fieldset>
      <legend>Opérateur de retrait</legend>
      <div class="choix">
        <label v-for="(libelle, code) in OPERATEURS" :key="code"><input v-model="saisie.operateurRetrait" type="radio" name="operateurRetrait" :value="code" /> {{ libelle }}</label>
      </div>
    </fieldset>
    <fieldset>
      <legend>Pièce d’identité</legend>
      <div class="choix">
        <label><input v-model="saisie.typePiece" type="radio" name="typePiece" value="CNI" /> CNI</label>
        <label><input v-model="saisie.typePiece" type="radio" name="typePiece" value="PASSEPORT" /> Passeport</label>
      </div>
      <ChampFormulaire id="numeroPiece" :libelle="saisie.typePiece === 'CNI' ? 'Numéro de CNI' : 'Numéro de passeport'" obligatoire :erreur="erreurs.numeroPiece">
        <input id="numeroPiece" v-model="saisie.numeroPiece" required />
      </ChampFormulaire>
      <ChampFormulaire id="pieceIdentite" libelle="Pièce d’identité (image ou PDF)" obligatoire :erreur="erreurs.pieceIdentite">
        <input id="pieceIdentite" type="file" accept="image/*,application/pdf" required @change="choisirFichier('pieceIdentite', $event)" />
      </ChampFormulaire>
    </fieldset>
    <ChampFormulaire id="adresse" libelle="Adresse" obligatoire :erreur="erreurs.adresse">
      <input id="adresse" v-model="saisie.adresse" autocomplete="street-address" required />
    </ChampFormulaire>
    <ChampFormulaire id="preuvePropriete" libelle="Preuve de propriété ou mandat (image ou PDF)" obligatoire :erreur="erreurs.preuvePropriete">
      <input id="preuvePropriete" type="file" accept="image/*,application/pdf" required @change="choisirFichier('preuvePropriete', $event)" />
    </ChampFormulaire>
    <div class="actions">
      <button type="submit" class="bouton" :disabled="envoi">{{ envoi ? 'Envoi…' : mode === 'creation' ? 'Créer mon compte' : 'Soumettre à nouveau' }}</button>
    </div>
  </form>
</template>
