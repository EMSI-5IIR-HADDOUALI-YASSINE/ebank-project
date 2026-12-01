package ma.emsi.ebank.customer.mcp;

import ma.emsi.ebank.customer.entities.Customer;
import ma.emsi.ebank.customer.repositories.CustomerRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** Fonctionnalités du Customer-Service exposées comme outils MCP. */
@Component
public class CustomerTools {

    private final CustomerRepository customerRepository;

    public CustomerTools(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Tool(description = "Retourne la liste de tous les clients de la banque")
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Tool(description = "Retourne un client à partir de son identifiant")
    public Customer getCustomerById(@ToolParam(description = "Identifiant du client") Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Client introuvable : " + id));
    }

    @Tool(description = "Recherche des clients dont le nom contient un mot-clé")
    public List<Customer> searchCustomers(@ToolParam(description = "Mot-clé du nom") String keyword) {
        return customerRepository.findByNameContainingIgnoreCase(keyword);
    }

    @Tool(description = "Crée un nouveau client")
    public Customer createCustomer(@ToolParam(description = "Nom complet") String name,
                                   @ToolParam(description = "Adresse email") String email) {
        return customerRepository.save(Customer.builder().name(name).email(email).build());
    }
}
