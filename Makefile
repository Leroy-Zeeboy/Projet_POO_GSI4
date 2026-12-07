COMPOSE = docker compose -f infrastructure/docker-compose.yml

.PHONY: socle services arret backend web mobile tests-api regles-ia documentation

socle:          ## Démarre le socle (bases, Kafka, Keycloak, MinIO, simulateur…)
	mvn -B -f backend/pom.xml -pl :momo-simulateur -am -DskipTests package
	$(COMPOSE) --profile socle up -d --build

services:       ## Construit les JAR puis démarre tous les services (12 à 16 Go de RAM)
	mvn -B -f backend/pom.xml -DskipTests package
	$(COMPOSE) --profile socle --profile services up -d --build

arret:          ## Arrête tout
	$(COMPOSE) --profile socle --profile services --profile observabilite down

backend:        ## Build et tests de tous les modules Java
	mvn -B -f backend/pom.xml verify

web:            ## Lint, tests et build du site
	cd frontend-web && npm ci && npm run lint && npm run test && npm run build

mobile:         ## Types et tests de l'application mobile
	cd mobile && npm ci && npm run lint && npm test

tests-api:      ## Collection Newman contre la passerelle locale
	npx newman run tests/newman/logecampus.postman_collection.json -e tests/newman/environnement-test.json --env-var motDePasse=$$DEMO_MOT_DE_PASSE --delay-request 1000

regles-ia:      ## Régénère .cursorrules : copie intégrale d'AGENTS.md (AGENTS.md fait foi)
	printf '%s\n\n' "<!-- Copie intégrale d'AGENTS.md, générée par « make regles-ia ». Ne pas modifier ce fichier : en cas de conflit, AGENTS.md fait foi. -->" > .cursorrules
	cat AGENTS.md >> .cursorrules

documentation:  ## Regénère les versions Word (.docx) à partir des fichiers Markdown de documentation/
	python3 documentation/generer-word.py
