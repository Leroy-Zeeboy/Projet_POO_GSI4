read -r -p "Utilisateur Keycloak : " KC_USER
read -r -s -p "Mot de passe : " KC_PASSWORD
echo

TOKEN=$(curl -fsS -X POST \
  http://localhost:8180/realms/etatcivil/protocol/openid-connect/token \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  --data-urlencode 'client_id=etatcivil-client' \
  --data-urlencode 'grant_type=password' \
  --data-urlencode "username=$KC_USER" \
  --data-urlencode "password=$KC_PASSWORD" \
  | python3 -c 'import json,sys; print(json.load(sys.stdin)["access_token"])')

unset KC_PASSWORD
