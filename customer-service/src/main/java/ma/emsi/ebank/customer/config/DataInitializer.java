package ma.emsi.ebank.customer.config;

import ma.emsi.ebank.customer.entities.Customer;
import ma.emsi.ebank.customer.repositories.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seed(CustomerRepository repository) {
        return args -> repository.saveAll(List.of(
                Customer.builder().name("Yassine").email("yassine@gmail.com").build(),
                Customer.builder().name("Mohamed").email("mohamed@gmail.com").build(),
                Customer.builder().name("Imane").email("imane@gmail.com").build()));
    }
}
