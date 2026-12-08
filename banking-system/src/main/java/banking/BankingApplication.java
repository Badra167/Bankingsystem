package banking;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Local-only classroom demo. Not an authenticated banking application. */
public class BankingApplication {
    private final AccountService accounts = new AccountService();
    private final ClientController controller = new ClientController(accounts, new TransactionProcessor(accounts));

    public static void main(String[] args) throws IOException {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        BankingApplication app = new BankingApplication();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", app::handle);
        server.setExecutor(null);
        server.start();
        System.out.println("Banking demo: http://localhost:" + port + "/");
    }
    private synchronized void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            if (!path.equals("/")) { respond(exchange, 404, "Not found", "text/plain"); return; }
            if (!method.equals("GET") && !method.equals("POST")) { respond(exchange, 405, "Method not allowed", "text/plain"); return; }
            Map<String,String> form = decode(exchange.getRequestURI().getRawQuery());
            if (method.equals("POST")) form.putAll(decode(new String(exchange.getRequestBody().readNBytes(16384), StandardCharsets.UTF_8)));
            String number = form.getOrDefault("account", "1001");
            OperationResult result = null;
            if (method.equals("POST")) {
                String action = form.getOrDefault("action", "");
                switch (action) {
                    case "register" -> {
                        try {
                            number = controller.register(form.get("name"), form.get("email")).getNumber();
                            result = OperationResult.ok("Account registered. Awaiting verification.");
                        } catch (IllegalArgumentException e) { result = OperationResult.fail(e.getMessage()); }
                    }
                    case "profile" -> result = controller.updateProfile(number, form.get("name"), form.get("email"));
                    case "admin" -> result = controller.adminAction(number, form.get("event"));
                    case "deposit", "withdraw", "transfer" -> result = controller.transaction(number, action, form.get("amount"), form.get("destination"));
                    default -> result = OperationResult.fail("Unknown action.");
                }
            }
            ClientAccount client = accounts.find(number);
            if (client == null) { client = accounts.find("1001"); result = OperationResult.fail("Account not found."); }
            respond(exchange, 200, page(client, result, "statement".equals(form.get("view"))), "text/html; charset=utf-8");
        } catch (IllegalArgumentException e) { respond(exchange, 400, "Invalid request", "text/plain"); }
        finally { exchange.close(); }
    }
    private String page(ClientAccount c, OperationResult result, boolean showStatement) {
        StringBuilder options = new StringBuilder();
        for (ClientAccount a : accounts.list()) options.append("<option value=\"").append(esc(a.getNumber())).append("\"")
            .append(a.getNumber().equals(c.getNumber()) ? " selected" : "").append(">").append(esc(a.getNumber()+" — "+a.getName()+" ("+a.getStatus()+")")).append("</option>");
        String notification = result == null ? "Select an operation." : result.message();
        String kind = result == null ? "neutral" : result.success() ? "success" : "error";
        boolean verified = c.getStatus().equals("Verified");
        String disabled = verified ? "" : " disabled";
        String accountField = "<input type=\"hidden\" name=\"account\" value=\""+esc(c.getNumber())+"\">";
        StringBuilder statement = new StringBuilder();
        if (showStatement) {
            statement.append("<section id=\"statement\"><h2>Account statement</h2><ul>");
            if (c.getStatement().isEmpty()) statement.append("<li>No recorded transactions or events.</li>");
            for (String row : c.getStatement()) statement.append("<li>").append(esc(row)).append("</li>");
            statement.append("</ul></section>");
        }
        return """
            <!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Banking System | Testing Demo</title>
            <style>
            *{box-sizing:border-box}body{margin:0;background:#eef2f7;color:#18263b;font:16px system-ui,sans-serif}header{background:#16304e;color:white;padding:24px max(5vw,18px)}header h1{margin:0;font-size:26px}header p{margin:8px 0 0;color:#d2e0ee}main{max-width:1040px;margin:26px auto;padding:0 16px;display:grid;grid-template-columns:1.25fr 1fr;gap:18px;align-items:start}section{background:white;border:1px solid #dce3ed;border-radius:12px;padding:20px;margin-bottom:18px}h2{font-size:19px;margin:0 0 15px}label{display:block;font-weight:600;margin:10px 0 5px}input,select{width:100%%;padding:10px;border:1px solid #b4c3d4;border-radius:6px;font:inherit;background:white}button{padding:10px 14px;border:0;border-radius:6px;background:#174d7e;color:white;font:inherit;cursor:pointer;margin:5px 4px 0 0}button:disabled{background:#e1e6ec;color:#6a7581;cursor:not-allowed}.balance{font-size:34px;font-weight:700;margin:6px 0 18px}.status{display:inline-block;background:#e5eef9;padding:4px 10px;border-radius:6px;font-weight:700}.notification{padding:12px;border-radius:7px;margin:12px 0;background:#eef3f8}.success{background:#dcfce7;color:#166534}.error{background:#fee2e2;color:#991b1b}.note{font-size:13px;color:#52647b}.actions{display:flex;flex-wrap:wrap;gap:3px}a{color:#174d7e}footer{text-align:center;padding:18px;color:#53657a;font-size:13px}@media(max-width:740px){main{grid-template-columns:1fr}}
            </style></head><body><header><h1>Banking System</h1><p>Software testing laboratory • Local demonstration</p></header>
            <main><div><section><h2>Client dashboard</h2><form method="get" action="/"><label for="account-select">Choose demo account</label><select id="account-select" name="account">%s</select><button id="open-account">Open account</button></form>
            <p>Client: <strong id="client-name">%s</strong><br>Account: <strong id="account-number">%s</strong></p><span id="status" class="status">%s</span><p>Available balance</p><div id="balance" class="balance">%s</div>
            <div id="notification" role="status" class="notification %s">%s</div>
            <form method="post" action="/">%s<label for="amount">Amount ($)</label><input id="amount" name="amount" inputmode="decimal" placeholder="e.g. 100.00"><label for="destination">Destination account (transfer only)</label><input id="destination" name="destination" placeholder="e.g. 1002"><div class="actions"><button id="deposit" name="action" value="deposit"%s>Deposit</button><button id="withdraw" name="action" value="withdraw"%s>Withdraw</button><button id="transfer" name="action" value="transfer"%s>Transfer</button></div></form>
            <form method="get" action="/">%s<button id="view-statement" name="view" value="statement">View statement</button></form></section>%s</div>
            <div><section><h2>Register a client</h2><form method="post" action="/">%s<input type="hidden" name="action" value="register"><label for="register-name">Full name</label><input id="register-name" name="name"><label for="register-email">Email</label><input id="register-email" name="email"><button id="register">Register</button></form></section>
            <section><h2>Edit profile</h2><form method="post" action="/">%s<input type="hidden" name="action" value="profile"><label for="profile-name">Full name</label><input id="profile-name" name="name" value="%s"%s><label for="profile-email">Email</label><input id="profile-email" name="email" value="%s"%s><button id="save-profile"%s>Save profile</button></form></section>
            <section><h2>Admin actions (demo)</h2><p class="note">Operate on the currently selected account. No real authentication is implemented.</p><form method="post" action="/">%s<input type="hidden" name="action" value="admin"><label for="event">Lifecycle event</label><select id="event" name="event"><option>Verify</option><option>Violation</option><option>Appeal</option><option>AdminAction</option></select><button id="apply-event">Apply event</button></form></section></div></main><footer>Educational baseline • Data resets when the server restarts</footer></body></html>
            """.formatted(options, esc(c.getName()), esc(c.getNumber()), esc(c.getStatus()), esc(TransactionProcessor.money(c.getAccount().getBalance())), kind, esc(notification), accountField, disabled, disabled, disabled, accountField, statement, accountField, accountField, esc(c.getName()), disabled, esc(c.getEmail()), disabled, disabled, accountField);
    }
    private static Map<String,String> decode(String data) {
        Map<String,String> out = new HashMap<>();
        if (data == null || data.isEmpty()) return out;
        for (String entry : data.split("&")) {
            String[] pair = entry.split("=", 2);
            out.put(URLDecoder.decode(pair[0], StandardCharsets.UTF_8), URLDecoder.decode(pair.length == 2 ? pair[1] : "", StandardCharsets.UTF_8));
        }
        return out;
    }
    private static String esc(String s) { return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;"); }
    private static void respond(HttpExchange e, int status, String body, String type) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        e.getResponseHeaders().set("Content-Type", type);
        e.getResponseHeaders().set("Cache-Control", "no-store");
        e.sendResponseHeaders(status, bytes.length);
        e.getResponseBody().write(bytes);
    }
}
