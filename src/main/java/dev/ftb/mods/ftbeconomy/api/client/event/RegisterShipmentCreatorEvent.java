package dev.ftb.mods.ftbeconomy.api.client.event;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.client.ShipmentSelectorFactory;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.ApiStatus;

public class RegisterShipmentCreatorEvent extends Event {
    private final Registrator registrator;

    @ApiStatus.Internal
    public RegisterShipmentCreatorEvent(Registrator registrator) {
        this.registrator = registrator;
    }

    /**
     * Register a factory object to create a GUI to create shipment instances of a trade resource.
     *
     * @param tradeResourceId the trade resource ID which was used to register the trade resource type
     * @param factory the factory to create the GUI
     */
    public void register(ResourceLocation tradeResourceId, ShipmentSelectorFactory factory) {
        registrator.accept(tradeResourceId, factory);
    }

    /**
     * Convenience method to register a standard GUI for simple trade resources, i.e. those which don't have any
     * extended data. In this case, only an amount is needed to create a shipment.
     *
     * @param tradeResourceId the trade resource ID which was used to register the simple trade resource type
     */
    public void registerSimple(ResourceLocation tradeResourceId) {
        register(tradeResourceId, (parent, resource, amount, consumer) ->
                FTBEconomyAPI.clientApi().createSimpleResourceSelectorModal(parent, resource, amount, consumer));
    }

    public interface Registrator {
        void accept(ResourceLocation tradeResourceId, ShipmentSelectorFactory factory);
    }
}
