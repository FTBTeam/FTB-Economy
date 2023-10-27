package dev.ftb.mods.ftbeconomy.api.resource;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraft.network.chat.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * A trade resource bundle is a collection of trade resources, which could be of multiple different types (e.g. a
 * bundle could be 10 iron ingots, 2 gold ingots and 1000mB of lava). All resources are traded as a single unit.
 */
public interface TradeResourceBundle {
    /**
     * Retrieve an unmodifiable view of the trade resource collection that makes up this bundle.
     *
     * @return the trade resources in this bundle
     */
    Collection<Shipment<?>> getResources();

    /**
     * Retrieve a view of the resources in this bundle as a map, keyed by the resource key. This map may be freely
     * modified, but changes made will <em>not affect</em> the resource bundle object.
     *
     * @return a map view of the resource bundle
     * @throws ArithmeticException if any of the multiplied resource quantities overflow a long
     */
    Map<TradeResourceKey<?>,Long> getResourcesAsMap(int units);

    default Map<TradeResourceKey<?>,Long> getResourcesAsMap() {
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
        return getResources().stream().allMatch(source::canProvide);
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
     * Create a new resource bundle which is a multiple of this one. If the units supplied is 1, then this bundle
     * will be returned.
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
    static TradeResourceBundle of(Collection<Shipment<?>> shipments) {
        return FTBEconomyAPI.api().makeBundle(shipments);
    }
}
