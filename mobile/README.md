# mobile — LogeCampus

Application React Native (Expo) de l'étudiant : écrans E01 à E16. Propriétaire : Patricia.

```bash
npm install
npx expo install --fix   # aligne les versions sur le SDK Expo installé
npm start                # Expo sur le port 8089 (8081 pris par utilisateur-service) ; puis « a » pour Android
npm run lint
npm test
```

- Un écran = `src/screens/<ID><Nom>.tsx`. Onglets : Catalogue, Visites, Dossier, Paiements, Plus.
- Sur l'émulateur Android, la passerelle locale est `http://10.0.2.2:8080` (voir `app.json`).
- Penser à la 3G : images compressées, pagination, cache local.

## Organisation

- `src/api/` : client par contrat OpenAPI (`http.ts`) et bouchon en mémoire (`bouchon.ts`).
- `src/auth/` : connexion Keycloak, code d'autorisation + PKCE S256, client public `mobile` ; jetons en mémoire seulement.
- `src/cache/` : cache local (catalogue servi hors ligne) et mode économie de données (réglage dans E16).
- `src/services/Services.tsx` : client, session et préférences partagés par les écrans.

## Mode bouchon (sans backend)

`app.json` → `expo.extra.bouchons: true` (par défaut). `mobile/.env` (modèle : `.env.example`) avec `EXPO_PUBLIC_BOUCHONS=false` et l'IP du PC utilise la passerelle et Keycloak.
Dans le bouchon : un numéro payeur qui finit par `00` simule un paiement en échec ; le code OTP de signature est `123456`.

## APK de démonstration

`npx eas build -p android --profile preview` (compte Expo requis, build en ligne) : tâche humaine.
