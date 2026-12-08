package banking;

/** Boundary between the web interface and banking services. */
public class ClientController {
    private final AccountService accounts;
    private final TransactionProcessor transactions;
    public ClientController(AccountService accounts, TransactionProcessor transactions) {
        this.accounts = accounts;
        this.transactions = transactions;
    }
    public OperationResult transaction(String number, String action, String rawAmount, String destination) {
        double amount;
        try { amount = Double.parseDouble(rawAmount == null ? "" : rawAmount.strip()); }
        catch (NumberFormatException e) { return OperationResult.fail("Enter a valid numeric amount."); }
        return switch (action == null ? "" : action) {
            case "deposit" -> transactions.deposit(number, amount);
            case "withdraw" -> transactions.withdraw(number, amount);
            case "transfer" -> transactions.transfer(number, destination, amount);
            default -> OperationResult.fail("Unknown operation.");
        };
    }
    public OperationResult updateProfile(String number, String name, String email) {
        return accounts.updateProfile(number, name, email);
    }
    public OperationResult adminAction(String number, String event) { return accounts.transition(number, event); }
    public ClientAccount register(String name, String email) { return accounts.register(name, email); }
}
