# EBank — Micro-services Spring Cloud, Agentic AI, MCP, Angular, Telegram

Projet de synthèse (Spring Boot 4.1 · Spring Cloud 2025.1 · Spring AI 2.0 · Angular 21).

## Architecture
| Module | Port | Rôle |
|---|---|---|
| `discovery-service` | 8761 | Eureka |
| `config-service` | 9999 | Spring Cloud Config (dépôt `config-repo` en classpath) |
| `gateway-service` | 8888 | Spring Cloud Gateway (routes `/customers`, `/accounts`, `/chat`) |
| `customer-service` | 8081 | Clients — REST, Swagger, serveur MCP (`/mcp`) |
| `ebank-service` | 8082 | Comptes & opérations — OpenFeign → Customer, Resilience4J, Swagger, serveur MCP (`/mcp`) |
| `ebank-chatbot-service` | 8083 | Agent Spring AI + client MCP + REST + Telegram + Discord |
| `ebank-angular-front` | 4200 | Front Angular (comptes, clients, chatbot) |

## Configuration des secrets
Aucune clé n'est dans le dépôt. Deux possibilités :
- copier `ebank-chatbot-service/src/main/resources/application-local.properties.example` en `application-local.properties` (ignoré par Git) et y mettre la clé OpenAI et, si besoin, `telegram.bot.token` / `discord.bot.token` ;
- ou définir les variables d'environnement `OPENAI_API_KEY`, `TELEGRAM_BOT_TOKEN`, `DISCORD_BOT_TOKEN` (voir `.env.example`).

Alternative gratuite : remplacer `spring-ai-starter-model-openai` par `spring-ai-starter-model-ollama` dans le `pom.xml` du chatbot et utiliser `spring.ai.ollama.*` (un petit modèle comme `llama3.2` appelle mal les outils EBank ; préférer un modèle plus gros).

## Ordre de démarrage
1. `discovery-service` 2. `customer-service` 3. `ebank-service` (**après** Customer, sinon aucun compte n'est créé au démarrage) 4. `gateway-service` 5. `ebank-chatbot-service` (les serveurs MCP doivent être up) 6. front : `cd ebank-angular-front && npm install && npm start`

`config-service` (port 9999) est optionnel : les valeurs par défaut sont aussi dans chaque `application.properties`.

Build : `mvn -q -DskipTests package` à la racine, ou lancer chaque `*Application` depuis IntelliJ. Les bases H2 sont en mémoire : les données de démonstration sont recréées à chaque démarrage.

## Tests
- **Swagger UI** : http://localhost:8081/swagger-ui.html et http://localhost:8082/swagger-ui.html
- **Postman / `requests.http`** : via la Gateway sur le port 8888
- **Circuit breaker** : arrêter `customer-service`, appeler `GET /accounts` → les clients apparaissent « Not Available » (fallback Feign) au lieu d'une erreur ; relancer le service, le circuit se referme après 10 s.
- **MCP** : tester les deux serveurs (`http://localhost:8081/mcp`, `http://localhost:8082/mcp`) avec MCP Inspector (`npx @modelcontextprotocol/inspector`, transport *Streamable HTTP*).
- **Chatbot REST** : `GET http://localhost:8083/chat?query=...&conversationId=C1`
- **Telegram** : créer un bot avec @BotFather, renseigner `telegram.bot.token`, redémarrer le chatbot, écrire au bot.
- **Discord** : créer une application + bot, activer *Message Content Intent*, renseigner `discord.bot.token`.

## Notes
- La mémoire de l'agent utilise `ChatMemory.CONVERSATION_ID` (Spring Boot 4) : une conversation par canal (`telegram-<chatId>`, `discord-<channelId>`, `web-<id>`).
- Après un redémarrage de `ebank-service`, patienter ~30 s avant d'appeler la Gateway (cache Eureka) : un 503 temporaire est normal.
