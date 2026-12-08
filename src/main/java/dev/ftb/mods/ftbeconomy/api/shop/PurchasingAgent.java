package dev.ftb.mods.ftbeconomy.api.shop;

import com.google.common.math.IntMath;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraft.Util;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

/**
 * An agent which operates on behalf of a player (the "buyer") to carry out a purchase, handling all the necessary
 * transactions to swap offered and asking resources between the buyer and the shop(s) that the buyer is buying from.
 * The purchasing agent also maintains a shopping basket for the buyer; items they are intending to buy but haven't
 * committed to yet.
 */
public interface PurchasingAgent {
    /**
     * Get the ID of the player that agent is operating for.
     *
     * @return the purchasing player's UUID
     */
    UUID getBuyerID();

    /**
     * Get an unmodifiable view of the buyer's current shopping basket; all the trade offers they have added, along
     * with the time the offer was added/modified, and the number of units of the offer in the basket.
     * <p>
     * Note that for every trade offer in the basket, resources for that offer will have been moved from the seller's
     * stock to the reserved-for-player area in the seller's shop (see {@link Shop#getReservedStore(UUID)}).
     * <p>
     * See also {@link #getShoppingBasket(UUID)} to retrieve only the orders added from a specific shop.
     *
     * @return the player's shopping basket
     */
    Map<TradeOffer, BasketEntry> getShoppingBasket();

    /**
     * Operates like {@link #getShoppingBasket()} but includes only those offers added from the given shop ID. It's
     * important to note that a basket may simultaneously contain offers from multiple shops.
     *
     * @param shopId the shop ID to filter offers
     * @return the player's filtered shopping basket
     */
    Map<TradeOffer, BasketEntry> getShoppingBasket(UUID shopId);

    /**
     * Add some units of the given trade offer to the buyer's shopping basket. Resources for the offer will be
     * temporarily reserved in the seller's shop for the buyer; they will be either transferred to the
     * buyer if they complete the purchase, or returned to the seller's stock if the purchase is cancelled.
     * <p>
     * For this to be successful, the buyer must have sufficient resources to pay for the purchase, and the seller
     * must have sufficient resources in stock to reserve for the buyer.
     *
     * @param offer the trade offer to add to the basket
     * @param units number of units of the trade offer to add to the basket
     * @return true if the offer could be added to the basket, false otherwise
     * @throws java.util.NoSuchElementException if the player shop for the buyer does not exist
     */
    boolean addToBasket(TradeOffer offer, int units);

    /**
     * Remove units of the given trade offer from the basket. If more units are requested to be removed from the basket
     * than currently exist in the basket, all units will be removed.
     *
     * @param offer the offer to remove
     * @param units number of units to remove
     * @return true if any units were removed, false otherwise
     */
    boolean removeFromBasket(TradeOffer offer, int units);

    /**
     * Remove all units of the give trade offer from the basket.
     *
     * @param offer the offer to remove
     * @return true if any units were removed, false otherwise
     */
    default boolean removeFromBasket(TradeOffer offer) {
        return removeFromBasket(offer, Integer.MAX_VALUE);
    }

    /**
     * Get the number of units of the given offer currently in the shopping basket
     *
     * @param offer the offer to check
     * @return the number of units of the offer in the basket
     */
    default int getUnitsInBasket(TradeOffer offer) {
        return getShoppingBasket().getOrDefault(offer, BasketEntry.EMPTY).units();
    }

    /**
     * Convenience method to set the absolute number of units of the given offer in the basket.
     *
     * @param offer the offer to modify
     * @param absUnits the absolute desired unit count
     * @return true if the operation succeeded (including if the current level is the same as the desired level);
     *         false otherwise
     */
    default boolean setCount(TradeOffer offer, int absUnits) {
        int current = getUnitsInBasket(offer);
        if (current < absUnits) {
            return addToBasket(offer, absUnits - current);
        } else if (current > absUnits) {
            return removeFromBasket(offer, current - absUnits);
        } else {
            return true; // trivial case
        }
    }

    /**
     * Get a description of the last failed operation by this purchasing agent, suitable for reporting to clients. This
     * field is set by any failed operation, but not reset by successful operations, so in general should only be called
     * when another method in this class returns a false outcome.
     *
     * @return a problem description
     */
    Component getLastProblem();

    /**
     * Remove all orders from the basket. All resources that were reserved will be released.
     */
    void clearBasket();

    /**
     * Make a purchase, attempting to exchange resources for every offer for the given shop that is currently in the basket.
     * <p>It's possible that not
     * all offers in the basket can be fulfilled; although stock was checked when offers were added, stock and player
     * inventories could have changed in the meantime. Offers which can be fulfilled will be removed from the basket,
     * and unfulfillable offers will remain in the basket.
     * <p>
     * Resources for fulfilled orders are moved as follows:
     * <ul>
     *     <li>Resources being offered are moved from the seller's reserved area to the buyer's player-pending area</li>
     *     <li>Resources being asked for are moved from the buyer's person or shop stock (in that order) to the seller's
     *     payment-received area</li>
     * </ul>
     *
     * @param shopId         only orders in the basket from the given shop ID are considered
     * @param directToPlayer if true, purchased resources are moved to player-pending, for delivery to player's person;
     *                       if false, purchased resource are instead sent to the player's payment-received store
     * @return the number of offers in the basket which could be fulfilled
     * @throws java.util.NoSuchElementException if the player shop for the buyer does not exist
     */
    PurchaseResult completePurchase(UUID shopId, boolean directToPlayer);

    /**
     * Just like {@link #completePurchase(UUID, boolean)} but taking a {@link Shop} parameter.
     *
     * @param shop only orders in the basket from the given shop are considered
     * @param directToPlayer if true, purchased resources are moved to player-pending, for delivery to player's person;
     *                       if false, purchased resource are instead sent to the player's payment-received store
     * @return the number of offers in the basket which could be fulfilled
     */
    default PurchaseResult completePurchase(Shop shop, boolean directToPlayer) {
        return completePurchase(shop.getOwnerId(), directToPlayer);
    }

    /**
     * Convenience method to get the purchasing agent for the given player
     * @param player the player
     * @return the player's purchasing agent
     */
    @NotNull
    static PurchasingAgent forPlayer(ServerPlayer player) {
        return forPlayer(player.getUUID());
    }

    /**
     * Convenience method to get the purchasing agent for the given player ID; the player may be offline
     * @param playerId the player ID
     * @return the player's purchasing agent
     */
    @NotNull
    static PurchasingAgent forPlayer(UUID playerId) {
        return FTBEconomyAPI.api().getPurchasingAgent(playerId);
    }

    /**
     * Go through all shopping basket entries, and drop expiring entries; those entries which were last modified
     * more than X milliseconds ago, where X is a threshold defined in the server config.
     *
     * @param now the current time, as returned by {@link Util#getMillis()}
     */
    void expireShoppingBasket(long now);

    /**
     * Tracks the number of units of a particular trade offer which the buyer has added to their shopping basket,
     * along with the time of the most recent modification. The time may be used to expire basket entries for idle
     * players.
     *
     * @param timeAdded the time the order was added or the count altered
     * @param units the number of units of the trade offer in the basket
     */
    record BasketEntry(long timeAdded, int units) {
        public static final StreamCodec<FriendlyByteBuf, BasketEntry> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_LONG, BasketEntry::timeAdded,
                ByteBufCodecs.VAR_INT, BasketEntry::units,
                BasketEntry::new
        );

        public static final BasketEntry EMPTY = new BasketEntry(0L, 0);

        public BasketEntry add(long when, int adjust) {
            try {
                return new BasketEntry(when, Math.max(0, IntMath.checkedAdd(units, adjust)));
            } catch (ArithmeticException e) {
                return new BasketEntry(when, Integer.MAX_VALUE);
            }
        }
    }

    record PurchaseResult(int offersTried, int offersFulfilled) {
    }
}
