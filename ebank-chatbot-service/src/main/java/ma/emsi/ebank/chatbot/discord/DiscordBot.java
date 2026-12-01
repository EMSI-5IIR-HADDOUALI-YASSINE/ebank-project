package ma.emsi.ebank.chatbot.discord;

import ma.emsi.ebank.chatbot.agents.EbankAiAgent;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

/**
 * Client Discord (JDA). Actif uniquement si DISCORD_BOT_TOKEN est défini.
 * Dans le portail développeur Discord, activer "Message Content Intent".
 */
@Component
@ConditionalOnExpression("'${discord.bot.token:}' != ''")
public class DiscordBot extends ListenerAdapter implements DisposableBean {

    private static final Logger log = LoggerFactory.getLogger(DiscordBot.class);

    private final EbankAiAgent agent;
    private final JDA jda;

    public DiscordBot(EbankAiAgent agent, @Value("${discord.bot.token}") String token) throws InterruptedException {
        this.agent = agent;
        this.jda = JDABuilder.createLight(token,
                        GatewayIntent.GUILD_MESSAGES, GatewayIntent.DIRECT_MESSAGES, GatewayIntent.MESSAGE_CONTENT)
                .addEventListeners(this)
                .build()
                .awaitReady();
        log.info("Discord bot activé");
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;
        Message message = event.getMessage();
        String answer;
        try {
            answer = agent.chat(message.getContentDisplay(), "discord-" + event.getChannel().getId());
        } catch (Exception e) {
            answer = "Désolé, une erreur est survenue : " + e.getMessage();
        }
        // Discord limite un message à 2000 caractères
        if (answer.length() > 1900) answer = answer.substring(0, 1900) + "…";
        message.reply(answer).queue();
    }

    @Override
    public void destroy() {
        jda.shutdown();
    }
}
