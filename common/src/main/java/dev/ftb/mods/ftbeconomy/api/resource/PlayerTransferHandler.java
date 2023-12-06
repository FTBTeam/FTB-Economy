package dev.ftb.mods.ftbeconomy.api.resource;

import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * Responsible for moving resources from a shop's player-pending area (see {@link Shop#getPlayerPendingStore()}) to
 * the player's person, and for taking resources from a player's person when they make a purchase.
 * <p>Implementations of this interface should be registered along with the trade resource key, via
 * {@link TradeResourceTypeRegistry#registerTradeResourceKey(ResourceLocation, TradeResourceSerializer, PlayerTransferHandler)}
 * <p>
 * The concept of a player's "person" depends on the type of resource being inserted. For example item resources are
 * transferred to/from the player's inventory, while FTBCoin resources are transferred to/from their player
 * account. So it's up to implementors of this interface to determine how or if resources should be transferred.
 * <p>
 * This supports the concept of transfer for offline player, although not all implementations will necessarily support
 * offline transfer. For example, item transfer requires the player to be online to access their inventory, while
 * FTBCoin transfer can move funds to and from a player while they are offline.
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
     * Deliver as much as possible of the shipment to the player.  This must not directly insert the resource to
     * the player's person, but instead validate that the resource will fit, and return a transfer context which will
     * carry out the actual insertion.
     *
     * @param shipment     the shipment to delivery
     * @param player       the player to deliver to, may be null if player is offline
     * @param playerId     the player ID (if {@code player} is not null, this will always be {@code player.getUUID()})
     * @param requireExact if true, the entire shipment must fit into the player's inventory;
     *                     if false, a partial delivery is allowed
     * @return the insertion context
     */
    TransferContext deliver(Shipment<T> shipment, @Nullable ServerPlayer player, UUID playerId, boolean requireExact);

    /**
     * Extract as much as possible of the shipment from the player. This must not directly extract the resource, but
     * instead validate that the resources are available, and return a transfer context which will carry out the
     * actual extraction.
     *
     * @param shipment     the shipment to extract
     * @param player       the player to extract from, may be null if player is offline
     * @param playerId     the player ID (if {@code player} is not null, this will always be {@code player.getUUID()})
     * @param requireExact if true, all the resources must be extractable (if not all can be extracted, then none will be);
     *                     if false, extract as much as possible up to the shipment amount
     * @return the extraction context
     */
    TransferContext extract(Shipment<T> shipment, @Nullable ServerPlayer player, UUID playerId, boolean requireExact);

    /**
     * Returned by {@link PlayerTransferHandler#extract(Shipment, ServerPlayer, UUID, boolean)} to indicate if the extraction
     * attempt will succeed. If successful, calling {@code apply()} will actually alter the player's resource. The
     * implementation is free to cache as much information as possible to make extraction efficient, but {@code apply()}
     * <strong>must</strong> be called promptly, since the context will become invalid if any other changes are made to
     * the player's inventory in the meantime.
     */
    interface TransferContext {
        TransferContext FAILURE = new TransferContext() {
            @Override
            public boolean successful() {
                return false;
            }

            @Override
            public long transferred() {
                return 0L;
            }

            @Override
            public void apply() {
            }
        };

        /**
         * Was the transfer attempt successful?
         *
         * @return true if the transfer succeeded (will succeed)
         */
        boolean successful();

        /**
         * Get the amount of resources that will actually be transferred when {@link #apply()} is called. This may be
         * less than the total shipment size, if a partial transfer is allowed.
         *
         * @return the amount of resources to transfer
         */
        long transferred();

        /**
         * Actually apply the transfer, making modifications to the player. If {@link #successful()} returns true and
         * this is called promptly, i.e. before any other changes are made to the player, this is guaranteed to succeed.
         *
         * @throws IllegalStateException if called on an unsuccessful transfer context, or if the modification failed
         *     (which should only occur if the underlying storage was changed between getting and applying the context)
         */
        void apply();

        /**
         * Convenience method to run some code on the context, if it is a successful one.
         *
         * @param consumer consumer for code to run on the transfer context
         */
        default void onSuccess(Consumer<TransferContext> consumer) {
            if (successful()) consumer.accept(this);
        }
    }
}
