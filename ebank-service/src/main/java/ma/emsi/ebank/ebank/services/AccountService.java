package ma.emsi.ebank.ebank.services;

import ma.emsi.ebank.ebank.clients.CustomerRestClient;
import ma.emsi.ebank.ebank.dto.AccountResponse;
import ma.emsi.ebank.ebank.entities.AccountOperation;
import ma.emsi.ebank.ebank.entities.BankAccount;
import ma.emsi.ebank.ebank.enums.AccountType;
import ma.emsi.ebank.ebank.enums.OperationType;
import ma.emsi.ebank.ebank.exceptions.AccountNotFoundException;
import ma.emsi.ebank.ebank.exceptions.InsufficientBalanceException;
import ma.emsi.ebank.ebank.repositories.AccountOperationRepository;
import ma.emsi.ebank.ebank.repositories.BankAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AccountService {

    private final BankAccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;
    private final CustomerRestClient customerRestClient;

    public AccountService(BankAccountRepository accountRepository,
                          AccountOperationRepository operationRepository,
                          CustomerRestClient customerRestClient) {
        this.accountRepository = accountRepository;
        this.operationRepository = operationRepository;
        this.customerRestClient = customerRestClient;
    }

    public AccountResponse createAccount(BigDecimal initialBalance, AccountType type, Long customerId) {
        // Vérifie que le client existe (appel synchrone OpenFeign)
        customerRestClient.getCustomerById(customerId);
        BankAccount account = accountRepository.save(BankAccount.builder()
                .id(UUID.randomUUID().toString())
                .balance(initialBalance)
                .createdAt(Instant.now())
                .type(type)
                .customerId(customerId)
                .build());
        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> allAccounts() {
        return accountRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(String id) {
        return toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> accountsByCustomer(Long customerId) {
        return accountRepository.findByCustomerId(customerId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AccountOperation> history(String accountId) {
        find(accountId);
        return operationRepository.findByAccountIdOrderByDateDesc(accountId);
    }

    public AccountResponse deposit(String id, BigDecimal amount) {
        BankAccount account = find(id);
        account.setBalance(account.getBalance().add(amount));
        record(id, amount, OperationType.CREDIT, "Versement");
        return toResponse(accountRepository.save(account));
    }

    public AccountResponse withdraw(String id, BigDecimal amount) {
        BankAccount account = find(id);
        if (account.getBalance().compareTo(amount) < 0) throw new InsufficientBalanceException(id);
        account.setBalance(account.getBalance().subtract(amount));
        record(id, amount, OperationType.DEBIT, "Retrait");
        return toResponse(accountRepository.save(account));
    }

    public void transfer(String sourceId, String destinationId, BigDecimal amount) {
        BankAccount source = find(sourceId);
        BankAccount destination = find(destinationId);
        if (source.getBalance().compareTo(amount) < 0) throw new InsufficientBalanceException(sourceId);
        source.setBalance(source.getBalance().subtract(amount));
        destination.setBalance(destination.getBalance().add(amount));
        record(sourceId, amount, OperationType.DEBIT, "Virement vers " + destinationId);
        record(destinationId, amount, OperationType.CREDIT, "Virement depuis " + sourceId);
        accountRepository.save(source);
        accountRepository.save(destination);
    }

    private BankAccount find(String id) {
        return accountRepository.findById(id).orElseThrow(() -> new AccountNotFoundException(id));
    }

    private void record(String accountId, BigDecimal amount, OperationType type, String description) {
        operationRepository.save(AccountOperation.builder()
                .accountId(accountId).amount(amount).type(type)
                .description(description).date(Instant.now()).build());
    }

    private AccountResponse toResponse(BankAccount a) {
        return new AccountResponse(a.getId(), a.getBalance(), a.getCreatedAt(), a.getType(),
                customerRestClient.getCustomerById(a.getCustomerId()));
    }
}
