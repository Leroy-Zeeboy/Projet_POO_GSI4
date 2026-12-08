# Migration de configuration : serveur source -> serveur destination.
# Réutilise ansible_cible (ansible_cibles.sh) pour choisir chaque serveur. Chargé à la fin de ansible.sh.
# Rien n'est activé sur la destination : les fichiers vont dans /opt/migration/nginx/<source>/.

menu_migration() {
  local args=() CIBLE="" DISTANTE=0 src="" dst="" src_args=() dst_args=() src_hote="" essai=()
  export ANSIBLE_CONFIG="$PWD/ansible/ansible.cfg"
  export PYTHONWARNINGS=ignore
  choisir "Migration : que veux-tu copier ?" "Configuration nginx" "Retour" || return
  [ "$CHOIX" = 0 ] || return

  clear
  echo "ÉTAPE 1/3 : serveur SOURCE (on le lit seulement, rien n'y est modifié)."
  read -rp "Entrée pour choisir la source... " _
  ansible_cible || return
  src_args=("${args[@]}"); src="$CIBLE"; src_hote="${args[1]%,}"

  clear
  echo "ÉTAPE 2/3 : serveur DESTINATION (source choisie : $src)."
  read -rp "Entrée pour choisir la destination... " _
  ansible_cible || return
  dst_args=("${args[@]}"); dst="$CIBLE"
  [ "$src" != "$dst" ] || { clear; echo "La source et la destination sont la même machine."; read -rp "Entrée... " _; return; }

  choisir "Mode ($src -> $dst)" "Simulation (--check)" "Exécution réelle" "Retour" || return
  case $CHOIX in
    0) essai=(--check) ;;
    1) ;;
    *) return ;;
  esac

  clear
  echo "ÉTAPE 3/3 : lecture de nginx sur $src, puis dépôt sur $dst."
  confirmer "Lire la configuration nginx de $src (rien n'y est modifié) ?" || return
  lancer ansible-playbook "${src_args[@]}" -K "${essai[@]+"${essai[@]}"}" ansible/playbooks/migration-nginx-lire.yml

  if [ ${#essai[@]} -eq 0 ]; then
    clear
    echo "Fichiers récupérés sur ce PC (ansible/migration/nginx/$src_hote) :"
    find "ansible/migration/nginx/$src_hote" -type f 2>/dev/null | sed "s|^ansible/migration/nginx/||" | head -40
    echo
  fi
  confirmer "Déposer sur $dst dans /opt/migration/nginx/ (nginx n'est pas modifié) ?" || return
  lancer ansible-playbook "${dst_args[@]}" -K -e "source_hote=$src_hote" "${essai[@]+"${essai[@]}"}" ansible/playbooks/migration-nginx-deposer.yml
}
