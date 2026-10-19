package dev.ftb.mods.ftbeconomy.api.shop;

import com.mojang.serialization.Codec;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.VisibleForTesting;

import java.util.*;

public interface Shop {
    /**
     * Get the unique ID of this shop's owner. This will be a player UUID if this shop is a player shop (i.e.
     * {@link #isServerShop()} returns false), or a unique randomly-assigned UUID if this is a server shop.
     *
     * @return the shop's owner ID
     */
    UUID getOwnerId();

    /**
     * Get this shop's display name; for player shops, this is the player's display name, and for server shops, it
     * is a custom name which is set when the shop is created, and can be changed later.
     *
     * @return the shop's display name
     */
    Component getDisplayName();

    boolean isServerShop();

    /**
     * Get an unmodifiable view of all the offers currently added to this shop.
     *
     * @return the complete offer list
     */
    Collection<? extends TradeOffer> allOffers();

    /**
     * Retrieve a specific offer by its unique ID.
     *
     * @param offerId the offer ID
     * @return the offer, or {@code Optional.empty()} if no such offer exists
     */
    Optional<? extends TradeOffer> getOfferById(long offerId);

    /**
     * Get all the offers in this shop which currently offer the given trade resource.
     *
     * @param resource the trade resource to check for
     * @return an unmodifiable collection of all relevant offers
     */
    Set<TradeOffer> getTradesOffering(TradeResource resource);

    /**
     * Get all the offers in this shop which currently ask for the given trade resource.
     *
     * @param resource the trade resource to check for
     * @return an unmodifiable collection of all relevant offers
     */
    Collection<TradeOffer> getTradesAsking(TradeResource resource);

    /**
     * Withdraw the given offer. Assuming the offer exists, any resources in stock which are offered by this offer
     * <em>only</em> may be moved from stock to payment-received for retrieval by the player.
     *
     * @param offer the remove to withdraw
     * @param ejectUnusedStock if true, any resources in the stock which are used only by this offer are moved
     *                        from stock to payment-received
     * @return true if the offer existed, false otherwise
     */
    boolean withdrawOffer(TradeOffer offer, boolean ejectUnusedStock);

    /**
     * Add a new trade offer to this shop. Adding the offer will fail if the shop has too many offers already (based
     * on server configuration), or if an identical offer already exists.
     *
     * @param offering                 the resources being offered
     * @param asking                   the resources being asked for in return
     * @param infiniteOfferedResources if true, this offer is considered to have infinite resources in the shop stock;
     *                                 only valid when added to server shops
     * @return the new offer, or {@code Optional.empty()} if the offer could not be added
     * @throws IllegalStateException if an infinite resources offer is added to a player shop
     */
    Optional<TradeOffer> addOffer(TradeResourceBundle offering, TradeResourceBundle asking, boolean infiniteOfferedResources);

    /**
     * Update an existing offer with new trade bundle information. The offer ID in the supplied offer must match an
     * existing offer ID, and is not changed by this method.
     *
     * @param offer the new offer object
     * @return true if the offer existed and was updated, false otherwise
     */
    boolean updateOffer(TradeOffer offer);

    /**
     * Get the shop's stock. This is the collection of resources that are either being sold or to be used as payment;
     * filled by the Stock Manager block for player and server shops, and automatically (via restock rules) for server
     * shops.
     *
     * @return the shop's stock
     */
    ResourceStore getStock();

    /**
     * Get the shop's payment received store. This stores resources that are paid to the player when they sell a
     * resource. Resources which can be converted to items or fluids can be extracted from here by the Receiving Station;
     * other resource types will need a custom block or item to extract them.
     *
     * @return the shop's stock
     */
    ResourceStore getPaymentReceivedStore();

    /**
     * Resources which a player has just interactively bought are placed in here. They will be automatically transferred
     * to the player as soon as possible; resources which the player can't accept (e.g. full inventory, player goes
     * offline) will stay in here until they can be accepted.
     *
     * @return the player's pending incoming resources
     */
    ResourceStore getPlayerPendingStore();

    /**
     * Stores resources temporarily reserved for another player who has added offers from this shop to their shopping
     * basket. These resources will either be transferred to that player's pending store, or returned to this shop's
     * stock, depending on the outcome of the transaction.
     *
     * @param playerId the other player, who is currently browsing this shop
     * @return the reserved store for the given player
     */
    ResourceStore getReservedStore(UUID playerId);

    /**
     * Get an immutable view of the current player-reserved stores, keyed by player UUID.
     * @return the current player-reserved stores
     */
    Map<UUID,ResourceStore> getReservedStore();

    /**
     * Eject any unused (i.e. not offered in any trades) resources from stock, and put them in the payment-received
     * store. This allows players to reclaim any stock that they no longer wish to trade.
     *
     * @return true if any resources were moved, false otherwise
     */
    boolean ejectUnusedStock();

    /**
     * Convenience method to get the shop for the given player
     * @param player the player
     * @return the player's shop
     * @throws NoSuchElementException if the player's shop is missing
     */
    @NotNull
    static Shop forPlayer(ServerPlayer player) {
        return forPlayer(player.getUUID());
    }

    /**
     * Convenience method to get the shop for the given player ID; the player may be offline
     *
     * @param playerId the player ID
     * @return the player's shop
     * @throws NoSuchElementException if the player's shop is missing
     */
    @NotNull
    static PlayerShop forPlayer(UUID playerId) {
        return FTBEconomyAPI.api().getPlayerShop(playerId);
    }

    /**
     * Do a full reset of this shop's contents and trade offers. Intended for setting up a predictable test environment.
     */
    @VisibleForTesting
    void clearAll();

    /**
     * Add the given player as an observer for the given resource store type in this shop. Any changes to this
     * resource store will cause a synchronization packet to be sent to that player's client. This should be called when
     * the player opens a GUI which needs to display levels for the given resource store.
     *
     * @param player the player
     * @param type the resource store to observe
     */
    void addObservingPlayer(ServerPlayer player, StoreType type);

    /**
     * Remove the given player as a resource store observer; see {@link #addObservingPlayer(ServerPlayer, StoreType)}.
     * This should be called when the player closes a GUI which was displaying levels for the given resource store.
     *
     * @param player the player
     * @param type the resource store to stop observing
     */
    void removeObservingPlayer(ServerPlayer player, StoreType type);

    enum StoreType implements StringRepresentable {
        /**
         * Used for temporary resource stores
         */
        ADHOC("adhoc"),
        STOCK("stock"),
        PAYMENT_RECEIVED("payment_received"),
        PLAYER_PENDING("player_pending"),
        RESERVED("reserved");

        public static final Codec<StoreType> CODEC = StringRepresentable.fromEnum(StoreType::values);

        private final String id;

        StoreType(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }
}
