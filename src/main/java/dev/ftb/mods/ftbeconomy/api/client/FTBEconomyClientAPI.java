package dev.ftb.mods.ftbeconomy.api.client;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftblibrary.ui.ModalPanel;
import dev.ftb.mods.ftblibrary.ui.Panel;

import java.util.function.Consumer;

public interface FTBEconomyClientAPI {
    long getPlayerBalance();

    ModalPanel createSimpleResourceSelectorModal(Panel parent, TradeResource resource, long amount, Consumer<Shipment> consumer);
}
