package banking;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class WhiteBoxTest {
    private static final double OPENING_BALANCE = 100.0;
    @Test
    void rejectsDepositWhenClosed(){
        Account account = new Account(OPENING_BALANCE, "Closed");
        assertFalse(account.deposit(25.0));
        assertEquals(OPENING_BALANCE, account.getBalance());
    }
    @Test
    void rejectZeroDeposit(){
        Account account = new Account(OPENING_BALANCE, "Verified");
        assertFalse(account.deposit(0.0));
        assertEquals(OPENING_BALANCE, account.getBalance());
    }
    @Test
    void acceptPositiveDeposit(){
        Account account = new Account(OPENING_BALANCE, "Verified");
        assertTrue(account.deposit(25.0));
        assertEquals(125.0, account.getBalance());
    }
    @Test
    void rejectWithdrawalWhenClosed(){
        Account account = new Account(OPENING_BALANCE,"Verified");
        account.setStatus("Closed");
        assertFalse(account.withdraw(25.0));
        assertEquals(OPENING_BALANCE, account.getBalance());
    }
    @Test
    void rejectWithdrawalWhenSuspended(){
        Account account= new Account(OPENING_BALANCE,"Suspended");
        assertFalse(account.withdraw(25.0));
        assertEquals(OPENING_BALANCE,account.getBalance());
    }
    @Test
    void rejectWithdrawalAboveBalance(){
        Account account = new Account(OPENING_BALANCE,"Verified");
        assertFalse(account.withdraw(101.0));
        assertEquals(OPENING_BALANCE,account.getBalance());
    }
    @Test
    void acceptWithdrawalOfExactBalance(){
        Account account=new Account(OPENING_BALANCE, "Verified");
        assertTrue(account.withdraw(OPENING_BALANCE));
        assertEquals(0.0, account.getBalance());
    }
    @Test
    void rejectNegativeDeposit(){
        Account account =new Account(OPENING_BALANCE,"Verified");
        assertFalse(account.deposit(-25.0));
        assertEquals(OPENING_BALANCE,account.getBalance());
    }
}
