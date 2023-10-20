package dev.ftb.mods.ftbeconomy.api.resource;

import net.minecraft.network.chat.Component;

import java.util.Collection;
import java.util.List;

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
     * Can the given resource source afford to pay these resources right now? For a bundle to be affordable,
     * <em>all</em> resources in the bundle must be affordable.
     *
     * @param source the resource source to test
     * @return true if the resource can be paid
     */
    boolean isAffordable(ResourceSource source);

    /**
     * Attempt to transfer this resource bundle from one player to another player's goods-in area. The
     * transfer must be fully completable to succeed; a partial transfer will not be done.
     *
     * @param source the provider of the resources
     * @param dest the destination for the resources
     * @return true if the full transfer could be made, false otherwise
     */
    boolean transfer(ResourceSource source, ResourceSink dest);

    List<? extends Component> getDisplayStrings();
}
