package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.account.Account;
import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class AccountTest {

    @BeforeAll
    public static void setupAll() {
        Common.basicInit();
    }

    @Test
    @DisplayName("Test Account creation and simple transactions")
    void testCreation() {
        FTBEconomyAPI.API api = FTBEconomyAPI.api();

        assertNotNull(api.getAccountManager());

        Account account1 = api.getAccountManager().getOrCreatePlayerAccount(Common.PLAYER1_ID);
        assertEquals(0L, account1.getBalance());

        assertThrows(IllegalArgumentException.class, () -> account1.depositFunds(-20L));
        assertThrows(IllegalArgumentException.class, () -> account1.withdrawFunds(-20L));

        assertTrue(account1.depositFunds(100L));
        assertEquals(100L, account1.getBalance());

        assertFalse(account1.withdrawFunds(150L));
        assertEquals(100L, account1.getBalance());

        assertFalse(account1.depositFunds(Long.MAX_VALUE - 20));
        assertEquals(100L, account1.getBalance());

        clearAndVerify(account1);
    }

    @Test
    @DisplayName("Test Account transfers")
    void testTransfers() {
        FTBEconomyAPI.API api = FTBEconomyAPI.api();

        assertNotNull(api.getAccountManager());

        Account account1 = api.getAccountManager().getOrCreatePlayerAccount(Common.PLAYER1_ID);
        Account account2 = api.getAccountManager().getOrCreatePlayerAccount(Common.PLAYER2_ID);
        Account account3 = api.getAccountManager().getOrCreatePlayerAccount(Common.PLAYER3_ID);
        assertEquals(0L, account1.getBalance());
        assertEquals(0L, account2.getBalance());
        assertEquals(0L, account3.getBalance());

        assertFalse(account1.transferFunds(account2, 1000L));
        assertEquals(0L, account1.getBalance());

        account1.depositFunds(10000L);
        assertEquals(10000L, account1.getBalance());

        assertTrue(account1.transferFunds(account2, 1000L));
        assertEquals(9000L, account1.getBalance());
        assertEquals(1000L, account2.getBalance());

        account2.transferFunds(account3, 50L);
        account2.transferFunds(account1, 75L);
        assertEquals(9075L, account1.getBalance());
        assertEquals(875L, account2.getBalance());
        assertEquals(50L, account3.getBalance());

        clearAndVerify(account1, account2, account3);
    }

    @Test
    @DisplayName("Test Savings Accounts")
    void testSavings() {
        FTBEconomyAPI.API api = FTBEconomyAPI.api();

        assertNotNull(api.getAccountManager());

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

    private void clearAndVerify(Account... accounts) {
        Arrays.stream(accounts).forEach(account -> {
            assertTrue(account.withdrawFunds(account.getBalance()));
            assertEquals(0L, account.getBalance());
        });
    }
}
