package ma.emsi.ebank.chatbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EbankChatbotServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EbankChatbotServiceApplication.class, args);
    }
}
