#!/bin/bash

# 1. Vérification des arguments
if [ -z "$1" ] || [ -z "$2" ]; then
    echo "Usage: $0 <nom-de-la-branche> \"<message-du-commit>\""
    exit 1
fi

Branch=$1
Commit=$2

# 2. Vérifier que le dossier actuel est bien un dépôt Git
if ! git rev-parse --is-inside-work-tree > /dev/null 2>&1; then
    echo "Erreur : Ce dossier n'est pas un dépôt Git."
    exit 1
fi

# 3. Vérifier l'existence de la branche (en local ou sur origin)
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
    # La branche n'existe nulle part : on demande confirmation
    read -p "La branche '$Branch' n'existe pas. Voulez-vous la créer ? (o/n) : " reponse
    if [[ "$reponse" =~ ^[oOyY]$ ]]; then
        git checkout -b "$Branch"
        echo "Branche '$Branch' créée et sélectionnée."
    else
        echo "Opération annulée."
        exit 1
    fi
fi

# 4. Vérifier s'il y a des modifications à enregistrer
if [ -z "$(git status --porcelain)" ]; then
    echo "Aucune modification détectée. Rien à commiter."
    exit 0
fi

# 5. Exécution du Add, Commit et Push
echo "Ajout des fichiers..."
git add .

echo "Création du commit..."
git commit -m "$Commit"

echo "Envoi vers GitHub/GitLab sur la branche '$Branch'..."
git push -u origin "$Branch"

echo "Terminé avec succès !"
