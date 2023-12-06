package dev.ftb.mods.ftbeconomy.api.resource;

/**
 * Represents an object which can provide resources.
 */
public interface ResourceSource extends Transactable {
    /**
     * Does this source have sufficient resources to provide the given shipment?
     *
     * @param shipment the shipment to test
     * @return true if there are sufficient resources
     */
    default boolean canProvide(Shipment<?> shipment) {
        return available(shipment.key()) >= shipment.amount();
    }

    /**
     * Get the amount currently available for extraction for the given resource.
     *
     * @param resource the resource to check
     * @return the available amount
     */
    long available(TradeResourceKey<?> resource);

    /**
     * Attempt to extract the given shipment from the source. The entire shipment must be extractable, otherwise no
     * extraction is done.
     *
     * @param shipment the shipment to extract
     * @return true if the shipment was extracted and the stored amount decremented, false otherwise
     */
    boolean extractResources(Shipment<?> shipment);

    /**
     * Attempt to extract the given bundle from the source. The entire bundle must be extractable; if some resources
     * can be extracted, and others not, this would leave the source in an inconsistent state. For this reason, the
     * source must have an active transaction, which should be rolled back if this method returns false.
     *
     * @param bundle the bundle to extract
     * @return true if the entire bundle was extracted and the stored amount decremented, false otherwise
     * @throws IllegalStateException if the source does not have an active transaction
     */
    boolean extractResources(TradeResourceBundle bundle);
}
