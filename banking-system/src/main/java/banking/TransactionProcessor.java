package banking;

import java.util.Locale;

/** Transaction orchestration. Account.java remains the unmodified baseline. */
public class TransactionProcessor {
    private final AccountService accounts;
    public TransactionProcessor(AccountService accounts) { this.accounts = accounts; }

    public OperationResult deposit(String number, double amount) {
        ClientAccount client = accounts.find(number);
        if (client == null) return OperationResult.fail("Account not found.");
        if (!validAmount(amount)) return OperationResult.fail("Amount must be positive and finite.");
        if (client.getStatus().equals("Unverified")) return OperationResult.fail("Verify your account first.");
        // Intentionally delegates suspended deposits to the original Account class.
        if (!client.getAccount().deposit(amount)) return OperationResult.fail("Deposit rejected.");
        client.record("Deposit: " + money(amount));
        return OperationResult.ok("Deposit successful.");
    }
    public OperationResult withdraw(String number, double amount) {
        ClientAccount client = accounts.find(number);
        if (client == null) return OperationResult.fail("Account not found.");
        if (!validAmount(amount)) return OperationResult.fail("Amount must be positive and finite.");
        if (client.getStatus().equals("Unverified")) return OperationResult.fail("Verify your account first.");
        if (!client.getAccount().withdraw(amount)) return OperationResult.fail("Withdrawal rejected.");
        client.record("Withdrawal: " + money(amount));
        return OperationResult.ok("Withdrawal successful.");
    }
    public OperationResult transfer(String from, String to, double amount) {
        ClientAccount source = accounts.find(from);
        ClientAccount target = accounts.find(to);
        if (source == null || target == null) return OperationResult.fail("Account not found.");
        if (from.equals(to)) return OperationResult.fail("Cannot transfer to the same account.");
        if (!validAmount(amount)) return OperationResult.fail("Amount must be positive and finite.");
        if (!source.getStatus().equals("Verified") || !target.getStatus().equals("Verified"))
            return OperationResult.fail("Both accounts must be verified.");
        if (!source.getAccount().withdraw(amount)) return OperationResult.fail("Transfer rejected: insufficient balance.");
        if (!target.getAccount().deposit(amount)) {
            source.getAccount().deposit(amount);
            return OperationResult.fail("Transfer rejected by destination account.");
        }
        source.record("Transfer to " + to + ": " + money(amount));
        target.record("Transfer from " + from + ": " + money(amount));
        return OperationResult.ok("Transfer successful.");
    }
    private boolean validAmount(double amount) { return Double.isFinite(amount) && amount > 0; }
    static String money(double amount) { return String.format(Locale.US, "$%,.2f", amount); }
}
