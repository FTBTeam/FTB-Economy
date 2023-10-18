package dev.ftb.mods.ftbeconomy.api.resource;

import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Responsible for moving resources from a shop's player-pending area (see {@link Shop#getPlayerPendingStore()}) to
 * the player, and for taking resources from a player when they make a purchase. An instance of this should be
 * registered with {@link TradeResourceTypeRegistry#registerTradeResourceKey(ResourceLocation, TradeResourceSerializer, PlayerTransferHandler)}
 */
public interface PlayerTransferHandler<T extends TradeResourceKey<T>> {
    /**
     * Does this handler support delivery at all?
     * @return true if delivery is supported, false otherwise
     */
    default boolean allowsDelivery() {
        return true;
    }

    /**
     * Does this handler support extraction at all?
     * @return true if extraction is supported, false otherwise
     */
    default boolean allowsExtraction() {
        return true;
    }

    /**
     * Deliver as much as possible of the shipment to the player.  This must not directly insert the resource, but
     * instead validate that the resource will fit, and return a transfer context which will carry out the
     * actual insertion.
     *
     * @param shipment          the shipment to delivery
     * @param player            the player to deliver to
     * @param requireExact      if true, the entire shipment must fit into the player's inventory;
     *                          if false, a partial delivery is allowed
     * @return the insertion context
     */
    TransferContext deliver(Shipment<T> shipment, ServerPlayer player, boolean requireExact);

    /**
     * Extract as much as possible of the shipment from the player. This must not directly extract the resource, but
     * instead validate that the resources are available, and return a transfer context which will carry out the
     * actual extraction.
     *
     * @param shipment     the shipment to extract
     * @param player       the player to extract from
     * @param requireExact if true, all the resources must be extractable (if not all can be extracted, then none will be);
     *                     if false, extract as much as possible up to the shipment amount
     * @return the extraction context
     */
    TransferContext extract(Shipment<T> shipment, ServerPlayer player, boolean requireExact);

    /**
     * Returned by {@link PlayerTransferHandler#extract(Shipment, ServerPlayer, boolean)} to indicate if the extraction
     * attempt will succeed. If successful, calling {@code apply()} will actually alter the player's resource. The
     * implementation is free to cache as much information as possible to make extraction efficient, but {@code apply()}
     * <strong>must</strong> be called promptly, since the context will become invalid if any other changes are made to
     * the player's inventory in the meantime.
     */
    interface TransferContext {
        /**
         * Was the transfer attempt successful?
         *
         * @return true if the transfer succeeded (will succeed)
         */
        boolean isSuccessful();

        /**
         * Get the amount of resources that will actually be transferred when {@link #apply()} is called. This may be
         * less than the total shipment size, if a partial transfer is allowed.
         *
         * @return the amount of resources to transfer
         */
        long transferred();

        /**
         * Actually apply the transfer, making modifications to the player.
         *
         * @throws IllegalStateException if called on an unsuccessful transfer context
         */
        void apply();
    }
}
