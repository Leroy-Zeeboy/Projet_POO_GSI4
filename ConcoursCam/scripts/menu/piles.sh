# Une seule pile à la fois : conteneurs de développement (dev), cluster kind, cluster k3s.
# Elles lancent les mêmes services : ensemble, la RAM ne suffit pas.
# Chargé par scripts/dev.sh (utilise confirmer, choisir, kc, tout, arreter_tout).

pile_active() {
  case "$1" in
    dev)  docker ps --format '{{.Names}}' 2>/dev/null | grep -q -E '^(dev-|keycloak-dev$|pg-concours$|concourscam-[a-z]+-1$)' ;;
    kind) docker ps --format '{{.Names}}' 2>/dev/null | grep -qx 'concourscam-control-plane' ;;
    k3s)  systemctl is-active k3s 2>/dev/null | grep -q -E '^(active|activating)$' ;;
  esac
}

pile_arreter() {
  case "$1" in
    dev)  arreter_tout ;;
    kind) docker stop concourscam-control-plane ;;
    k3s)  sudo systemctl stop k3s && sudo /usr/local/bin/k3s-killall.sh >/dev/null 2>&1 ;;
  esac
}

pile_demarrer() {
  local i
  case "$1" in
    dev)  tout ;;
    kind) docker start concourscam-control-plane ;;
    k3s)  sudo systemctl start k3s ;;
  esac
  [ "$1" = dev ] && return 0
  echo "attente de l'API de $1..."
  for i in $(seq 60); do K8S_MODE="$1" kc get nodes >/dev/null 2>&1 && return 0; sleep 3; done
  echo "⚠ l'API ne répond pas encore"; return 1
}

# Avant de démarrer la pile $1 : arrête les autres (avec confirmation), puis démarre $1 si besoin.
piles_garde() {
  local p autres=()
  for p in dev kind k3s; do
    [ "$p" != "$1" ] && pile_active "$p" && autres+=("$p")
  done
  if [ ${#autres[@]} -gt 0 ]; then
    echo "Piles déjà en marche : ${autres[*]}"
    echo "Elles lancent les mêmes services que « $1 » : ensemble, la RAM ne suffit pas."
    confirmer "Arrêter ${autres[*]} pour utiliser $1 ?" || return 1
    for p in "${autres[@]}"; do pile_arreter "$p"; done
  fi
  [ "$1" = dev ] || pile_active "$1" || pile_demarrer "$1"
}

# Après l'arrêt de la pile $1 : propose d'en démarrer une autre.
piles_proposer() {
  local c=() p
  for p in dev kind k3s; do [ "$p" != "$1" ] && c+=("$p"); done
  choisir "$1 est arrêtée. Démarrer une autre pile ?" "${c[@]}" "Aucune" || return 0
  [ "$CHOIX" -lt "${#c[@]}" ] || return 0
  p="${c[$CHOIX]}"
  piles_garde "$p" && [ "$p" = dev ] && tout
}
