#!/usr/bin/env bash
# Cree l'historique Git module par module (a lancer une seule fois depuis la racine du projet).
set -e
cd "$(dirname "$0")/.."
if [ -d .git ]; then echo "Un depot Git existe deja : arret."; exit 1; fi
git init -b main

git add -- 'pom.xml' '.gitignore' '.env.example'
git commit -q -m 'chore: add parent pom, gitignore and secrets template'

git add -- 'discovery-service'
git commit -q -m 'feat(discovery-service): add Eureka discovery server'

git add -- 'config-service'
git commit -q -m 'feat(config-service): add Spring Cloud Config server with native config-repo'

git add -- 'customer-service/pom.xml' 'customer-service/src/main/resources' 'customer-service/src/main/java/ma/emsi/ebank/customer/CustomerServiceApplication.java' 'customer-service/src/main/java/ma/emsi/ebank/customer/config/DataInitializer.java' 'customer-service/src/main/java/ma/emsi/ebank/customer/entities' 'customer-service/src/main/java/ma/emsi/ebank/customer/repositories' 'customer-service/src/main/java/ma/emsi/ebank/customer/web'
git commit -q -m 'feat(customer-service): add Customer entity, repository and REST API'

git add -- 'customer-service/src/main/java/ma/emsi/ebank/customer/mcp' 'customer-service/src/main/java/ma/emsi/ebank/customer/config/McpConfig.java'
git commit -q -m 'feat(customer-service): expose customer tools through an MCP server'

git add -- 'ebank-service/pom.xml' 'ebank-service/src/main/resources' 'ebank-service/src/main/java/ma/emsi/ebank/ebank/EbankServiceApplication.java' 'ebank-service/src/main/java/ma/emsi/ebank/ebank/entities' 'ebank-service/src/main/java/ma/emsi/ebank/ebank/enums' 'ebank-service/src/main/java/ma/emsi/ebank/ebank/dto' 'ebank-service/src/main/java/ma/emsi/ebank/ebank/repositories'
git commit -q -m 'feat(ebank-service): add account and operation entities, enums, DTOs and repositories'

git add -- 'ebank-service/src/main/java/ma/emsi/ebank/ebank/services' 'ebank-service/src/main/java/ma/emsi/ebank/ebank/web' 'ebank-service/src/main/java/ma/emsi/ebank/ebank/exceptions' 'ebank-service/src/main/java/ma/emsi/ebank/ebank/config/DataInitializer.java'
git commit -q -m 'feat(ebank-service): add account service, REST API and error handling'

git add -- 'ebank-service/src/main/java/ma/emsi/ebank/ebank/clients' 'ebank-service/src/main/java/ma/emsi/ebank/ebank/model'
git commit -q -m 'feat(ebank-service): call customer-service with OpenFeign and Resilience4J circuit breaker'

git add -- 'ebank-service/src/main/java/ma/emsi/ebank/ebank/mcp' 'ebank-service/src/main/java/ma/emsi/ebank/ebank/config/McpConfig.java'
git commit -q -m 'feat(ebank-service): expose banking operations through an MCP server'

git add -- 'gateway-service'
git commit -q -m 'feat(gateway-service): add Spring Cloud Gateway with routes and CORS'

git add -- 'ebank-chatbot-service/pom.xml' 'ebank-chatbot-service/src/main/resources/application.properties' 'ebank-chatbot-service/src/main/resources/application-local.properties.example' 'ebank-chatbot-service/src/main/java/ma/emsi/ebank/chatbot/EbankChatbotServiceApplication.java' 'ebank-chatbot-service/src/main/java/ma/emsi/ebank/chatbot/agents' 'ebank-chatbot-service/src/main/java/ma/emsi/ebank/chatbot/web'
git commit -q -m 'feat(ebank-chatbot-service): add Spring AI agent with chat memory and MCP client'

git add -- 'ebank-chatbot-service/src/main/java/ma/emsi/ebank/chatbot/telegram'
git commit -q -m 'feat(ebank-chatbot-service): add Telegram bot'

git add -- 'ebank-chatbot-service/src/main/java/ma/emsi/ebank/chatbot/discord'
git commit -q -m 'feat(ebank-chatbot-service): add Discord bot'

git add -- 'ebank-angular-front/.editorconfig' 'ebank-angular-front/.prettierrc' 'ebank-angular-front/.gitignore' 'ebank-angular-front/.vscode' 'ebank-angular-front/README.md' 'ebank-angular-front/angular.json' 'ebank-angular-front/package.json' 'ebank-angular-front/package-lock.json' 'ebank-angular-front/public' 'ebank-angular-front/tsconfig.json' 'ebank-angular-front/tsconfig.app.json' 'ebank-angular-front/tsconfig.spec.json' 'ebank-angular-front/src/index.html' 'ebank-angular-front/src/main.ts' 'ebank-angular-front/src/styles.css' 'ebank-angular-front/src/app/app.config.ts' 'ebank-angular-front/src/app/app.css' 'ebank-angular-front/src/app/app.html' 'ebank-angular-front/src/app/app.routes.ts' 'ebank-angular-front/src/app/app.ts' 'ebank-angular-front/src/app/accounts' 'ebank-angular-front/src/app/customers' 'ebank-angular-front/src/app/services'
git commit -q -m 'feat(ebank-angular-front): add Angular app with accounts and customers pages'

git add -- 'ebank-angular-front/src/app/chat'
git commit -q -m 'feat(ebank-angular-front): add chatbot page'

git add -- 'requests.http'
git commit -q -m 'test: add HTTP requests for the gateway'

git add -- 'README.md' 'scripts'
git commit -q -m 'docs: add README with architecture, setup, startup order and tests'

echo; echo "=== Verification des secrets ==="
if git ls-files | grep -E "application-local\.properties$|(^|/)\.env$"; then echo "ERREUR : un fichier secret est suivi par Git !"; exit 1; fi
if git grep -I -E "sk-proj-|[0-9]{8,10}:AA[A-Za-z0-9_-]{30,}" -- . ':!scripts' ; then echo "ERREUR : un secret apparait dans le code !"; exit 1; fi
echo "OK : aucun secret dans le depot."; echo; git log --oneline; echo
echo "Fichiers non suivis restants (doivent etre vides ou ignores) :"; git status --short
echo; echo "Etape suivante : creer un depot VIDE sur GitHub puis :"
echo "  git remote add origin https://github.com/<utilisateur>/<depot>.git"
echo "  git push -u origin main"
