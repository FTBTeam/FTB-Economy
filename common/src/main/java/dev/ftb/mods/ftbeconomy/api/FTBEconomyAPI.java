package dev.ftb.mods.ftbeconomy.api;

import dev.ftb.mods.ftbeconomy.api.account.AccountManager;
import dev.ftb.mods.ftbeconomy.api.resource.*;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.ShopManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;
import java.util.Collection;
import java.util.Objects;
import java.util.UUID;

public class FTBEconomyAPI {
    public static final String MOD_ID = "ftbeconomy";
    public static final String MOD_NAME = "FTB Economy";

    private static API instance;

    /**
     * Retrieve the public API instance.
     *
     * @return the API handler
     * @throws NullPointerException if called before initialised
     */
    @NotNull
    public static FTBEconomyAPI.API api() {
        return Objects.requireNonNull(instance);
    }

    /**
     * Convenience method to get a resource location in the FTB Teams namespace
     *
     * @param path the resource location path component
     * @return a new resource location
     */
    public static ResourceLocation rl(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    /**
     * Do not call this method yourself!
     * @param instance the API instance
     */
    @ApiStatus.Internal
    public static void _init(API instance) {
        if (FTBEconomyAPI.instance != null) {
            throw new IllegalStateException("can't init more than once!");
        }
        FTBEconomyAPI.instance = instance;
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
         * Get the trade resource type registry, which is used for registering resource types and their associated
         * serializers.
         *
         * @return the trade resource type registry
         */
        TradeResourceTypeRegistry getTradeResourceTypeRegistry();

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
         * Convenience method to get the shop for the given player.
         *
         * @param player the player
         * @return the player's shop
         */
        @NotNull
        default Shop getOrCreatePlayerShop(Player player) {
            return getOrCreatePlayerShop(player.getUUID());
        }

        /**
         * Convenience method to get the shop for the given player ID (who may be offline).
         *
         * @param playerId the player ID
         * @return the player's shop
         */
        @NotNull
        Shop getOrCreatePlayerShop(UUID playerId);

        /**
         * Create a new trade resource bundle from the given shipments.
         *
         * @param shipments the shipments
         * @return a new trade resource bundle containing the shipments
         */
        TradeResourceBundle makeBundle(Collection<Shipment<? extends TradeResourceKey<?>>> shipments);

        @NotNull
        default PurchasingAgent getPurchasingAgent(ServerPlayer player) {
            return getPurchasingAgent(player.getUUID());
        }

        @NotNull
        PurchasingAgent getPurchasingAgent(UUID playerId);

        /**
         * Create a resource key usable for keying item resources in {@link dev.ftb.mods.ftbeconomy.api.shop.ResourceStore}
         * and related objects. The item and possible NBT of the supplied item stack are used to make the key unique.
         * The number of items in the stack is irrelevant, and ignored.
         *
         * @param stack the item stack to use in the key
         * @return a resource key usable to key item resources
         */
        TradeResourceKey<?> makeItemResourceKey(ItemStack stack);
    }
}
