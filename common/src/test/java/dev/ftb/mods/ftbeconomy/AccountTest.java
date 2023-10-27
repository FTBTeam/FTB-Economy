package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.account.Account;
import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class AccountTest {
    private static FTBEconomyAPI.API api;

    @BeforeAll
    public static void setupAll() {
        api = Common.basicInit();
    }

    @BeforeEach
    public void setupTest() {
        Common.setupTestEnvironment();
    }

    @Test
    @DisplayName("Test Account creation and simple transactions")
    void testCreation() {
        assertNotNull(api.getAccountManager());

        Account p1Account = PlayerAccount.forPlayer(Common.PLAYER1_ID);
        assertEquals(0L, p1Account.getBalance());

        assertThrows(IllegalArgumentException.class, () -> p1Account.depositFunds(-20L));
        assertThrows(IllegalArgumentException.class, () -> p1Account.withdrawFunds(-20L));

        assertTrue(p1Account.depositFunds(100L));
        assertEquals(100L, p1Account.getBalance());

        assertFalse(p1Account.withdrawFunds(150L));
        assertEquals(100L, p1Account.getBalance());

        assertFalse(p1Account.depositFunds(Long.MAX_VALUE - 20));
        assertEquals(100L, p1Account.getBalance());
    }

    @Test
    @DisplayName("Test Account transfers")
    void testTransfers() {
        Account account1 = PlayerAccount.forPlayer(Common.PLAYER1_ID);
        Account account2 = PlayerAccount.forPlayer(Common.PLAYER2_ID);
        Account account3 = PlayerAccount.forPlayer(Common.PLAYER3_ID);
        assertEquals(0L, account1.getBalance());
        assertEquals(20_000L, account2.getBalance());
        assertEquals(300L, account3.getBalance());

        assertFalse(account1.transferFunds(account2, 1000L));
        assertEquals(0L, account1.getBalance());

        account1.depositFunds(10000L);
        assertEquals(10000L, account1.getBalance());

        assertTrue(account1.transferFunds(account2, 1000L));
        assertEquals(9_000L, account1.getBalance());
        assertEquals(21_000L, account2.getBalance());

        account2.transferFunds(account3, 50L);
        account2.transferFunds(account1, 75L);
        assertEquals(9_075L, account1.getBalance());
        assertEquals(20_875L, account2.getBalance());
        assertEquals(350L, account3.getBalance());
    }

    @Test
    @DisplayName("Test Savings Accounts")
    void testSavings() {
        PlayerAccount account1 = api.getAccountManager().getOrCreatePlayerAccount(Common.PLAYER1_ID);
        assertEquals(0L, account1.getBalance());

        account1.depositFunds(1000L);
        assertEquals(1000L, account1.getBalance());

        assertTrue(account1.transferMainToSavings(500L));
        assertEquals(500L, account1.getBalance());
        assertEquals(BigInteger.valueOf(500L), account1.getSavingsBalance());
        assertTrue(account1.withdrawFunds(500L));
        assertEquals(0L, account1.getBalance());

        assertTrue(account1.transferSavingsToMain(500L));
        assertTrue(account1.withdrawFunds(500L));
        assertEquals(0L, account1.getBalance());
        assertEquals(BigInteger.ZERO, account1.getSavingsBalance());

        int iterations = 20;
        for (int i = 0; i < iterations; i++) {
            assertTrue(account1.depositFunds(Long.MAX_VALUE - 10L));
            assertTrue(account1.transferMainToSavings(Long.MAX_VALUE - 10L));
            assertEquals(0L, account1.getBalance());
        }
        BigInteger savings = account1.getSavingsBalance();
        assertEquals(savings.divide(BigInteger.valueOf(iterations)), BigInteger.valueOf(Long.MAX_VALUE - 10L));
    }
}
