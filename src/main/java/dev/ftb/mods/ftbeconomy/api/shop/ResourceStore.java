package dev.ftb.mods.ftbeconomy.api.shop;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.ResourceSource;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.event.ChangeListener;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * A collection of resources
 */
public interface ResourceStore {
    /**
     * Get the amount in this store of the given resource
     * @param resource the resource key
     * @return the amount in storage for this resource
     */
    long getStoredAmount(TradeResource resource);

    /**
     * Get an unmodifiable map of all the resource in this storage
     * @return a map of resource key to amount for all the resources
     */
    Map<TradeResource,Long> getAllStored();

    /**
     * Adjust the amount in stock for the given resource key. The adjustment may be positive or negative. The resulting
     * amount may not go below zero, or above a server-defined maximum (up to {@code Long.MAX_VALUE}).
     *
     * @param resource the resource to adjust
     * @param adjustment the amount to adjust by
     * @return true if the adjustment was successfully made
     */
    boolean adjustStock(TradeResource resource, long adjustment);

    /**
     * Directly set the stock level for the given resource to the given level.
     *
     * @param resource the resource to change
     * @param level the level to set
     * @return the previous stock level
     */
    long setStock(TradeResource resource, long level);

    /**
     * Get the maximum number of slots this store supports. By default, this is {@code Integer.MAX_VALUE} but may be
     * reduced by server configuration.
     *
     * @return the maximum number of slots
     */
    default int maxSlots() {
        return Integer.MAX_VALUE;
    }

    /**
     * Get the maximum resource count that can be stored in a slot.
     *
     * @return the maximum number of resources per slot
     */
    default long maxSlotSize() {
        return Long.MAX_VALUE;
    }

    /**
     * Get the number of used slots in this store, which is the number of unique resource types currently stored.
     *
     * @return the used slot count
     */
    int usedSlots();

    /**
     * Clear all the resources from this store, leaving it empty.
     */
    void clear();

    /**
     * Try to move the given shipment from this store to the other one. This store must have sufficient resources,
     * and the other store must have sufficient space to store the resources moved.
     *
     * @param other the other store
     * @param shipment the shipment to move
     * @param units the number of units of the shipment to move
     * @return true if resources were moved, false otherwise
     */
    boolean moveResources(ResourceStore other, Shipment shipment, int units);

    /**
     * Try to move one unit of the given shipment from this store to the other one. This store must have sufficient
     * resources, and the other store must have sufficient space to store the resources moved.
     *
     * @param other the other store
     * @param shipment the shipment to move
     * @return true if resources were moved, false otherwise
     */
    default boolean moveResources(ResourceStore other, Shipment shipment) {
        return moveResources(other, shipment, 1);
    }

    /**
     * Try to move the given bundle from this store to the other one. This store must have sufficient resources,
     * and the other store must have sufficient space to store the resources moved. Every shipment in the bundle
     * must be movable, or none of the bundle will be moved; no partial transfers.
     *
     * @param other the other store
     * @param bundle the resource bundle to move
     * @param units the number of units of this bundle to move
     * @return true if resources were moved, false otherwise
     */
    boolean moveResources(ResourceStore other, TradeResourceBundle bundle, int units);

    /**
     * Get the type of this store.
     * @return the store type
     */
    Shop.StoreType getStoreType();

    default ResourceStore onChanged(@NotNull ChangeListener changeListener) {
        return this;
    }

    /**
     * Try to move one unit of the given bundle from this store to the other one. This store must have sufficient resources,
     * and the other store must have sufficient space to store the resources moved. Every shipment in the bundle
     * must be movable, or none of the bundle will be moved; no partial transfers.
     *
     * @param other the other store
     * @param bundle the resource bundle to move
     * @return true if resources were moved, false otherwise
     */
    default boolean moveResources(ResourceStore other, TradeResourceBundle bundle) {
        return moveResources(other, bundle, 1);
    }

    /**
     * Check if this resource store has space to store the given shipment. If the resource is already present, then its
     * slot must not be full; if the resource is not present, then the store must have a free slot. The maximum amount
     * of resources per slot, and the maximum number of usable slots is defined in the server configuration for this
     * game instance.
     *
     * @param shipment the shipment to check
     * @return true if there is space to store the shipment, false otherwise
     */
    default boolean hasSpace(Shipment shipment) {
        return shipment.amount() <= maxSlotSize() && maxSlotSize() - shipment.amount() >= getStoredAmount(shipment.resource());
    }

    /**
     * {@return true if this store contains no resources}
     */
    boolean isEmpty();

    /**
     * {@return the contents of this resource store as an unmodifiable list of shipments}
     */
    default List<Shipment> asShipmentList() {
        return stream().toList();
    }

    /**
     * {@return a new stream of this store's resources}
     */
    default Stream<Shipment> stream() {
        return getAllStored().entrySet().stream()
                .filter(e -> e.getValue() > 0L)
                .map(e -> Shipment.of(e.getKey(), e.getValue()));
    }

    static ResourceStore createAdhocStore() {
        return FTBEconomyAPI.api().createAdhocStore();
    }

    static ResourceStore createAdhocStore(Collection<Shipment> shipments) {
        return FTBEconomyAPI.api().createAdhocStore(shipments);
    }

    @FunctionalInterface
    interface ChangeListener {
        void onChanged(ResourceStoreImpl store, @Nullable TradeResource key, long newAmount);
    }
}
