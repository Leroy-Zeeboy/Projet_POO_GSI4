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

Opérateurs acceptés : `mtn` et `orange` (tout autre chemin répond `404`).

| Appel | Rôle |
| --- | --- |
| `GET /{mtn|orange}/operations?du=AAAA-MM-JJ&au=AAAA-MM-JJ` | Relevé des opérations terminées (UTC), lu par le rapprochement de paiement-service (`GET /api/soldes/collecte/rapprochement`) |

Le relevé est en mémoire : il est vidé au redémarrage du simulateur.
