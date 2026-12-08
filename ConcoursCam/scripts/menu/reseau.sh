# Machines en réseau : placer des services sur d'autres machines du cluster k3s.
# Chargé par scripts/menu/k8s.sh (utilise kc, choisir, confirmer, lancer, pause).
# NON TESTÉ : l'envoi, le retour et la surveillance demandent un second nœud.

reseau_ip_locale() { ip -4 route get 1.1.1.1 2>/dev/null | sed -n 's/.* src \([0-9.]*\).*/\1/p' | head -1; }

reseau_noeud_local() { kc get nodes -l node-role.kubernetes.io/control-plane -o jsonpath='{.items[0].metadata.name}'; }

# Services placés sur une machine précise : "service machine"
reseau_epingles() {
  kc -n concourscam get deploy -o jsonpath='{range .items[*]}{.metadata.name}{" "}{.spec.template.spec.nodeSelector.kubernetes\.io/hostname}{"\n"}{end}' | awk 'NF==2'
}

reseau_verifier() {
  local ip noeud
  ip="$(reseau_ip_locale)"
  [ -n "$ip" ] || { echo "✘ aucune route réseau : connecte-toi à un point d'accès"; return 1; }
  echo "✔ réseau : cette machine est $ip"
  noeud="$(kc get nodes -l node-role.kubernetes.io/control-plane -o jsonpath='{.items[0].status.addresses[?(@.type=="InternalIP")].address}' 2>/dev/null)"
  [ -n "$noeud" ] || { echo "✘ le cluster ne répond pas"; return 1; }
  if [ "$noeud" = "$ip" ]; then
    echo "✔ le serveur k3s est joignable à cette adresse"
  else
    echo "⚠ le cluster a été installé avec l'adresse $noeud, mais tu es sur $ip : les autres machines ne retrouveront pas le serveur (guide, chapitre 10)"
  fi
  if ss -ltn 2>/dev/null | grep -q ':6443 '; then echo "✔ le port 6443 écoute"; else echo "✘ le port 6443 n'écoute pas"; fi
}

reseau_inviter() {
  local ip tok
  reseau_verifier || return 1
  ip="$(reseau_ip_locale)"
  tok="$(sudo cat /var/lib/rancher/k3s/server/node-token)" || return 1
  echo
  echo "Donne à ton camarade le fichier scripts/reseau/rejoindre.sh et cette commande :"
  echo "  bash rejoindre.sh $ip $tok"
  echo
  echo "Le jeton est un secret : pas de Git, pas de groupe public."
  if sudo ufw status 2>/dev/null | grep -qE 'Status: active|État : actif'; then
    echo "⚠ ufw est actif ici : autoriser 6443/tcp, 8472/udp et 10250/tcp depuis le réseau local"
  fi
}

MACHINES_PY="$(cd "$(dirname "${BASH_SOURCE[0]}")/../reseau" && pwd)/machines.py"

reseau_etat() {
  python3 "$MACHINES_PY"
}

# Connexion SSH par mot de passe, une seule saisie pour toute la copie.
reseau_ssh() {
  mkdir -p "$HOME/.ssh" && chmod 700 "$HOME/.ssh"
  ssh -o PubkeyAuthentication=no -o PreferredAuthentications=password,keyboard-interactive \
      -o StrictHostKeyChecking=accept-new -o ControlMaster=auto -o ControlPersist=120 \
      -o "ControlPath=$HOME/.ssh/cm-%C" "$@"
}

# Copie une image Docker vers une autre machine (compressée, via SSH).
reseau_copier_image() { # image utilisateur adresse
  docker image inspect "$1" >/dev/null 2>&1 || { echo "  image absente de Docker : $1 (la machine la téléchargera elle-même)"; return 0; }
  echo "  copie de $1 vers $3"
  local taille; taille="$(docker image inspect "$1" --format '{{.Size}}')"
  echo "  envoi en cours (peut durer plusieurs minutes, ne tape rien)"
  docker save "$1" | { command -v pv >/dev/null && pv -pterb -s "$taille" || cat; } | gzip | reseau_ssh "$2@$3" 'cat > /tmp/cc-image.tgz' || return 1
  reseau_ssh -t "$2@$3" 'gunzip -c /tmp/cc-image.tgz | sudo k3s ctr -n k8s.io images import - >/dev/null; r=$?; rm -f /tmp/cc-image.tgz; exit $r'
}

reseau_placer() { # service machine
  kc -n concourscam patch deploy "$1" -p "{\"spec\":{\"template\":{\"spec\":{\"nodeSelector\":{\"kubernetes.io/hostname\":\"$2\"}}}}}" || return 1
  kc -n concourscam rollout status deploy "$1" --timeout=180s \
    || echo "⚠ pas encore prêt (si l'ancienne machine est coupée, l'ancien pod reste en Terminating : normal)"
}

reseau_envoyer() {
  local noeuds=() svcs=() n ip user local_node svc i
  mapfile -t noeuds < <(kc get nodes -o jsonpath='{range .items[*]}{.metadata.name}{"\n"}{end}')
  [ ${#noeuds[@]} -gt 1 ] || { clear; echo "Une seule machine dans le cluster : invite d'abord une machine."; pause; return; }
  choisir "Envoyer vers quelle machine ?" "${noeuds[@]}" "Retour" || return
  [ "$CHOIX" -lt "${#noeuds[@]}" ] || return
  n="${noeuds[$CHOIX]}"
  local_node="$(reseau_noeud_local)"
  ip="$(kc get node "$n" -o jsonpath='{.status.addresses[?(@.type=="InternalIP")].address}')"
  if [ "$n" != "$local_node" ]; then
    read -rp "Utilisateur SSH sur $n ($ip) : " user
    [ -n "$user" ] || return
  fi
  while :; do
    mapfile -t svcs < <(kc -n concourscam get deploy -o jsonpath='{range .items[*]}{.metadata.name}{"\n"}{end}')
    choisir "Service à envoyer sur $n" "${svcs[@]}" "Terminer" || break
    [ "$CHOIX" -lt "${#svcs[@]}" ] || break
    svc="${svcs[$CHOIX]}"
    clear
    if [ "$n" != "$local_node" ]; then
      for i in $(kc -n concourscam get deploy "$svc" -o jsonpath='{.spec.template.spec.containers[*].image}'); do
        reseau_copier_image "$i" "$user" "$ip" || { echo "✘ copie impossible, $svc non déplacé"; pause; continue 2; }
      done
    fi
    [ "$n" = "$local_node" ] || python3 "$MACHINES_PY" noter "$n" "$user"
    reseau_placer "$svc" "$n"
    pause
  done
}

reseau_ramener() {
  local l=() loc
  loc="$(reseau_noeud_local)"
  mapfile -t l < <(reseau_epingles | awk -v l="$loc" '$2!=l{print $1}')
  [ ${#l[@]} -gt 0 ] || { clear; echo "Aucun service n'est placé sur une autre machine."; pause; return; }
  choisir "Ramener quel service sur cette machine ?" "${l[@]}" "Retour" || return
  [ "$CHOIX" -lt "${#l[@]}" ] || return
  clear; reseau_placer "${l[$CHOIX]}" "$loc"; pause
}

# Surveille les machines ; propose de relancer ici les services d'une machine coupée.
reseau_surveiller() {
  local s n etat t loc
  local -A vu=()
  loc="$(reseau_noeud_local)"
  clear; echo "Surveillance des machines (touche q pour revenir au menu)"
  while :; do
    while read -r s n <&3; do
      etat="$(kc get node "$n" --no-headers 2>/dev/null | awk '{print $2}')"
      case "$etat" in
        Ready) unset "vu[$s]" ;;
        *)
          [ -n "${vu[$s]:-}" ] && continue
          vu[$s]=1
          echo; echo "⚠ $n est ${etat:-injoignable} : $s ne tourne plus là-bas."
          confirmer "Relancer $s sur cette machine ?" && reseau_placer "$s" "$loc"
          ;;
      esac
    done 3< <(reseau_epingles)
    printf '\r%s  %s   ' "$(date +%T)" "$(kc get nodes --no-headers 2>/dev/null | awk '{printf "%s=%s ", $1, $2}')"
    read -rs -t 10 -n 1 t && [ "$t" = q ] && break
  done
  echo
}

menu_reseau() {
  while :; do
    choisir "Machines en réseau" "Vérifier le réseau" "Inviter une machine" "Machines et services placés" \
      "Envoyer des services sur une machine" "Ramener un service ici" "Surveiller les machines" "Retour" || return
    case $CHOIX in
      0) lancer reseau_verifier ;;
      1) lancer reseau_inviter ;;
      2) lancer reseau_etat ;;
      3) reseau_envoyer ;;
      4) reseau_ramener ;;
      5) reseau_surveiller ;;
      *) return ;;
    esac
  done
}
. "$(dirname "${BASH_SOURCE[0]}")/reseau_envoi.sh"
