package dev.ftb.mods.ftbeconomy.api.account;

import java.util.UUID;

/**
 * Represent an account which can store funds.
 */
public interface Account {
    /**
     * Get the unique ID for this account.
     *
     * @return the account ID
     */
    UUID getAccountId();

    /**
     * Get the short "friendly" account name for display purposes.
     *
     * @return the short account name
     */
    String getAccountName();

    /**
     * Get the main account balance. This is limited to {@code Long.MAX_VALUE} FTBCoins.
     *
     * @return their account balance, in FTBCoin
     */
    long getBalance();

    /**
     * Try to deposit the given amount of FTBCoin to the account.
     *
     * @param amount the amount to deposit, must be a positive value
     * @return true if the funds were deposited, false if the account would overflow as a result of the deposit
     */
    boolean depositFunds(long amount);

    /**
     * Try to deposit the given amount of FTBCoin to the account.
     *
     * @param funds the funds to deposit; the {@link Funds} object will not be usable again if the deposit succeeded
     * @return true if the funds were deposited, false if the account would overflow as a result of the deposit
     */
    default boolean depositFunds(Funds funds) {
        if (depositFunds(funds.getValue())) {
            funds.markUsed();
            return true;
        }
        return false;
    }

    /**
     * Try to withdraw the given amount of FTBCoin from the account.
     *
     * @param amount the amount to take, must be a positive value
     * @return true if the funds were successfully withdraw, false otherwise
     */
    boolean withdrawFunds(long amount);

    /**
     * Transfer the given amount of FTBCoin to the recipient's account. This account must have sufficient
     * funds, and the recipient account must not overflow as a result of this transfer.
     *
     * @param recipient the recipient
     * @param amount the amount to transfer, must be a positive value
     * @return true if the funds could be transferred
     */
    boolean transferFunds(Account recipient, long amount);

    default long getAvailableSpace() {
        return Long.MAX_VALUE - getBalance();
    }

    /**
     * Check if this account has space to deposit the given amount of currency without overflowing.
     *
     * @param amount the amount which would be deposited
     * @return true if the account has space, false otherwise
     */
    default boolean hasSpaceFor(long amount) {
        return getAvailableSpace() >= amount;
    }
}
