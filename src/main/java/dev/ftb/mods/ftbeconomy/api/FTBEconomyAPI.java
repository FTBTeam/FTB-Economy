package dev.ftb.mods.ftbeconomy.api;

import dev.ftb.mods.ftbeconomy.api.account.AccountManager;
import dev.ftb.mods.ftbeconomy.api.client.FTBEconomyClientAPI;
import dev.ftb.mods.ftbeconomy.api.resource.*;
import dev.ftb.mods.ftbeconomy.api.shop.*;
import net.minecraft.commands.Commands;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.Collection;
import java.util.Objects;
import java.util.UUID;

public class FTBEconomyAPI {
    public static final String MOD_ID = "ftbeconomy";
    public static final String MOD_NAME = "FTB Economy";

    @Nullable
    private static API instance;
    @Nullable
    private static FTBEconomyClientAPI clientInstance;

    /**
     * Retrieve the public API instance.
     *
     * @return the API handler
     * @throws NullPointerException if called before initialized
     */
    @NotNull
    public static FTBEconomyAPI.API api() {
        return Objects.requireNonNull(instance, "API not initialized?");
    }

    /**
     * Retrieve the public client API instance.
     *
     * @return the client API handler
     * @throws NullPointerException if called before initialized
     */
    public static FTBEconomyClientAPI clientApi() {
        return Objects.requireNonNull(clientInstance, "client API not initialized?");
    }

    /**
     * Convenience method to get a resource location in the FTB Economy namespace
     *
     * @param path the resource location path component
     * @return a new resource location
     */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    /**
     * Do not call this method yourself!
     * @param instance the API instance
     */
    @ApiStatus.Internal
    public static void _init(API instance) {
        if (FTBEconomyAPI.instance != null || !instance.getClass().getPackageName().equals("dev.ftb.mods.ftbeconomy")) {
            throw new IllegalStateException("don't do this");
        }
        FTBEconomyAPI.instance = instance;
    }

    /**
     * Do not call this method yourself!
     * @param instance the API instance
     */
    @ApiStatus.Internal
    public static void _initClient(FTBEconomyClientAPI instance) {
        if (FTBEconomyAPI.clientInstance != null || !instance.getClass().getPackageName().equals("dev.ftb.mods.ftbeconomy.client")) {
            throw new IllegalStateException("don't do this");
        }
        FTBEconomyAPI.clientInstance = instance;
    }

    /**
     * Is this player allowed to make changes to server shops, including adding/removing trade offers and restock
     * rules, and changing the shop for a shop block, entity etc.
     *
     * @param player the player
     * @return true if the player has permission
     * @implNote for now the player must have game master permission or better and be in creative mode, but more
     * sophisticated checks may be added in the future, e.g. FTB Ranks support.
     */
    public static boolean playerHasShopAdminRights(Player player) {
        return player.hasPermissions(Commands.LEVEL_GAMEMASTERS) && player.isCreative();
    }

    /**
     * Top-level FTB Economy API. Retrieve an instance of this via {@link FTBEconomyAPI#api()}
     */
    public interface API {
        /**
         * Get the account manager.
         *
         * @return the account manager
         */
        AccountManager getAccountManager();

        /**
         * Get the shop manager.
         *
         * @return the shop manager
         */
        ShopManager getShopManager();

        /**
         * Get the manager object for creating instances of resource sources and sinks; objects which can provide
         * or accept resources.
         * <p>
         * Note that there are static helper methods in {@link ResourceSource} and {@link ResourceSink}
         * which may be more convenient to use.
         *
         * @return the sources-and-sinks manager
         */
        SourcesAndSinks sourcesAndSinks();

        /**
         * Convenience method to get the main account balance for the given player ID. This is limited to
         * {@code Long.MAX_VALUE} FTBCoins.
         *
         * @param player the player
         * @return their account balance, in FTBCoin
         */
        default long getBalance(ServerPlayer player) {
            return getAccountManager().getOrCreatePlayerAccount(player).getBalance();
        }

        /**
         * Convenience method to get the savings account balance for the given player ID. The savings account can hold
         * an arbitrarily large amount of funds, but cannot be used for general shopping transactions. Players must
         * manually transfer funds between their main and savings account.
         *
         * @param playerId the player ID
         * @return their savings balance, in FTBCoin
         * @throws IllegalArgumentException if the player with the given ID has never logged in to this server
         */
        default BigInteger getSavingsBalance(UUID playerId) {
            return getAccountManager().getOrCreatePlayerAccount(playerId).getSavingsBalance();
        }

        /**
         * Convenience method to get or create the shop for the given player ID (who may be offline).
         *
         * @param playerId    the player ID
         * @param playerName  the player's printable name
         * @return the player's shop
         * @apiNote this is primarily intended for creating a player's shop when they first connect to this server; in
         * most cases, you should use {@link #getPlayerShop(Player)}.
         */
        PlayerShop getOrCreatePlayerShop(UUID playerId, String playerName);

        /**
         * Convenience method to get the shop for the given player ID (who may be offline).
         *
         * @param playerId    the player ID
         * @return the player's shop
         * @throws java.util.NoSuchElementException if the player's shop is missing
         */
        PlayerShop getPlayerShop(UUID playerId);

        default PlayerShop getPlayerShop(Player player) {
            return getPlayerShop(player.getUUID());
        }

        /**
         * Create a new trade resource bundle from the given shipments. Any duplicate shipments in the list will be
         * coalesced into one shipment.
         *
         * @param shipments the shipments
         * @return a new trade resource bundle containing the shipments
         * @apiNote see also {@link TradeResourceBundle#of(Shipment...)} and {@link TradeResourceBundle#of(Collection)}
         * @throws IllegalArgumentException if the shipments collection is empty
         */
        TradeResourceBundle makeBundle(Collection<Shipment> shipments);

        /**
         * Get the purchasing agent for the given server player. The purchasing agent is responsible for storing a
         * shopping basket for the player, and handling the exchange of resources when a purchase is made.
         *
         * @param player the player
         * @return the player's purchasing agent
         */
        @NotNull
        default PurchasingAgent getPurchasingAgent(ServerPlayer player) {
            return getPurchasingAgent(player.getUUID());
        }

        /**
         * See {@link #getPurchasingAgent(ServerPlayer)}. This variant can be used when the player is offline.
         *
         * @param playerId the player's UUID
         * @return the player's purchasing agent
         */
        @NotNull
        PurchasingAgent getPurchasingAgent(UUID playerId);

        /**
         * See {@link TradeResources#item(ItemStack)}
         */
        TradeResource makeItemResource(ItemStack stack);

        /**
         * See {@link TradeResources#fluid(FluidStack)}
         */
        TradeResource makeFluidResource(FluidStack stack);

        /**
         * See {@link TradeResources#ftbCoin()}
         */
        TradeResource ftbCoinResource();

        /**
         * See {@link TradeResources#playerXP()}
         */
        TradeResource playerXPResource();

        /**
         * Create a trade based on the provided offer builder's settings. See also
         * {@link TradeOffer#create(Shop, TradeResourceBundle, TradeResourceBundle)} and
         * {@link TradeOffer#builder(Shop, TradeResourceBundle, TradeResourceBundle)}.
         *
         * @param builder the offer builder
         * @return a new trader offer object
         */
        TradeOffer makeTradeOffer(TradeOffer.Builder builder);

        /**
         * See {@link TradeResources#forgeEnergy()}
         */
        TradeResource forgeEnergy();

        ResourceStore createAdhocStore();

        ResourceStore createAdhocStore(Collection<Shipment> shipments);
    }
}
