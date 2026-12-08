package dev.ftb.mods.ftbeconomy.api.resource;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * A trade resource bundle is a collection of trade resource shipments, which could be of multiple different types
 * (e.g. a bundle could be 10 iron ingots, 2 gold ingots and 1000mB of lava). All resources are traded as a single unit.
 */
public interface TradeResourceBundle {
    /**
     * Retrieve an unmodifiable view of the shipments that make up this bundle.
     *
     * @return the trade resources in this bundle
     */
    List<Shipment> shipments();

    /**
     * Retrieve a view of the individual resources in all the shipments in this bundle as a map, keyed by the resource
     * key. This map may be freely modified, but changes made will <em>not affect</em> the resource bundle object.
     *
     * @param units all amounts are multiplied by this unit count
     * @return a map view of the resource bundle
     * @throws ArithmeticException if any of the multiplied resource quantities overflow a long
     */
    Map<TradeResource,Long> getResourcesAsMap(int units);

    /**
     * Same as {@link #getResourcesAsMap(int)}, with a unit count of 1.
     *
     * @return a map view of the resource bundle
     */
    default Map<TradeResource,Long> getResourcesAsMap() {
        return getResourcesAsMap(1);
    }

    /**
     * Can the given resource source afford to pay these resources right now? For a bundle to be affordable,
     * <em>all</em> resources in the bundle must be affordable.
     *
     * @param source the resource source to test
     * @return true if the resource can be paid
     */
    default boolean isAffordable(ResourceSource source) {
        return shipments().stream().allMatch(source::canProvide);
    }

    /**
     * Attempt to transfer this resource bundle from one player to another player's goods-in area. The
     * transfer must be fully completable to succeed; a partial transfer will not be done.
     *
     * @param source the provider of the resources
     * @param dest the destination for the resources
     * @return true if the full transfer could be made, false otherwise
     */
    boolean transfer(ResourceSource source, ResourceSink dest);

    /**
     * Create a new resource bundle which is a multiple of this one. If the units supplied is 1, then this object
     * is returned.
     *
     * @param units the number of units
     * @return a new, larger, resource bundle
     * @throws ArithmeticException if multiplying would cause a long overflow
     * @throws IllegalArgumentException if the units are <= 0
     */
    TradeResourceBundle multipleOf(int units);

    /**
     * Get a list of display components for the bundle, one per shipment in the bundle.
     *
     * @return the bundle's display components
     */
    List<? extends Component> getDisplayStrings();

    /**
     * Convenience method to create a new trade bundle from a collection of shipments.
     *
     * @param shipments the shipments to include in the bundle
     * @return a new resource bundle
     */
    static TradeResourceBundle of(Collection<Shipment> shipments) {
        return FTBEconomyAPI.api().makeBundle(shipments);
    }

    /**
     * Convenience method to create a new trade bundle from a collection of shipments.
     *
     * @param shipments the shipments to include in the bundle
     * @return a new resource bundle
     */
    static TradeResourceBundle of(Shipment... shipments) {
        return FTBEconomyAPI.api().makeBundle(Arrays.asList(shipments));
    }
}
