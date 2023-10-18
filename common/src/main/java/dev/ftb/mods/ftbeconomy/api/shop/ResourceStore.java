package dev.ftb.mods.ftbeconomy.api.shop;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * A collection of resources
 */
public interface ResourceStore {
    /**
     * Get the amount in this store of the given resource
     * @param resource the resource key
     * @return the amount in storage for this resource
     */
    long getStoredAmount(TradeResourceKey<?> resource);

    /**
     * Get an unmodifiable map of all the resource in this storage
     * @return a map of resource key to amount for all the resources
     */
    Map<TradeResourceKey<?>,Long> getAllStored();

    /**
     * Adjust the amount in stock for the given resource key. The adjustment may be positive or negative. The resulting
     * amount may not go below zero, or above a server-defined maximum (up to {@code Long.MAX_VALUE}.
     *
     * @param resource the resource to adjust
     * @param adjustment the amount to adjust by
     * @return true if the adjustment was successfully made
     */
    boolean adjustStock(TradeResourceKey<?> resource, long adjustment);

    /**
     * Get the maximum number of slots this store supports.
     *
     * @return the maximum number of slots
     */
    default int maxSlots() {
        return Integer.MAX_VALUE;
    }

    int usedSlots();

    /**
     * Clear all the resources from this store, leaving it empty.
     */
    void clear();
}
