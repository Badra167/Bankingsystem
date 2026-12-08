package banking;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory account storage and admin lifecycle operations. */
public class AccountService {
    private final Map<String, ClientAccount> accounts = new LinkedHashMap<>();
    private int nextNumber = 1005;

    public AccountService() {
        seed("1001", "John Doe", "john@example.test", 1000, "Verified");
        seed("1002", "Jane Smith", "jane@example.test", 500, "Verified");
        seed("1003", "Sam Ali", "sam@example.test", 200, "Suspended");
        seed("1004", "Alex Noor", "alex@example.test", 0, "Closed");
    }
    private void seed(String number, String name, String email, double balance, String status) {
        accounts.put(number, new ClientAccount(number, name, email, balance, status));
    }
    public ClientAccount find(String number) { return accounts.get(number); }
    public List<ClientAccount> list() { return List.copyOf(accounts.values()); }
    public ClientAccount register(String name, String email) {
        if (!validProfile(name, email)) throw new IllegalArgumentException("Enter a name and a valid email address.");
        String number = Integer.toString(nextNumber++);
        ClientAccount client = new ClientAccount(number, name.strip(), email.strip(), 0, "Unverified");
        accounts.put(number, client);
        client.record("Account registered");
        return client;
    }
    public OperationResult updateProfile(String number, String name, String email) {
        ClientAccount client = find(number);
        if (client == null) return OperationResult.fail("Account not found.");
        if (!validProfile(name, email)) return OperationResult.fail("Enter a name and a valid email address.");
        if (!client.getStatus().equals("Verified")) return OperationResult.fail("Only verified clients can edit profiles in this demo.");
        client.updateProfile(name.strip(), email.strip());
        return OperationResult.ok("Profile updated.");
    }
    private boolean validProfile(String name, String email) {
        return name != null && !name.isBlank() && email != null && email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");
    }
    public OperationResult transition(String number, String event) {
        ClientAccount client = find(number);
        if (client == null) return OperationResult.fail("Account not found.");
        String current = client.getStatus();
        String next = switch (event == null ? "" : event) {
            case "Verify" -> current.equals("Unverified") ? "Verified" : null;
            case "Violation" -> current.equals("Verified") ? "Suspended" : null;
            case "Appeal" -> current.equals("Suspended") ? "Verified" : null;
            case "AdminAction" -> (current.equals("Verified") || current.equals("Suspended")) ? "Closed" : null;
            default -> null;
        };
        if (next == null) return OperationResult.fail("Illegal transition: " + current + " / " + event);
        client.changeStatus(next);
        client.record(current + " -> " + next + " (" + event + ")");
        return OperationResult.ok("Account status changed to " + next + ".");
    }
}
