package ma.emsi.ebank.ebank.mcp;

import ma.emsi.ebank.ebank.dto.AccountResponse;
import ma.emsi.ebank.ebank.entities.AccountOperation;
import ma.emsi.ebank.ebank.enums.AccountType;
import ma.emsi.ebank.ebank.services.AccountService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Fonctionnalités de EBank-Service exposées comme outils MCP pour l'agent IA. */
@Component
public class AccountTools {

    private final AccountService service;

    public AccountTools(AccountService service) {
        this.service = service;
    }

    @Tool(description = "Retourne la liste de tous les comptes bancaires avec le client propriétaire")
    public List<AccountResponse> getAllAccounts() { return service.allAccounts(); }

    @Tool(description = "Retourne les détails d'un compte bancaire (solde, type, client) à partir de son identifiant")
    public AccountResponse getAccountById(@ToolParam(description = "Identifiant du compte (UUID)") String accountId) {
        return service.getAccount(accountId);
    }

    @Tool(description = "Retourne les comptes bancaires d'un client")
    public List<AccountResponse> getAccountsByCustomer(@ToolParam(description = "Identifiant du client") Long customerId) {
        return service.accountsByCustomer(customerId);
    }

    @Tool(description = "Retourne l'historique des opérations d'un compte, les plus récentes d'abord")
    public List<AccountOperation> getAccountOperations(@ToolParam(description = "Identifiant du compte") String accountId) {
        return service.history(accountId);
    }

    @Tool(description = "Crée un nouveau compte bancaire pour un client")
    public AccountResponse createAccount(@ToolParam(description = "Solde initial") BigDecimal initialBalance,
                                         @ToolParam(description = "Type : CURRENT_ACCOUNT ou SAVING_ACCOUNT") AccountType type,
                                         @ToolParam(description = "Identifiant du client") Long customerId) {
        return service.createAccount(initialBalance, type, customerId);
    }

    @Tool(description = "Effectue un versement (crédit) sur un compte")
    public AccountResponse deposit(@ToolParam(description = "Identifiant du compte") String accountId,
                                   @ToolParam(description = "Montant positif") BigDecimal amount) {
        return service.deposit(accountId, amount);
    }

    @Tool(description = "Effectue un retrait (débit) sur un compte")
    public AccountResponse withdraw(@ToolParam(description = "Identifiant du compte") String accountId,
                                    @ToolParam(description = "Montant positif") BigDecimal amount) {
        return service.withdraw(accountId, amount);
    }

    @Tool(description = "Effectue un virement d'un compte source vers un compte destination")
    public String transfer(@ToolParam(description = "Identifiant du compte source") String sourceAccountId,
                           @ToolParam(description = "Identifiant du compte destination") String destinationAccountId,
                           @ToolParam(description = "Montant positif") BigDecimal amount) {
        service.transfer(sourceAccountId, destinationAccountId, amount);
        return "Virement de " + amount + " effectué de " + sourceAccountId + " vers " + destinationAccountId;
    }
}
