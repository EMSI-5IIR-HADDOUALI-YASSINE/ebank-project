package ma.emsi.ebank.ebank.clients;

import ma.emsi.ebank.ebank.model.Customer;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Client REST déclaratif (OpenFeign) vers Customer-Service.
 * Le nom est résolu via Eureka + load balancing. En cas de panne, le circuit breaker
 * Resilience4J déclenche le fallback (voir spring.cloud.openfeign.circuitbreaker.enabled).
 */
@FeignClient(name = "CUSTOMER-SERVICE", fallback = CustomerRestClientFallback.class)
public interface CustomerRestClient {

    @GetMapping("/customers/{id}")
    Customer getCustomerById(@PathVariable("id") Long id);

    @GetMapping("/customers")
    List<Customer> allCustomers();
}
