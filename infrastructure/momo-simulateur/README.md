# Simulateur Mobile Money

Faux MTN MoMo et Orange Money pour DEV et TEST. Propriétaire : Gildas.

| Appel | Rôle |
| --- | --- |
| `POST /{mtn|orange}/collectes` | Paiement de l'étudiant (inscription, caution, loyer) |
| `POST /{mtn|orange}/decaissements` | Retrait du bailleur |

Corps : `{"referenceClient", "montantFcfa", "numero", "urlRappel"}`. Réponse immédiate `202` avec `EN_ATTENTE`, puis rappel `POST urlRappel` signé (en-tête `X-Momo-Signature`, HMAC-SHA256 du corps avec `MOMO_SECRET`).

Le résultat dépend de la fin du numéro payeur :

| Fin du numéro | Résultat |
| --- | --- |
| `99` | Échec |
| `98` | Aucun rappel (pour tester les délais et le rapprochement) |
| autre | Confirmé |
