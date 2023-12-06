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

    /**
     * Attempt to insert the given bundle to the source. The entire bundle must be insertable; if some resources
     * can be inserted, and others not, this would leave the sink in an inconsistent state. For this reason, the
     * source must have an active transaction, which should be rolled back if this method returns false.
     *
     * @param bundle the bundle to insert
     * @return true if the entire bundle was inserted and the stored amount increment, false otherwise
     * @throws IllegalStateException if the source does not have an active transaction
     */
    boolean insertResources(TradeResourceBundle bundle);
}
