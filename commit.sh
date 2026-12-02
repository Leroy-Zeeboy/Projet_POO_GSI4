#!/bin/bash

Branch=$1

echo "$Branch"
if [ -z "$2"];then
	echo "Erreur: Veuiller entrer la description du commit"
	exit 1
fi

Commit=$2
#echo "Donnez le nom de la branche"

#read branch 

git add .
git commit -m "$Commit"
git push -u origin $branch
git push --mirror
