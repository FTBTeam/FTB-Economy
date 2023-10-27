package dev.ftb.mods.ftbeconomy.api.resource;


/**
 * Represents an object which can accept resources.
 */
public interface ResourceSink extends Transactable {
    /**
     * Does this sink have sufficient space to accept the given shipment?
     *
     * @param shipment the shipment to test
     * @return true if there is sufficient space
     */
    boolean canAccept(Shipment<?> shipment);

    /**
     * Attempt to add the given shipment to the sink. The entire shipment must be insertable, otherwise no
     * insertion is done.
     *
     * @param shipment the shipment to insert
     * @return true if the shipment was inserted and the stored amount incremented, false otherwise
     */
    boolean insertResources(Shipment<?> shipment);

    boolean insertResources(TradeResourceBundle bundle);
}
