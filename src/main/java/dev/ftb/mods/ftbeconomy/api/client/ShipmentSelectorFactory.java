package dev.ftb.mods.ftbeconomy.api.client;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftblibrary.ui.ModalPanel;
import dev.ftb.mods.ftblibrary.ui.Panel;

import java.util.function.Consumer;

/**
 * Allows creation of GUI object to select trade resources and amounts.
 */
@FunctionalInterface
public interface ShipmentSelectorFactory {
    /**
     * Create and return a modal panel which allows shipments of the given trade resource to be built.
     *
     * @param parent the panel to which this new panel should be parented
     * @param resource the trade resource being selected
     * @param amount the existing amount of the resource, may be 0; the GUI should be initialized with this
     * @param consumer a consumer to accept the modified shipment when changes are applied in the GUI
     * @return a new modal panel
     */
    ModalPanel createSelectorPanel(Panel parent, TradeResource resource, long amount, Consumer<Shipment> consumer);
}
