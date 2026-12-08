# Moteur Kubernetes : choisir kind ou k3s, démarrer et arrêter, démarrage automatique de k3s.
# Chargé par scripts/dev.sh (utilise choisir, confirmer, lancer, pause, piles_garde, pile_arreter, pile_active).

moteur_memoriser() { mkdir -p "$HOME/.config" && echo "$1" > "$HOME/.config/concourscam-moteur"; }

moteur_etat() {
  echo "Moteur choisi               : $K8S_MODE"
  echo "k3s (service)               : $(systemctl is-active k3s 2>/dev/null) ; démarrage automatique : $(systemctl is-enabled k3s 2>/dev/null)"
  echo "kind (conteneur)            : $(pile_active kind && echo en marche || echo arrêté)"
  echo "Conteneurs de développement : $(pile_active dev && echo en marche || echo arrêtés)"
  free -h | awk '/^Mem/{print "RAM disponible             : " $7}'
}

moteur_choisir() { # kind | k3s
  K8S_MODE="$1"; moteur_memoriser "$1"
  piles_garde "$1" && echo "✔ $1 est le moteur actif"
}

menu_moteur() {
  while :; do
    choisir "Moteur Kubernetes (actuel : $K8S_MODE)" "Utiliser k3s (arrête les autres piles)" \
      "Utiliser kind (arrête les autres piles)" "Arrêter le moteur actuel" "État" \
      "k3s : activer le démarrage automatique" "k3s : désactiver le démarrage automatique" "Retour" || return
    case $CHOIX in
      0) clear; moteur_choisir k3s; pause ;;
      1) clear; moteur_choisir kind; pause ;;
      2) clear; confirmer "Arrêter $K8S_MODE ? (les données sont conservées)" && pile_arreter "$K8S_MODE"; pause ;;
      3) lancer moteur_etat ;;
      4) lancer sudo systemctl enable k3s ;;
      5) lancer sudo systemctl disable k3s ;;
      *) return ;;
    esac
  done
}
