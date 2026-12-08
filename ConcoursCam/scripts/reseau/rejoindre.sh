#!/usr/bin/env bash
# Rejoindre le cluster k3s de ConcoursCam depuis cette machine (agent).
# Usage : bash rejoindre.sh IP_DU_SERVEUR JETON      |      bash rejoindre.sh --quitter
set -u
if [ "${1:-}" = "--quitter" ]; then
  [ -x /usr/local/bin/k3s-agent-uninstall.sh ] || { echo "Cette machine n'est pas un agent k3s."; exit 1; }
  read -rp "Quitter le cluster et supprimer k3s de cette machine ? (o/N) " r
  [ "$r" = o ] || exit 0
  sudo /usr/local/bin/k3s-agent-uninstall.sh; exit
fi
SERVEUR="${1:-}"; JETON="${2:-}"
[ -n "$SERVEUR" ] && [ -n "$JETON" ] || { echo "Usage : bash rejoindre.sh IP_DU_SERVEUR JETON"; exit 1; }
[ "$(uname -s)" = Linux ] || { echo "Linux requis."; exit 1; }
echo "Cette machine : $(hostname) ($(nproc) coeurs, $(free -m | awk '/^Mem/{print $2}') Mo de RAM, $(df -h / | awk 'NR==2{print $4}') libres sur /)"
echo "Elle va installer k3s (environ 100 Mo à télécharger) ; un service tournera en arrière-plan"
echo "et l'administrateur du cluster pourra y lancer des conteneurs. Pour quitter : bash rejoindre.sh --quitter"
timeout 5 bash -c "</dev/tcp/$SERVEUR/6443" 2>/dev/null || { echo "✘ $SERVEUR:6443 est injoignable (même réseau ? point d'accès qui isole les machines ? pare-feu ?)"; exit 1; }
echo "✔ le serveur répond"
read -rp "Nom de cette machine dans le cluster [$(hostname)] : " nom; nom="${nom:-$(hostname)}"
read -rp "Continuer ? (o/N) " r; [ "$r" = o ] || exit 0
if command -v ufw >/dev/null && sudo ufw status | grep -qE 'Status: active|État : actif'; then
  echo "ufw est actif : ouverture de 8472/udp et 10250/tcp pour $SERVEUR seulement"
  sudo ufw allow from "$SERVEUR" to any port 8472 proto udp
  sudo ufw allow from "$SERVEUR" to any port 10250 proto tcp
fi
curl -sfL https://get.k3s.io | K3S_URL="https://$SERVEUR:6443" K3S_TOKEN="$JETON" K3S_NODE_NAME="$nom" sh -
echo; systemctl is-active k3s-agent && echo "✔ la machine a rejoint le cluster : l'administrateur la verra dans « Machines en réseau »."
