package banking;

import java.util.ArrayList;
import java.util.List;

/** Client profile and account metadata for the teaching application. */
public final class ClientAccount {
    private final String number;
    private String name;
    private String email;
    private String status;
    private final Account account;
    private final List<String> statement = new ArrayList<>();

    public ClientAccount(String number, String name, String email, double balance, String status) {
        this.number = number;
        this.name = name;
        this.email = email;
        this.status = status;
        this.account = new Account(balance, status);
    }
    public String getNumber() { return number; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getStatus() { return status; }
    public Account getAccount() { return account; }
    public List<String> getStatement() { return List.copyOf(statement); }
    void updateProfile(String name, String email) { this.name = name; this.email = email; }
    void changeStatus(String status) { this.status = status; account.setStatus(status); }
    void record(String entry) { statement.add(entry); }
}
