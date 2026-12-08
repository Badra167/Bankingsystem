# Baseline requirements and assumptions

## From the assignment

- Deposit rejects nonpositive amounts and Closed accounts in the supplied code.
- Withdraw rejects Closed or Suspended accounts and overdrafts in the supplied code.
- The written lifecycle transitions are Verify -> Verified, Violation -> Suspended, AdminAction -> Closed, and Appeal from Suspended -> Verified (page 3).
- The state table on page 8 describes Suspended and Closed as view-only.
- The GUI displays name, account number, balance, account status, operation buttons and success/failure messages.
- Credit score checking is reserved for TDD; its exact behavior is unspecified.

## Decisions for this teaching implementation (confirm with the instructor)

- New accounts are Unverified and cannot transact until verified.
- Verify: Unverified -> Verified; Violation: Verified -> Suspended; Appeal: Suspended -> Verified; AdminAction: Verified or Suspended -> Closed. The two closure origins reconcile inconsistent figures on pages 2–3; Closed is terminal.
- Only Verified clients may edit profiles or use transaction buttons. Everyone can view their statement. Registration requires a nonblank name and basic email format.
- The transaction layer rejects nonpositive and nonfinite values. Transfers require distinct existing Verified source and target accounts and sufficient source balance. No transfer cap is implemented because the assignment does not give a value.
- The transaction layer intentionally delegates Suspended deposits to the original Account, despite the view-only requirement. The UI disables the corresponding button.
- Demo accounts, initial balances, account identifiers, messages and UI layout are invented fixtures for the project.
- A real login, authorization and database are outside this local teaching baseline.

## Baseline discrepancies to investigate

- Account.withdraw accepts zero and negative amounts for Verified accounts; a negative withdrawal increases the balance.
- Account.deposit accepts a positive amount for a Suspended account.
- Account.setStatus has no state validation; the service enforces transitions separately.
- Account does not validate initial balance/status or nonfinite inputs. Monetary arithmetic uses double.

Do not assume these are the only possible defects. Record observed results separately from expected results, then use a separate fixed version if the instructor wants remediation. The original Account class should be preserved for reproducible mutation testing.
