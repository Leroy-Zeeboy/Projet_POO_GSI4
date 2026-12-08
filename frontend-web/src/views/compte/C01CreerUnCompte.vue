<!-- C01 — Créer un compte (EF-04, EF-05) : en libre-service, sans intervention de l'administrateur. -->
<script setup lang="ts">
import { reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { ErreurApi } from '@/api/client'
import { creerCompte } from '@/api/services/comptes'
import type { ProfilInscription } from '@/api/types'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import { messageErreur } from '@/composables/useChargement'
import { useSession } from '@/stores/session'
import { normaliserNumero, numeroMobileMoneyValide } from '@/utils/validation'

const router = useRouter()
const session = useSession()

const PROFILS: { valeur: ProfilInscription; titre: string; texte: string }[] = [
  { valeur: 'ETUDIANT', titre: 'Je suis étudiant', texte: 'Je cherche un logement près de mon campus.' },
  { valeur: 'BAILLEUR', titre: 'Je suis bailleur', texte: 'Je loue des logements ; mes pièces seront vérifiées avant ma première publication.' },
]

const saisie = reactive({ profil: '' as ProfilInscription | '', nomComplet: '', email: '', telephoneInscription: '', motDePasse: '', confirmation: '' })
const erreurs = ref<Record<string, string>>({})
const envoi = ref(false)
const retour = ref<string | null>(null)

function controler(): Record<string, string> {
  const e: Record<string, string> = {}
  if (!saisie.profil) e.profil = 'Choisissez votre profil.'
  if (saisie.nomComplet.trim().length < 3) e.nomComplet = 'Le nom complet est obligatoire (3 caractères au moins).'
  if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(saisie.email.trim())) e.email = 'Adresse e-mail invalide.'
  if (!numeroMobileMoneyValide(saisie.telephoneInscription)) e.telephoneInscription = 'Numéro camerounais attendu (6XXXXXXXX).'
  if (saisie.motDePasse.length < 10) e.motDePasse = 'Le mot de passe compte 10 caractères au moins.'
  else if (saisie.motDePasse.toLowerCase() === saisie.email.trim().toLowerCase()) e.motDePasse = 'Le mot de passe doit être différent de l’e-mail.'
  if (saisie.confirmation !== saisie.motDePasse) e.confirmation = 'Les deux mots de passe diffèrent.'
  return e
}

async function valider() {
  retour.value = null
  erreurs.value = controler()
  if (Object.keys(erreurs.value).length || !saisie.profil) return
  envoi.value = true
  try {
    const compte = await creerCompte({
      profil: saisie.profil,
      nomComplet: saisie.nomComplet.trim(),
      email: saisie.email.trim(),
      telephoneInscription: normaliserNumero(saisie.telephoneInscription),
      motDePasse: saisie.motDePasse,
    })
    // Le bailleur poursuit par le dépôt de ses pièces (B01) ; l'étudiant par le catalogue.
    const cible = router.resolve({ name: compte.profil === 'BAILLEUR' ? 'B01' : 'E01' }).fullPath
    if (await session.ouvrirApresInscription([compte.profil], cible)) await router.push(cible)
  } catch (e) {
    if (e instanceof ErreurApi && e.statut === 400 && Object.keys(e.champs).length) erreurs.value = e.champs
    // Page publique : un refus d'accès ou une panne serveur n'a rien à voir avec une session de l'utilisateur.
    else if (e instanceof ErreurApi && (e.statut === 401 || e.statut === 403 || e.statut === 404 || e.statut >= 500))
      retour.value = 'La création de compte est indisponible pour le moment. Réessayez dans quelques minutes.'
    else retour.value = messageErreur(e)
  } finally {
    envoi.value = false
  }
}
</script>

<template>
  <section class="carte formulaire">
    <h1>Créer un compte</h1>
    <p>Gratuit et immédiat. Champs marqués * obligatoires. Votre numéro n’est jamais montré aux autres utilisateurs.</p>
    <form novalidate @submit.prevent="valider">
      <fieldset class="profils" :aria-describedby="erreurs.profil ? 'profil-erreur' : undefined">
        <legend>Profil<span aria-hidden="true"> *</span></legend>
        <label v-for="p in PROFILS" :key="p.valeur" class="profil" :class="{ choisi: saisie.profil === p.valeur }">
          <input v-model="saisie.profil" type="radio" name="profil" :value="p.valeur" />
          <span><strong>{{ p.titre }}</strong><br />{{ p.texte }}</span>
        </label>
        <small v-if="erreurs.profil" id="profil-erreur" class="message-erreur" role="alert">{{ erreurs.profil }}</small>
      </fieldset>
      <ChampFormulaire id="nomComplet" libelle="Nom complet" obligatoire :erreur="erreurs.nomComplet">
        <input id="nomComplet" v-model="saisie.nomComplet" autocomplete="name" required />
      </ChampFormulaire>
      <ChampFormulaire id="email" libelle="Adresse e-mail" obligatoire aide="Elle sert d’identifiant de connexion." :erreur="erreurs.email">
        <input id="email" v-model="saisie.email" type="email" autocomplete="email" required />
      </ChampFormulaire>
      <ChampFormulaire id="telephoneInscription" libelle="Téléphone" obligatoire aide="Pour les codes de signature et les SMS de LogeCampus." :erreur="erreurs.telephoneInscription">
        <input id="telephoneInscription" v-model="saisie.telephoneInscription" type="tel" inputmode="numeric" autocomplete="tel" placeholder="6XXXXXXXX" required />
      </ChampFormulaire>
      <ChampFormulaire id="motDePasse" libelle="Mot de passe" obligatoire aide="10 caractères au moins, différent de l’e-mail." :erreur="erreurs.motDePasse">
        <input id="motDePasse" v-model="saisie.motDePasse" type="password" autocomplete="new-password" required />
      </ChampFormulaire>
      <ChampFormulaire id="confirmation" libelle="Confirmer le mot de passe" obligatoire :erreur="erreurs.confirmation">
        <input id="confirmation" v-model="saisie.confirmation" type="password" autocomplete="new-password" required />
      </ChampFormulaire>
      <MessageRetour v-if="retour" type="erreur" :message="retour" />
      <button type="submit" class="bouton" :disabled="envoi">{{ envoi ? 'Création en cours…' : 'Créer mon compte' }}</button>
    </form>
    <p class="deja">Déjà un compte ? <button type="button" class="bouton-discret" @click="session.connecter()">Se connecter</button></p>
    <p class="retour-catalogue"><RouterLink :to="{ name: 'E01' }">Voir le catalogue sans compte</RouterLink></p>
  </section>
</template>

<style scoped>
.profils { border: none; padding: 0; margin: 0 0 14px; display: grid; gap: 8px; }
.profils legend { font-weight: 600; margin-bottom: 6px; }
.profil { display: flex; gap: 10px; align-items: flex-start; padding: 12px; border: 1px solid var(--bordure, #d5e6db); border-radius: var(--rayon); cursor: pointer; min-height: 44px; }
.profil.choisi { border-color: var(--vert, #14764f); background: var(--fond-doux, #eaf5ee); }
.profil input { margin-top: 4px; }
.message-erreur { color: var(--erreur); font-weight: 600; }
.deja { margin-top: 16px; }
</style>
