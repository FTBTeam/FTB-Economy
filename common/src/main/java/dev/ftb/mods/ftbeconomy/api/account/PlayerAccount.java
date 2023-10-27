package dev.ftb.mods.ftbeconomy.api.account;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;

import java.math.BigInteger;
import java.util.UUID;

/**
 * Represents a player's bank account in FTB Economy, tracking their funds.
 */
public interface PlayerAccount extends Account {
    /**
     * Get the savings account balance for the given player ID. The savings account can hold an
     * arbitrarily large amount of funds, but cannot be used for general shopping transactions. Players
     * must manually transfer funds between their main and savings balance.
     *
     * @return the account's savings balance, in FTBCoin
     */
    BigInteger getSavingsBalance();

    /**
     * Try to transfer the given currency from the main account to the savings account. This will if there are
     * insufficient funds in the main account.
     *
     * @param amount the amount to transfer
     * @return true if the transfer was successful
     * @throws IllegalArgumentException if the amount provided is negative
     */
    boolean transferMainToSavings(long amount);

    /**
     * Try to transfer the given currency from the savings account to the main account. This will if there are
     * insufficient funds in the savings account, or if the main account would overflow as a result of the
     * transfer.
     *
     * @param amount the amount to transfer
     * @return true if the transfer was successful
     * @throws IllegalArgumentException if the amount provided is negative
     */
    boolean transferSavingsToMain(long amount);

    static PlayerAccount forPlayer(UUID playerId) {
        return FTBEconomyAPI.api().getAccountManager().getOrCreatePlayerAccount(playerId);
    }
}
