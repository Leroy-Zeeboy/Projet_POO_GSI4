#!/bin/bash

# Variables par défaut
Branch=""
Commit=""
NoPush=false

# 1. Lecture des arguments (flags)
while [[ "$#" -gt 0 ]]; do
    case $1 in
        -n|--name)
            Branch="$2"
            shift 2
            ;;
        -c|--commit)
            Commit="$2"
            shift 2
            ;;
        -np|--no-push)
            NoPush=true
            shift 1
            ;;
        *)
            echo "Option inconnue : $1"
            echo "Usage: bash $0 [-n <branche>] -c \"<message>\" [-np]"
            exit 1
            ;;
    esac
done

# 2. Vérifier que le dossier actuel est bien un dépôt Git
if ! git rev-parse --is-inside-work-tree > /dev/null 2>&1; then
    echo "Erreur : Ce dossier n'est pas un dépôt Git."
    exit 1
fi

# 3. Vérifier que le message de commit est bien fourni
if [ -z "$Commit" ]; then
    echo "Erreur : Veuillez entrer la description du commit avec -c \"votre message\""
    exit 1
fi

# Récupérer la branche actuelle
CurrentBranch=$(git branch --show-current)

# Si -n n'a pas été précisé, on prend la branche actuelle
if [ -z "$Branch" ]; then
    Branch="$CurrentBranch"
    echo "Aucune branche spécifiée. Utilisation de la branche actuelle : '$Branch'"
fi

# 4. Vérifier si on doit changer de branche
if [ "$Branch" != "$CurrentBranch" ]; then
    git fetch origin > /dev/null 2>&1
    local_exists=$(git branch --list "$Branch")
    remote_exists=$(git ls-remote --heads origin "$Branch")

    if [ -n "$local_exists" ]; then
        echo "Basculement sur la branche locale '$Branch'..."
        git checkout "$Branch"
    elif [ -n "$remote_exists" ]; then
        echo "La branche '$Branch' existe sur le serveur. Récupération..."
        git checkout -b "$Branch" "origin/$Branch"
    else
        read -p "La branche '$Branch' n'existe pas. Voulez-vous la créer ? (o/n) : " reponse
        if [[ "$reponse" =~ ^[oOyY]$ ]]; then
            git checkout -b "$Branch"
            echo "Branche '$Branch' créée et sélectionnée."
        else
            echo "Opération annulée."
            exit 1
        fi
    fi
else
    echo "Vous êtes déjà sur la branche '$Branch'."
fi

# 5. Vérifier s'il y a des modifications à enregistrer
if [ -z "$(git status --porcelain)" ]; then
    echo "Aucune modification détectée. Rien à commiter."
    exit 0
fi

# 6. Exécution du Add et du Commit
echo "Ajout des fichiers..."
git add .

echo "Création du commit..."
git commit -m "$Commit"

# 7. Gestion du Push conditionnel (-np)
if [ "$NoPush" = true ]; then
    echo "Option -np activée : le commit a été fait en local uniquement (pas de push)."
else
    echo "Envoi vers le serveur distant sur la branche '$Branch'..."
    git push -u origin "$Branch"
fi

echo "Terminé !"
