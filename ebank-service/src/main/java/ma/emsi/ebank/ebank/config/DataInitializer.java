package ma.emsi.ebank.ebank.config;

import ma.emsi.ebank.ebank.clients.CustomerRestClient;
import ma.emsi.ebank.ebank.enums.AccountType;
import ma.emsi.ebank.ebank.services.AccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/** Crée quelques comptes de démo si Customer-Service est joignable au démarrage. */
@Configuration
public class DataInitializer {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner seed(AccountService service, CustomerRestClient customers) {
        return args -> {
            try {
                customers.allCustomers().forEach(c -> {
                    service.createAccount(new BigDecimal("5000"), AccountType.CURRENT_ACCOUNT, c.id());
                    service.createAccount(new BigDecimal("12000"), AccountType.SAVING_ACCOUNT, c.id());
                });
            } catch (Exception e) {
                log.warn("Données de démo non créées (Customer-Service indisponible ?) : {}", e.getMessage());
            }
        };
    }
}
