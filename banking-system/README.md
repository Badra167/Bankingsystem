# Banking System — Software Testing Term Project

A runnable Java teaching baseline for the Fall 2026 assignment, **Designing and Executing Tests for a Banking System**. `Account.java` reproduces the behavior of the provided Java sample (pages 4–5). All other classes and the GUI are newly written scaffolding, not instructor-supplied code.

## Run (JDK 17 or newer)

Open the extracted folder in VS Code, then open its terminal.

Windows PowerShell:

```powershell
.\run.bat
```

Linux/macOS:

```sh
sh run.sh
```

Open http://localhost:8080 in a browser. Keep the terminal running; Ctrl+C stops the application. If port 8080 is occupied, use `run.bat 8081` (PowerShell: ` .\run.bat 8081`) or `sh run.sh 8081` and open http://localhost:8081. No Maven or database is needed to run the GUI.

## Seed accounts

| Number | Name | Status | Opening balance |
|---|---|---|---:|
| 1001 | John Doe | Verified | 1000 |
| 1002 | Jane Smith | Verified | 500 |
| 1003 | Sam Ali | Suspended | 200 |
| 1004 | Alex Noor | Closed | 0 |

Registration creates an Unverified account with balance zero. Select an account from the dropdown. Admin actions apply to the selected account. Data resets on restart. Account selection is a demo substitute for login, not authentication. The server listens only on localhost.

## Source files

- `Account.java`: original deposit/withdraw code under test. Do not fix before recording baseline results.
- `ClientAccount.java`: client name, email, number, status and statement history.
- `AccountService.java`: registration, profile edits, account lookup and state transitions.
- `TransactionProcessor.java`: transaction operations and input validation, transfer orchestration.
- `ClientController.java`: parses GUI transaction input and calls services.
- `OperationResult.java`: success flag and response message.
- `BankingApplication.java`: local HTTP server and HTML/CSS GUI, including stable element IDs for UI testing.

The flow is GUI -> ClientController -> TransactionProcessor/AccountService -> Account.

## Requirements assumptions and known limitations

Read `docs/BASELINE_REQUIREMENTS.md` before writing tests. The original withdrawal bug and suspended-deposit discrepancy are retained; higher layers reject nonpositive and nonfinite inputs and the GUI disables transaction buttons for non-Verified accounts. Direct unit tests on Account are essential. The TDD credit score feature is intentionally absent, so the assigned member can implement it test-first. No test suite, mutants, or completed test deliverables are supplied. This is not production banking software: no authentication, persistent storage, real payments, or robust financial arithmetic (the original class uses double).

## Add JUnit tests and coverage

Install Maven separately to use the test workflow. Place Java test classes under `src/test/java/banking/` with `package banking;`. `pom.xml` configures JUnit Jupiter and JaCoCo.

```sh
mvn test
mvn verify
```

When tests exist and the build succeeds, the coverage report is at `target/site/jacoco/index.html`. Add Selenium/Mockito test dependencies if your team chooses these optional tools. Keep intentional mutants isolated from the main source tree.

## Suggested team ownership

1. Black-box / original JUnit tests: `src/test/java/banking/BlackBoxTest.java`, `MutationBaseTest.java`.
2. White-box / mutation: `WhiteBoxTest.java`, `mutants/`, coverage report.
3. UI / integration: `UiTest.java`, `IntegrationTest.java`, screenshots.
4. State-based: `StateTransitionTest.java`, state matrix.
5. TDD: create `CreditScoreTest.java` before implementing `CreditScoreService.java`.

Preserve the original baseline in Git, create separate branches, and record actual test results. Use the passing original-program suite for mutation scoring; keep known-defect tests separate from that suite.
