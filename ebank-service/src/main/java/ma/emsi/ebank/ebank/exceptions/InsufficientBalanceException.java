package ma.emsi.ebank.ebank.exceptions;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String id) {
        super("Solde insuffisant sur le compte : " + id);
    }
}
