package ma.emsi.ebank.ebank.exceptions;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(String id) {
        super("Compte introuvable : " + id);
    }
}
