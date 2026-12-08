#!/usr/bin/env bash
# paiement-service : paiements Mobile Money simulés (MTN_MOMO et ORANGE_MONEY), webhook signé, rôles.
# Appelle le service directement (PAY, port 8083). Pour passer par la gateway : PAY=http://localhost:8090 ./paiement.sh
# Prérequis : paiement-service, pg-concours, Keycloak et Kafka lancés (sans Kafka, une confirmation répond 503).
# Variables : PAY, PGC (conteneur PostgreSQL, défaut pg-concours), SECRET_MTN, SECRET_ORANGE (secrets de webhook de dev).
source "$(dirname "$0")/lib.sh"

PAY="${PAY:-http://localhost:8083}"
PGC="${PGC:-pg-concours}"
SECRET_MTN="${SECRET_MTN:-secret-dev-mtn}"
SECRET_ORANGE="${SECRET_ORANGE:-secret-dev-orange}"
SUB=$(cut -d. -f2 <<<"$CAND" | tr '_-' '/+' | { read -r p; printf '%s%s' "$p" "$(printf '=%.0s' $(seq 1 $(( (4 - ${#p} % 4) % 4 ))))"; } | base64 -d 2>/dev/null | jq -r .sub)
[ -n "$SUB" ] && [ "$SUB" != null ] || { echo "Impossible de lire l'identifiant (sub) du jeton candidat1" >&2; exit 1; }
curl -s -o /dev/null "$PAY/actuator/health" || { echo "paiement-service ne répond pas sur $PAY" >&2; exit 1; }

uuid() { cat /proc/sys/kernel/random/uuid; }
secret_de() { [ "$1" = MTN_MOMO ] && echo "$SECRET_MTN" || echo "$SECRET_ORANGE"; }
sig() { printf '%s' "$2" | openssl dgst -sha256 -hmac "$1" -hex | sed 's/^.* //'; }
champ() { jq -r ".$1 // empty" <<<"$BODY" 2>/dev/null; }

# appel <MÉTHODE> <chemin> [corps] [en-têtes curl...] : remplit CODE et BODY
appel() {
  local m="$1" p="$2" d="${3:-}"; shift 3 2>/dev/null || shift $#
  local a=(-s -o "$TMP/rep" -w '%{http_code}' -X "$m" "$PAY$p" -H 'Content-Type: application/json')
  [ -n "$d" ] && a+=(--data-binary "$d")
  CODE=$(curl "${a[@]}" "$@" || echo 000); BODY=$(cat "$TMP/rep")
}
candidature() {  # crée une candidature connue (frais 10000) pour candidat1 ; affiche son id
  local id; id=$(uuid)
  docker exec "$PGC" psql -U concours -d paiement_db -q -c \
    "INSERT INTO candidature_connue VALUES ('$id','TEST-$RANDOM-$RANDOM','$SUB','$(uuid)','$(uuid)',10000)" >/dev/null || return 1
  echo "$id"
}
webhook() {  # webhook <OPÉRATEUR> <référence> <SUCCES|ECHEC> [signature forcée]
  local corps="{\"reference\":\"$2\",\"resultat\":\"$3\"}"
  appel POST "/api/webhooks/paiements/$1" "$corps" -H "X-Signature: ${4:-$(sig "$(secret_de "$1")" "$corps")}"
}
payer() { appel POST /api/paiements "{\"candidatureId\":\"$1\",\"operateur\":\"$2\",\"telephone\":\"$3\"}" -H "$A"; }
verifier() { appel POST "/api/paiements/$1/verification" "" -H "$A"; }

etape "Protections"
appel POST /api/paiements '{}'
noter "POST /api/paiements sans jeton" 401 "$CODE"
appel POST /api/paiements '{}' -H "$A"
noter "corps vide -> erreurs de champs" 400 "$CODE"
C0=$(candidature) || { echo "Impossible d'insérer la candidature (conteneur $PGC lancé ?)" >&2; exit 1; }
payer "$C0" MTN_MOMO "+237677000001"; noter "un agent ne peut pas payer" 403 "$(curl -s -o /dev/null -w '%{http_code}' -X POST "$PAY/api/paiements" -H 'Content-Type: application/json' -H "$AG" --data-binary "{\"candidatureId\":\"$C0\",\"operateur\":\"MTN_MOMO\",\"telephone\":\"+237677000001\"}")"
noter "paiement créé (candidat)" 202 "$CODE"
payer "$(uuid)" MTN_MOMO "+237677000001"; noter "candidature inconnue" 404 "$CODE"
payer "$C0" ORANGE_MONEY "12345"; noter "téléphone invalide" 400 "$CODE"
appel GET "/api/paiements/$(uuid)" "" -H "$A"; noter "paiement inconnu" 404 "$CODE"
appel GET "/api/paiements?size=500" "" -H "$A"; noter "size=500 refusé" 400 "$CODE"
appel GET "/api/paiements?size=5" "" -H "$A"; noter "liste du candidat" 200 "$CODE"

for OP in MTN_MOMO ORANGE_MONEY; do
  etape "Webhook $OP : protection"
  webhook "$OP" REF-INCONNUE SUCCES 0000;  noter "mauvaise signature" 401 "$CODE"
  appel POST "/api/webhooks/paiements/$OP" '{"reference":"x","resultat":"SUCCES"}'; noter "signature absente" 401 "$CODE"
  webhook "$OP" REF-INCONNUE SUCCES;       noter "référence inconnue" 404 "$CODE"
  c='pas du json'; appel POST "/api/webhooks/paiements/$OP" "$c" -H "X-Signature: $(sig "$(secret_de "$OP")" "$c")"
  noter "corps non JSON signé" 400 "$CODE"

  etape "$OP : paiement simulé qui aboutit"
  C=$(candidature); payer "$C" "$OP" "+237677000001"
  noter "paiement créé" 202 "$CODE"
  noter "statut EN_ATTENTE" EN_ATTENTE "$(champ statut)"
  noter "téléphone masqué" "+2376****0001" "$(champ telephoneMasque)"
  noter "montant pris sur la candidature" 10000 "$(champ montant)"
  P=$(champ id)
  payer "$C" "$OP" "+237677000001"
  noter "second paiement pendant l'attente" 409 "$CODE"; noter "code PAIEMENT_EN_COURS" PAIEMENT_EN_COURS "$(champ code)"
  verifier "$P"; noter "vérification immédiate : EN_ATTENTE" EN_ATTENTE "$(champ statut)"
  sleep 4
  verifier "$P"
  [ "$CODE" = 503 ] && echo "    503 : Kafka ne répond pas (paiement.confirme ne peut pas être publié)"
  noter "vérification après 4 s : CONFIRME" CONFIRME "$(champ statut)"
  REF=$(champ referenceOperateur)
  payer "$C" "$OP" "+237677000001"
  noter "candidature déjà payée" 409 "$CODE"; noter "code DEJA_PAYE" DEJA_PAYE "$(champ code)"
  webhook "$OP" "$REF" SUCCES; noter "webhook en double sans effet" 204 "$CODE"
  appel GET "/api/paiements/$P" "" -H "$A"; noter "toujours CONFIRME" CONFIRME "$(champ statut)"
  appel GET "/api/paiements/$P" "" -H "$AG"; noter "agent (autre établissement ou sans établissement)" "200|403|404" "$CODE"

  etape "$OP : numéro finissant par 00 (refus)"
  C2=$(candidature); payer "$C2" "$OP" "+237677000100"; P2=$(champ id)
  verifier "$P2"; noter "statut ECHEC" ECHEC "$(champ statut)"
  payer "$C2" "$OP" "+237677000001"; noter "nouvel essai possible après un échec" 202 "$CODE"

  etape "$OP : numéro finissant par 99 (l'opérateur se tait, le webhook confirme)"
  C3=$(candidature); payer "$C3" "$OP" "+237677000099"; P3=$(champ id); R3=$(champ referenceOperateur)
  verifier "$P3"; noter "reste EN_ATTENTE" EN_ATTENTE "$(champ statut)"
  webhook "$OP" "$R3" SUCCES; noter "webhook SUCCES signé" 204 "$CODE"
  appel GET "/api/paiements/$P3" "" -H "$A"; noter "CONFIRME grâce au webhook" CONFIRME "$(champ statut)"
  AUTRE=$([ "$OP" = MTN_MOMO ] && echo ORANGE_MONEY || echo MTN_MOMO)
  webhook "$AUTRE" "$R3" SUCCES; noter "référence présentée à l'autre opérateur" 404 "$CODE"

  etape "$OP : webhook d'échec"
  C4=$(candidature); payer "$C4" "$OP" "+237677000099"; P4=$(champ id); R4=$(champ referenceOperateur)
  c="{\"reference\":\"$R4\",\"resultat\":\"ECHEC\",\"motif\":\"$(printf 'X%.0s' {1..60})\"}"
  appel POST "/api/webhooks/paiements/$OP" "$c" -H "X-Signature: $(sig "$(secret_de "$OP")" "$c")"
  noter "motif de 60 caractères refusé" 400 "$CODE"
  c="{\"reference\":\"$R4\",\"resultat\":\"ECHEC\",\"motif\":\"SOLDE_INSUFFISANT\"}"
  appel POST "/api/webhooks/paiements/$OP" "$c" -H "X-Signature: $(sig "$(secret_de "$OP")" "$c")"
  noter "webhook ECHEC signé" 204 "$CODE"
  appel GET "/api/paiements/$P4" "" -H "$A"
  noter "statut ECHEC" ECHEC "$(champ statut)"; noter "motif conservé" SOLDE_INSUFFISANT "$(champ motifEchec)"
done

echo
echo "Non testé ici : l'expiration (10 min) et l'accès d'un second candidat (un seul compte candidat de test)."
echo "Bilan paiement : $OK ok, $KO échec(s)"
[ "$KO" = 0 ]
