package dev.ftb.mods.ftbeconomy.api.account;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/**
 * Allows creation, retrieval, and deletion of accounts.
 */
public interface AccountManager {
    /**
     * Get the account for the given player, creating it with a zero balance if it does not exist yet. If
     * the account does not yet exist, it will be auto-created with a short name of "?", which can be changed later
     * once the player's name is known.
     *
     * @param playerId the player to get the account for
     * @return the player's account
     * @throws IllegalArgumentException if the player with the given ID has never logged in to this server
     */
    PlayerAccount getOrCreatePlayerAccount(UUID playerId);

    /**
     * Get the account for the given game profile, creating it with a zero balance if it does not exist yet. If
     * the account does not yet exist, it will be auto-created with a short name that is the player's name.
     *
     * @param profile the game profile to get the account for
     * @return the player's account
     * @throws IllegalArgumentException if the player with the given ID has never logged in to this server
     */
    PlayerAccount getOrCreatePlayerAccount(GameProfile profile);

    /**
     * Get the account for the given player, creating it with a zero balance if it does not exist yet. If
     * the account does not yet exist, it will be auto-created with a short name that is the player's name.
     *
     * @param player the player to get the account for
     * @return the player's account
     */
    default PlayerAccount getOrCreatePlayerAccount(ServerPlayer player) {
        return getOrCreatePlayerAccount(player.getGameProfile());
    }

    /**
     * Get an unmodifiable view of all known player accounts on the server.
     *
     * @return all player accounts
     */
    Collection<? extends PlayerAccount> allPlayerAccounts();

    /**
     * Get the server account for the given ID, if it exists.
     *
     * @param accountId the account ID to check for
     * @return the account, or {@code Optional.empty()} if no such account exists
     */
    Optional<ServerAccount> getServerAccount(UUID accountId);

    /**
     * Create a new server account, with a zero balance. The account's ID will be randomly assigned and can be
     * retrieved via {@link Account#getAccountId()}.
     *
     * @param shortName the short display name for the account
     * @return the new account
     * @throws IllegalArgumentException if a server account with the given short name already exists
     */
    ServerAccount createServerAccount(String shortName);

    /**
     * Delete the server account with the given ID, if one exists.
     *
     * @param accountId the account ID to delete
     * @return true if the account was deleted, false if the account did not exist
     */
    boolean deleteServerAccount(UUID accountId);

    /**
     * Get an unmodifiable view of all known server accounts on the server.
     *
     * @return all server accounts
     */
    Collection<ServerAccount> allServerAccounts();
}
