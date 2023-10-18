package dev.ftb.mods.ftbeconomy.api.account;

import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.UUID;

/**
 * Represents a one-use fund; used for transferring currency.
 */
public interface Funds {
    /**
     * Get the amount of FTB Coin in these funds
     *
     * @return the fund amount
     */
    long getValue();

    /**
     * Get the ID of the account these funds came from, if possible. Not all funds are necessarily traceable in this
     * way.
     *
     * @return the ID of the originating account, if known
     */
    Optional<UUID> getOriginatingAccount();

    /**
     * Have these funds already been used? Funds may only be used once.
     *
     * @return true if they have been used already
     */
    boolean hasBeenUsed();

    /**
     * Mark these funds as having been used
     */
    void markUsed();

    /**
     * Create a currency note from these funds and mark them as used.
     *
     * @return the itemstack for the currency note
     * @throws IllegalStateException if these funds have already been used
     */
    ItemStack makePayable() throws IllegalStateException;

    /**
     * Create a currency note from these funds and mark them as used. The created note may only be paid into the
     * named player account.
     *
     * @param playerId the UUID of the player that the currency note is for
     * @return the itemstack for the currency note
     * @throws IllegalStateException if these funds have already been used
     */
    ItemStack makePayableToPlayer(UUID playerId) throws IllegalStateException;
}
