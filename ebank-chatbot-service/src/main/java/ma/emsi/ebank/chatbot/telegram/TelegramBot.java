package ma.emsi.ebank.chatbot.telegram;

import ma.emsi.ebank.chatbot.agents.EbankAiAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Client Telegram par long polling sur l'API Bot (getUpdates / sendMessage).
 * Actif uniquement si la variable TELEGRAM_BOT_TOKEN est définie.
 */
@Component
@ConditionalOnExpression("'${telegram.bot.token:}' != ''")
public class TelegramBot {

    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);

    private final EbankAiAgent agent;
    private final RestClient http;
    private long offset = 0;

    public TelegramBot(EbankAiAgent agent, @Value("${telegram.bot.token}") String token) {
        this.agent = agent;
        this.http = RestClient.builder().baseUrl("https://api.telegram.org/bot" + token).build();
        log.info("Telegram bot activé");
    }

    @SuppressWarnings("unchecked")
    @Scheduled(fixedDelay = 1000)
    public void poll() {
        try {
            Map<String, Object> response = http.get()
                    .uri("/getUpdates?timeout=25&offset={o}", offset)
                    .retrieve().body(Map.class);
            if (response == null || !Boolean.TRUE.equals(response.get("ok"))) return;
            for (Map<String, Object> update : (List<Map<String, Object>>) response.get("result")) {
                offset = ((Number) update.get("update_id")).longValue() + 1;
                Map<String, Object> message = (Map<String, Object>) update.get("message");
                if (message == null || message.get("text") == null) continue;
                Object chatId = ((Map<String, Object>) message.get("chat")).get("id");
                handle(String.valueOf(chatId), (String) message.get("text"));
            }
        } catch (Exception e) {
            log.warn("Telegram polling : {}", e.getMessage());
        }
    }

    private void handle(String chatId, String text) {
        String answer;
        try {
            answer = agent.chat(text, "telegram-" + chatId);
        } catch (Exception e) {
            answer = "Désolé, une erreur est survenue : " + e.getMessage();
        }
        // Telegram limite un message à 4096 caractères
        if (answer.length() > 4000) answer = answer.substring(0, 4000) + "…";
        http.post().uri("/sendMessage")
                .body(Map.of("chat_id", chatId, "text", answer))
                .retrieve().toBodilessEntity();
    }
}
