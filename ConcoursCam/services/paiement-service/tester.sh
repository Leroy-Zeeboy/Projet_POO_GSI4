#!/usr/bin/env bash
# Tests curl de paiement-service avec les opérateurs simulés (MTN_MOMO et ORANGE_MONEY).
# Usage : ./tester.sh
#   Partie A (sans jeton)  : protections (401 sans jeton, signature du webhook, corps invalide).
#   Partie B (avec jeton)  : parcours complet de chaque opérateur. Il faut un jeton de candidat :
#       TOKEN=eyJ...  ./tester.sh                      (jeton déjà obtenu)
#       KEYCLOAK_PASSWORD=monmotdepasse ./tester.sh    (le script demande le jeton à Keycloak)
#   Variables facultatives : BASE, KEYCLOAK_URL, CLIENT_ID, KEYCLOAK_USER, SECRET_MTN, SECRET_ORANGE
# Les paiements qui aboutissent publient paiement.confirme : Kafka doit tourner (localhost:9092).
set -uo pipefail

BASE="${BASE:-http://localhost:8083}"
KEYCLOAK_URL="${KEYCLOAK_URL:-http://localhost:8180}"
CLIENT_ID="${CLIENT_ID:-concourscam-web}"
KEYCLOAK_USER="${KEYCLOAK_USER:-candidat1}"
SECRET_MTN="${SECRET_MTN:-secret-dev-mtn}"
SECRET_ORANGE="${SECRET_ORANGE:-secret-dev-orange}"
TMP="$(mktemp)"; trap 'rm -f "$TMP"' EXIT
OK=0; KO=0

# ---------- outils ----------
uuid() { cat /proc/sys/kernel/random/uuid; }
champ() { sed -n "s/.*\"$1\":\"\([^\"]*\)\".*/\1/p" <<<"$BODY" | head -1; }   # valeur texte d'un champ JSON
sig() { printf '%s' "$2" | openssl dgst -sha256 -hmac "$1" -hex | sed 's/^.* //'; }
secret_de() { [ "$1" = "MTN_MOMO" ] && echo "$SECRET_MTN" || echo "$SECRET_ORANGE"; }
url_op() { [ "$1" = "MTN_MOMO" ] && echo "MTN_MOMO" || echo "ORANGE_MONEY"; }

# appel METHODE CHEMIN [CORPS] [en-têtes curl...] : remplit CODE et BODY
appel() {
  local m="$1" p="$2" d="${3:-}"; shift 3 2>/dev/null || shift $#
  local args=(-s -o "$TMP" -w '%{http_code}' -X "$m" "$BASE$p" -H 'Content-Type: application/json')
  [ -n "${TOKEN:-}" ] && [ "${AVEC_JETON:-0}" = 1 ] && args+=(-H "Authorization: Bearer $TOKEN")
  [ -n "$d" ] && args+=(--data-binary "$d")
  args+=("$@")
  CODE=$(curl "${args[@]}" || echo 000); BODY=$(cat "$TMP")
}

verifier() {  # verifier "libellé" valeur_obtenue valeur_attendue
  if [ "$2" = "$3" ]; then echo "ok     $1"; OK=$((OK+1))
  else echo "ECHEC  $1 (attendu : $3, obtenu : $2)"; echo "         réponse : ${BODY:0:300}"; KO=$((KO+1)); fi
}

candidature() {  # crée une candidature connue pour le candidat du jeton ; affiche son id
  local id; id=$(uuid)
  docker exec pg-concours psql -U concours -d paiement_db -q -c \
    "INSERT INTO candidature_connue VALUES ('$id','TEST-$(date +%s)-$RANDOM','$SUB','$(uuid)','$(uuid)',10000)" >/dev/null || return 1
  echo "$id"
}

webhook() {  # webhook OPERATEUR REFERENCE RESULTAT [signature_forcée]
  local op="$1" ref="$2" res="$3" corps s
  corps="{\"reference\":\"$ref\",\"resultat\":\"$res\"}"
  s="${4:-$(sig "$(secret_de "$op")" "$corps")}"
  AVEC_JETON=0 appel POST "/api/webhooks/paiements/$(url_op "$op")" "$corps" -H "X-Signature: $s"
}

# ---------- partie A : sans jeton ----------
echo "== Partie A : protections (sans jeton) =="
curl -s -o /dev/null "$BASE/actuator/health" || { echo "ECHEC  le service ne répond pas (./lancer.sh)"; exit 1; }

AVEC_JETON=0 appel POST /api/paiements '{"candidatureId":"'"$(uuid)"'","operateur":"MTN_MOMO","telephone":"+237677000001"}'
verifier "POST /api/paiements sans jeton -> 401" "$CODE" 401

for op in MTN_MOMO ORANGE_MONEY; do
  webhook "$op" "REF-INCONNUE" SUCCES "0000"
  verifier "webhook $op, mauvaise signature -> 401" "$CODE" 401
  AVEC_JETON=0 appel POST "/api/webhooks/paiements/$op" '{"reference":"x","resultat":"SUCCES"}'
  verifier "webhook $op, sans signature -> 401" "$CODE" 401
  webhook "$op" "REF-INCONNUE" SUCCES
  verifier "webhook $op, bonne signature, référence inconnue -> 404" "$CODE" 404
  corps='pas du json'; s=$(sig "$(secret_de "$op")" "$corps")
  AVEC_JETON=0 appel POST "/api/webhooks/paiements/$op" "$corps" -H "X-Signature: $s"
  verifier "webhook $op, corps invalide signé -> 400" "$CODE" 400
done

# ---------- jeton ----------
if [ -z "${TOKEN:-}" ] && [ -n "${KEYCLOAK_PASSWORD:-}" ]; then
  TOKEN=$(curl -s -d grant_type=password -d "client_id=$CLIENT_ID" -d "username=$KEYCLOAK_USER" \
    --data-urlencode "password=$KEYCLOAK_PASSWORD" \
    "$KEYCLOAK_URL/realms/concourscam/protocol/openid-connect/token" | sed -n 's/.*"access_token":"\([^"]*\)".*/\1/p')
  [ -z "$TOKEN" ] && echo "(Keycloak n'a pas donné de jeton : vérifier KEYCLOAK_URL, CLIENT_ID, le mot de passe)"
fi
if [ -z "${TOKEN:-}" ]; then
  echo; echo "Partie B ignorée : pas de jeton (voir l'en-tête du script)."
  echo "Résultat : $OK ok, $KO échec(s)"; [ "$KO" = 0 ]; exit $?
fi
SUB=$(python3 -c 'import sys,json,base64;p=sys.argv[1].split(".")[1];p+="="*(-len(p)%4);print(json.loads(base64.urlsafe_b64decode(p))["sub"])' "$TOKEN")
AVEC_JETON=1

# ---------- partie B : parcours avec jeton ----------
for op in MTN_MOMO ORANGE_MONEY; do
  echo; echo "== Partie B : $op (simulé) =="
  C=$(candidature) || { echo "ECHEC  impossible d'insérer la candidature (conteneur pg-concours lancé ?)"; exit 1; }
  corps='{"candidatureId":"'"$C"'","operateur":"'"$op"'","telephone":"+237677000001"}'

  appel POST /api/paiements "$corps"
  verifier "créer le paiement -> 202" "$CODE" 202
  verifier "statut EN_ATTENTE" "$(champ statut)" EN_ATTENTE
  verifier "téléphone masqué" "$(champ telephoneMasque)" "+2376****0001"
  P=$(champ id)
  grep -q '"montant":10000' <<<"$BODY"; verifier "montant pris sur la candidature (10000)" "$?" 0

  appel POST /api/paiements "$corps"
  verifier "deuxième paiement pendant l'attente -> 409" "$CODE" 409
  verifier "code PAIEMENT_EN_COURS" "$(champ code)" PAIEMENT_EN_COURS

  appel POST "/api/paiements/$P/verification"
  verifier "vérification tout de suite -> EN_ATTENTE" "$(champ statut)" EN_ATTENTE
  echo "       (attente de 4 s : le simulateur confirme après 3 s)"; sleep 4
  appel POST "/api/paiements/$P/verification"
  if [ "$CODE" = 503 ]; then echo "       -> 503 : Kafka ne répond pas (localhost:9092), la confirmation ne peut pas être publiée."; fi
  verifier "vérification après 4 s -> CONFIRME" "$(champ statut)" CONFIRME
  REF=$(champ referenceOperateur)

  appel POST /api/paiements "$corps"
  verifier "payer une candidature déjà payée -> 409" "$CODE" 409
  verifier "code DEJA_PAYE" "$(champ code)" DEJA_PAYE

  webhook "$op" "$REF" SUCCES
  verifier "webhook en double -> 204 (sans effet)" "$CODE" 204
  appel GET "/api/paiements/$P"
  verifier "toujours CONFIRME après le doublon" "$(champ statut)" CONFIRME

  # numéro finissant par 00 : le simulateur refuse
  C2=$(candidature); appel POST /api/paiements '{"candidatureId":"'"$C2"'","operateur":"'"$op"'","telephone":"+237677000100"}'
  P2=$(champ id); appel POST "/api/paiements/$P2/verification"
  verifier "numéro en 00 -> ECHEC" "$(champ statut)" ECHEC

  # numéro finissant par 99 : l'opérateur se tait ; le webhook confirme à sa place
  C3=$(candidature); appel POST /api/paiements '{"candidatureId":"'"$C3"'","operateur":"'"$op"'","telephone":"+237677000099"}'
  P3=$(champ id); R3=$(champ referenceOperateur)
  appel POST "/api/paiements/$P3/verification"
  verifier "numéro en 99 -> reste EN_ATTENTE" "$(champ statut)" EN_ATTENTE
  webhook "$op" "$R3" SUCCES
  verifier "webhook SUCCES signé -> 204" "$CODE" 204
  appel GET "/api/paiements/$P3"
  verifier "paiement CONFIRME grâce au webhook" "$(champ statut)" CONFIRME

  # la référence d'un opérateur ne marche pas sur l'autre
  autre=$([ "$op" = MTN_MOMO ] && echo ORANGE_MONEY || echo MTN_MOMO)
  webhook "$autre" "$R3" SUCCES
  verifier "référence présentée à l'autre opérateur -> 404" "$CODE" 404

  # motif d'échec trop long (corrigé dans WebhookController)
  C4=$(candidature); appel POST /api/paiements '{"candidatureId":"'"$C4"'","operateur":"'"$op"'","telephone":"+237677000099"}'
  R4=$(champ referenceOperateur)
  corps4='{"reference":"'"$R4"'","resultat":"ECHEC","motif":"'"$(printf 'X%.0s' {1..60})"'"}'
  AVEC_JETON=0 appel POST "/api/webhooks/paiements/$op" "$corps4" -H "X-Signature: $(sig "$(secret_de "$op")" "$corps4")"
  AVEC_JETON=1
  verifier "motif de 60 caractères -> 400 (et non 500)" "$CODE" 400
done

echo; echo "== Divers =="
appel GET "/api/paiements?size=5"
verifier "liste des paiements -> 200" "$CODE" 200
appel GET "/api/paiements?size=500"
verifier "size=500 -> 400" "$CODE" 400
appel POST /api/paiements '{"candidatureId":"'"$(uuid)"'","operateur":"MTN_MOMO","telephone":"+237677000001"}'
verifier "candidature inconnue -> 404" "$CODE" 404
appel POST /api/paiements '{"candidatureId":"'"$(uuid)"'","operateur":"MTN_MOMO","telephone":"12345"}'
verifier "téléphone invalide -> 400" "$CODE" 400
appel GET "/api/paiements/$(uuid)"
verifier "paiement inconnu -> 404" "$CODE" 404

echo; echo "Résultat : $OK ok, $KO échec(s)"
echo "Non testé ici : l'expiration (10 min d'attente) et l'accès d'un autre candidat (il faut un 2e jeton)."
[ "$KO" = 0 ]
