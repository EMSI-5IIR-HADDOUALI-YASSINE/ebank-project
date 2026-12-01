package ma.emsi.ebank.chatbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Component;

/**
 * Agent IA : cerveau = LLM, corps = outils MCP exposés par Customer-Service et EBank-Service.
 * Spring Boot 4 / Spring AI 2 : la mémoire est indexée par un CONVERSATION_ID.
 */
@Component
public class EbankAiAgent {

    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant bancaire de EBank. Tu aides les utilisateurs à consulter leurs clients,
            leurs comptes et à effectuer des opérations (versement, retrait, virement, création de compte)
            en utilisant EXCLUSIVEMENT les outils mis à ta disposition.
            - Ne jamais inventer d'identifiants ni de soldes : interroge les outils.
            - Avant toute opération qui modifie un solde, assure-toi d'avoir les bons identifiants de comptes.
            - Réponds dans la langue de l'utilisateur. Quand on te demande un tableau, utilise un tableau Markdown.
            """;

    private final ChatClient chatClient;

    public EbankAiAgent(ChatClient.Builder chatClientBuilder, ToolCallbackProvider tools, ChatMemory chatMemory) {
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultToolCallbacks(tools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    /** Conversation par défaut (REST). */
    public String chat(String query) {
        return chat(query, "C1");
    }

    /** Une mémoire distincte par conversation (REST, chat Telegram, salon Discord...). */
    public String chat(String query, String conversationId) {
        return chatClient.prompt()
                .user(query)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }
}
