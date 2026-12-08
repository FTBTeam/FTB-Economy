package dev.ftb.mods.ftbeconomy.api.account;

/**
 * Represents a server account; special accounts which server admins can create, not tied to a specific player.
 */
public interface ServerAccount extends Account {
    /**
     * Check if this account is infinitely-funded. Such accounts always have a balance of {@code Long.MAX_VALUE},
     * withdrawals always succeed, and deposits are effectively a no-op.
     *
     * @return true if the account is infinite, false if not
     */
    boolean isInfinitelyFunded();

    /**
     * Set the infinitely-funded status of this account.  See {@link #isInfinitelyFunded()} for more information.
     *
     * @param infinite whether this account should be infinitely-funded
     * @return the account object
     */
    ServerAccount setInfinitelyFunded(boolean infinite);
}
