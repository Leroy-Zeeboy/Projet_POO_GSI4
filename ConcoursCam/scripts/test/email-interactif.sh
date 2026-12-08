#!/usr/bin/env bash
# Test interactif des e-mails de notification-service : on choisit un ou plusieurs candidats (lus dans candidature_db),
# on leur associe une adresse e-mail, puis on envoie les événements et on vérifie que les messages partent (SMTP).
# Prérequis : notification-service (lancé avec NOTIFICATION_DEV_EVENEMENTS=true), pg-concours, mongo-notification, Keycloak.
# Variables : NOTIF_URL (défaut http://localhost:8086), PGC, MONGO, KEEP=1 (ne pas effacer les notifications de test).
source "$(dirname "$0")/lib.sh"

NOTIF="${NOTIF_URL:-http://localhost:8086}"
PGC="${PGC:-pg-concours}"
MONGO="${MONGO:-mongo-notification}"
CONC=51ddc396-d9d6-467e-9059-1601b0b62422
CIDS=(); EIDS=()

curl -s "$NOTIF/actuator/health" | grep -q UP || { echo "notification-service ne répond pas sur $NOTIF (./lancer.sh dans services/notification-service)" >&2; exit 1; }

uid() { cat /proc/sys/kernel/random/uuid; }
sql() { docker exec "$PGC" psql -U concours -d candidature_db -tA -F '|' -c "$1" 2>/dev/null; }
mongo() { docker exec "$MONGO" mongosh --quiet notification_db --eval "$1" >/dev/null 2>&1; }
liste() { local x s=""; for x in "$@"; do s="$s'$x',"; done; echo "${s%,}"; }
nettoyer() {
  [ "${KEEP:-0}" = 1 ] && return 0
  [ "${#CIDS[@]}" -gt 0 ] || return 0
  mongo "db.contacts.deleteMany({_id:{\$in:[$(liste "${CIDS[@]}")]}}); db.notifications.deleteMany({candidatureId:{\$in:[$(liste "${CIDS[@]}")]}}); db.evenements_traites.deleteMany({_id:{\$in:[$(liste "${EIDS[@]}")]}});"
}
trap 'nettoyer; rm -rf "$TMP"' EXIT

evenement() {  # evenement NOM JSON -> code HTTP
  curl -s -o /dev/null -w '%{http_code}' -X POST "$NOTIF/api/notifications/dev/$1" -H "$AG" -H 'Content-Type: application/json' -d "$2"
}
resume() {  # résumé des messages d'une candidature
  curl -s "$NOTIF/api/notifications?candidatureId=$1&size=50" -H "$AG" \
    | jq -r '.content[]? | "     \(.canal)  \(.statut)  \(.type // "")"' 2>/dev/null
}

echo "== Test interactif des e-mails de notification =="
while :; do
  mapfile -t LIGNES < <(sql "SELECT id, trim(coalesce(prenoms,'') || ' ' || coalesce(nom,'')), coalesce(email,'') FROM candidat ORDER BY nom, prenoms")
  echo; echo "Candidats connus (candidature_db) :"
  i=0
  for l in "${LIGNES[@]}"; do
    i=$((i+1)); IFS='|' read -r id nom em <<<"$l"
    printf '  %d) %-30s %s\n' "$i" "${nom:-(sans nom)}" "${em:-(aucun e-mail)}"
  done
  [ "$i" = 0 ] && echo "  (aucun candidat n'a encore enregistré son profil)"
  echo "  t) candidat fictif (sans compte)"
  echo "  q) terminer"
  read -rp "Choix : " ch
  FICTIF=0
  case "$ch" in
    q|Q|"") break ;;
    t|T) id=$(uid); nom="Candidat fictif"; em=""; FICTIF=1 ;;
    *) if [[ "$ch" =~ ^[0-9]+$ ]] && [ "$ch" -ge 1 ] && [ "$ch" -le "${#LIGNES[@]}" ]; then
         IFS='|' read -r id nom em <<<"${LIGNES[$((ch-1))]}"
       else echo "Choix invalide."; continue; fi ;;
  esac

  read -rp "Adresse e-mail pour ${nom:-ce candidat} [${em:-aucune}] : " nouv
  adr="${nouv:-$em}"
  [ -n "$adr" ] || { echo "Aucune adresse : on passe."; continue; }
  [[ "$adr" =~ ^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$ ]] || { echo "Adresse invalide."; continue; }
  if [ "$FICTIF" = 0 ] && [ "$adr" != "$em" ]; then
    read -rp "Enregistrer cette adresse sur le candidat (candidature_db) ? (o/N) " r
    if [ "$r" = o ]; then
      apos="'"; esc="${adr//$apos/$apos$apos}"
      sql "UPDATE candidat SET email='$esc' WHERE id='$id'" >/dev/null && echo "  adresse enregistrée pour ${nom:-le candidat}"
    fi
  fi
  read -rp "Envoyer aussi : p = paiement confirmé, r = dossier rejeté (ex. pr ; Entrée = seulement l'accusé) : " plus

  CID=$(uid); E1=$(uid); E2=$(uid); E3=$(uid); CIDS+=("$CID"); EIDS+=("$E1" "$E2" "$E3")
  NOW=$(date -Iseconds); NUM="CC-TEST-$((RANDOM % 9000 + 1000))"
  J=$(jq -nc --arg e "$E1" --arg n "$NOW" --arg c "$CID" --arg cand "$id" --arg conc "$CONC" --arg etab "$(uid)" --arg num "$NUM" --arg mail "$adr" \
    '{eventId:$e,type:"candidature.soumise",version:1,occurredAt:$n,data:{candidatureId:$c,numero:$num,candidatId:$cand,concoursId:$conc,etablissementId:$etab,fraisInscription:25000,telephone:"+237677000011",email:$mail}}')
  code=$(evenement candidature.soumise "$J")
  if [ "$code" = 404 ]; then echo "Route de développement absente : NOTIFICATION_DEV_EVENEMENTS=true dans .env.local, puis relance le service." >&2; exit 1; fi
  echo "  accusé de réception (candidature.soumise) -> HTTP $code"
  if [[ "$plus" == *p* ]]; then
    J=$(jq -nc --arg e "$E2" --arg n "$NOW" --arg c "$CID" --arg p "$(uid)" \
      '{eventId:$e,type:"paiement.confirme",version:1,occurredAt:$n,data:{candidatureId:$c,paiementId:$p,montant:25000,operateur:"MTN_MOMO"}}')
    echo "  paiement confirmé -> HTTP $(evenement paiement.confirme "$J")"
  fi
  if [[ "$plus" == *r* ]]; then
    J=$(jq -nc --arg e "$E3" --arg n "$NOW" --arg c "$CID" --arg cand "$id" --arg conc "$CONC" --arg num "$NUM" \
      '{eventId:$e,type:"dossier.rejete",version:1,occurredAt:$n,data:{candidatureId:$c,numero:$num,candidatId:$cand,concoursId:$conc}}')
    echo "  dossier rejeté -> HTTP $(evenement dossier.rejete "$J")"
  fi
  sleep 1
  echo "  Messages produits (canal, statut) :"; resume "$CID"
  echo "  -> regarde la boîte de $adr (et les courriers indésirables)."
done
echo; echo "Terminé. $([ "${KEEP:-0}" = 1 ] && echo 'Les notifications de test sont conservées.' || echo 'Les notifications de test vont être effacées.')"
