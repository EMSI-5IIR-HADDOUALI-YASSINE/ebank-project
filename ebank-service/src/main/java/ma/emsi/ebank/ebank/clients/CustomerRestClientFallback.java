package ma.emsi.ebank.ebank.clients;

import ma.emsi.ebank.ebank.model.Customer;
import org.springframework.stereotype.Component;

import java.util.List;

/** Solution de repli quand Customer-Service est indisponible (circuit ouvert ou erreur). */
@Component
public class CustomerRestClientFallback implements CustomerRestClient {

    @Override
    public Customer getCustomerById(Long id) {
        return new Customer(id, "Not Available", "Not Available");
    }

    @Override
    public List<Customer> allCustomers() {
        return List.of();
    }
}
