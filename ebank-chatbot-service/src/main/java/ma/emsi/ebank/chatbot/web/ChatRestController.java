package ma.emsi.ebank.chatbot.web;

import ma.emsi.ebank.chatbot.agents.EbankAiAgent;
import org.springframework.web.bind.annotation.*;

@RestController
public class ChatRestController {

    private final EbankAiAgent agent;

    public ChatRestController(EbankAiAgent agent) {
        this.agent = agent;
    }

    /** GET /chat?query=...&conversationId=... */
    @GetMapping(value = "/chat", produces = "text/plain;charset=UTF-8")
    public String chat(@RequestParam String query,
                       @RequestParam(defaultValue = "C1") String conversationId) {
        return agent.chat(query, conversationId);
    }
}
