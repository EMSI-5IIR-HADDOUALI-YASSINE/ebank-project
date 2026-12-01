package ma.emsi.ebank.ebank.web;

import jakarta.validation.Valid;
import ma.emsi.ebank.ebank.dto.*;
import ma.emsi.ebank.ebank.entities.AccountOperation;
import ma.emsi.ebank.ebank.services.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountRestController {

    private final AccountService service;

    public AccountRestController(AccountService service) {
        this.service = service;
    }

    @GetMapping
    public List<AccountResponse> allAccounts() { return service.allAccounts(); }

    @GetMapping("/{id}")
    public AccountResponse getAccount(@PathVariable String id) { return service.getAccount(id); }

    @GetMapping("/customer/{customerId}")
    public List<AccountResponse> byCustomer(@PathVariable Long customerId) { return service.accountsByCustomer(customerId); }

    @GetMapping("/{id}/operations")
    public List<AccountOperation> history(@PathVariable String id) { return service.history(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(@Valid @RequestBody CreateAccountRequest r) {
        return service.createAccount(r.initialBalance(), r.type(), r.customerId());
    }

    @PostMapping("/{id}/deposit")
    public AccountResponse deposit(@PathVariable String id, @Valid @RequestBody AmountRequest r) {
        return service.deposit(id, r.amount());
    }

    @PostMapping("/{id}/withdraw")
    public AccountResponse withdraw(@PathVariable String id, @Valid @RequestBody AmountRequest r) {
        return service.withdraw(id, r.amount());
    }

    @PostMapping("/transfer")
    public void transfer(@Valid @RequestBody TransferRequest r) {
        service.transfer(r.sourceAccountId(), r.destinationAccountId(), r.amount());
    }
}
