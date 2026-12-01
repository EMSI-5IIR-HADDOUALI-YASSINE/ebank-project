# Cree l'historique Git module par module (a lancer une seule fois : .\scripts\init-git.ps1)
$ErrorActionPreference = "Continue"
Set-Location (Join-Path $PSScriptRoot "..")
if (Test-Path .git) { Write-Host "Un depot Git existe deja : arret."; exit 1 }
git init -b main
if ($LASTEXITCODE -ne 0) { exit 1 }

function Commit($msg, $paths) { git add -- $paths; if ($LASTEXITCODE -ne 0) { throw "git add a echoue pour : $msg" }; git commit -q -m $msg; if ($LASTEXITCODE -ne 0) { throw "git commit a echoue pour : $msg" } }

Commit 'chore: add parent pom, gitignore and secrets template' @('pom.xml', '.gitignore', '.env.example')
Commit 'feat(discovery-service): add Eureka discovery server' @('discovery-service')
Commit 'feat(config-service): add Spring Cloud Config server with native config-repo' @('config-service')
Commit 'feat(customer-service): add Customer entity, repository and REST API' @('customer-service/pom.xml', 'customer-service/src/main/resources', 'customer-service/src/main/java/ma/emsi/ebank/customer/CustomerServiceApplication.java', 'customer-service/src/main/java/ma/emsi/ebank/customer/config/DataInitializer.java', 'customer-service/src/main/java/ma/emsi/ebank/customer/entities', 'customer-service/src/main/java/ma/emsi/ebank/customer/repositories', 'customer-service/src/main/java/ma/emsi/ebank/customer/web')
Commit 'feat(customer-service): expose customer tools through an MCP server' @('customer-service/src/main/java/ma/emsi/ebank/customer/mcp', 'customer-service/src/main/java/ma/emsi/ebank/customer/config/McpConfig.java')
Commit 'feat(ebank-service): add account and operation entities, enums, DTOs and repositories' @('ebank-service/pom.xml', 'ebank-service/src/main/resources', 'ebank-service/src/main/java/ma/emsi/ebank/ebank/EbankServiceApplication.java', 'ebank-service/src/main/java/ma/emsi/ebank/ebank/entities', 'ebank-service/src/main/java/ma/emsi/ebank/ebank/enums', 'ebank-service/src/main/java/ma/emsi/ebank/ebank/dto', 'ebank-service/src/main/java/ma/emsi/ebank/ebank/repositories')
Commit 'feat(ebank-service): add account service, REST API and error handling' @('ebank-service/src/main/java/ma/emsi/ebank/ebank/services', 'ebank-service/src/main/java/ma/emsi/ebank/ebank/web', 'ebank-service/src/main/java/ma/emsi/ebank/ebank/exceptions', 'ebank-service/src/main/java/ma/emsi/ebank/ebank/config/DataInitializer.java')
Commit 'feat(ebank-service): call customer-service with OpenFeign and Resilience4J circuit breaker' @('ebank-service/src/main/java/ma/emsi/ebank/ebank/clients', 'ebank-service/src/main/java/ma/emsi/ebank/ebank/model')
Commit 'feat(ebank-service): expose banking operations through an MCP server' @('ebank-service/src/main/java/ma/emsi/ebank/ebank/mcp', 'ebank-service/src/main/java/ma/emsi/ebank/ebank/config/McpConfig.java')
Commit 'feat(gateway-service): add Spring Cloud Gateway with routes and CORS' @('gateway-service')
Commit 'feat(ebank-chatbot-service): add Spring AI agent with chat memory and MCP client' @('ebank-chatbot-service/pom.xml', 'ebank-chatbot-service/src/main/resources/application.properties', 'ebank-chatbot-service/src/main/resources/application-local.properties.example', 'ebank-chatbot-service/src/main/java/ma/emsi/ebank/chatbot/EbankChatbotServiceApplication.java', 'ebank-chatbot-service/src/main/java/ma/emsi/ebank/chatbot/agents', 'ebank-chatbot-service/src/main/java/ma/emsi/ebank/chatbot/web')
Commit 'feat(ebank-chatbot-service): add Telegram bot' @('ebank-chatbot-service/src/main/java/ma/emsi/ebank/chatbot/telegram')
Commit 'feat(ebank-chatbot-service): add Discord bot' @('ebank-chatbot-service/src/main/java/ma/emsi/ebank/chatbot/discord')
Commit 'feat(ebank-angular-front): add Angular app with accounts and customers pages' @('ebank-angular-front/.editorconfig', 'ebank-angular-front/.prettierrc', 'ebank-angular-front/.gitignore', 'ebank-angular-front/.vscode', 'ebank-angular-front/README.md', 'ebank-angular-front/angular.json', 'ebank-angular-front/package.json', 'ebank-angular-front/package-lock.json', 'ebank-angular-front/public', 'ebank-angular-front/tsconfig.json', 'ebank-angular-front/tsconfig.app.json', 'ebank-angular-front/tsconfig.spec.json', 'ebank-angular-front/src/index.html', 'ebank-angular-front/src/main.ts', 'ebank-angular-front/src/styles.css', 'ebank-angular-front/src/app/app.config.ts', 'ebank-angular-front/src/app/app.css', 'ebank-angular-front/src/app/app.html', 'ebank-angular-front/src/app/app.routes.ts', 'ebank-angular-front/src/app/app.ts', 'ebank-angular-front/src/app/accounts', 'ebank-angular-front/src/app/customers', 'ebank-angular-front/src/app/services')
Commit 'feat(ebank-angular-front): add chatbot page' @('ebank-angular-front/src/app/chat')
Commit 'test: add HTTP requests for the gateway' @('requests.http')
Commit 'docs: add README with architecture, setup, startup order and tests' @('README.md', 'scripts')

Write-Host ""; Write-Host "=== Verification des secrets ==="
$bad = git ls-files | Select-String -Pattern "application-local\.properties$","(^|/)\.env$"
if ($bad) { Write-Host "ERREUR : un fichier secret est suivi par Git !"; $bad; exit 1 }
$leak = git grep -I -E "sk-proj-|[0-9]{8,10}:AA[A-Za-z0-9_-]{30,}" -- . ":!scripts"
if ($leak) { Write-Host "ERREUR : un secret apparait dans le code !"; $leak; exit 1 }
Write-Host "OK : aucun secret dans le depot."; git log --oneline
Write-Host ""; Write-Host "Fichiers non suivis restants :"; git status --short
Write-Host ""; Write-Host "Etape suivante : creer un depot VIDE sur GitHub puis :"
Write-Host "  git remote add origin https://github.com/<utilisateur>/<depot>.git"
Write-Host "  git push -u origin main"
