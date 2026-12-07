# frontend-web — LogeCampus

Site Vue 3 : espaces bailleur (B01–B09), administration (A01–A04), cité (G01–G03) et parcours de découverte étudiant (E01–E04). Propriétaire : Loïc (G01–G03 : Abigaël).

```bash
npm ci
npm run dev     # http://localhost:5173, /api redirigé vers la passerelle :8080
npm run lint
npm run test
npm run build
```

- Un écran = un fichier `src/views/<espace>/<ID><Nom>.vue` et une route nommée par son ID.
- Composants communs dans `src/components/` (carte logement, pastille de statut, fenêtre de flux, carte montant).
- Composants : carte logement, pastille de statut, ligne de liste, fenêtre de flux, carte montant, téléversement de photos, champ avec validation, message de retour, bandeau de verrouillage, état chargement/vide/erreur.
- Client HTTP : `src/api/client.ts` ; types des contrats dans `src/api/types.ts`, appels par service dans `src/api/services/`.
- Bouchons : `VITE_BOUCHONS=true npm run dev` sert les appels depuis `src/api/bouchons.ts` (mêmes contrats). Un sélecteur de profil de démonstration remplace Keycloak. Numéro payeur finissant par 99 = paiement en échec, 98 = pas de rappel ; code OTP de démonstration `123456`.
- Sans bouchons, connexion Keycloak (client public `web`, PKCE) : `src/api/auth.ts`.
