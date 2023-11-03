package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.net.ExtractStockMessage;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ReceivingStationBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.ReceivingStationMenu;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.Optional;

public class ReceivingStationScreen extends AbstractResourceDisplayScreen<ReceivingStationBlockEntity, ReceivingStationMenu> implements SyncListeningScreen {
    private static final ResourceLocation EXTRACT_BUTTON = FTBEconomyAPI.rl("textures/gui/extract.png");

    public ReceivingStationScreen(ReceivingStationMenu containerMenu, Inventory inventory, Component component) {
        super(containerMenu, inventory, component);
    }

    @Override
    protected Optional<Button> createListEntryButton(TradeResourceKey<?> key) {
        if (FTBEconomyAPI.api().getTradeResourceTypeRegistry().getTransferHandler(key).isEmpty()) {
            return Optional.empty();
        }

        Button button = new ImageButton(0, 0, 16, 16, 0, 0, 0, EXTRACT_BUTTON, 16, 16,
                b -> requestExtract(key));
        button.setTooltip(Tooltip.create(Component.translatable("ftbeconomy.gui.extract.tooltip")));
        return Optional.of(button);
    }

    @Override
    protected Shop.StoreType storeType() {
        return Shop.StoreType.PAYMENT_RECEIVED;
    }

    private void requestExtract(TradeResourceKey<?> key) {
        long amount = 1;
        if (Screen.hasControlDown()) {
            amount = -1;
        } else if (Screen.hasShiftDown()) {
            amount = 64;
        }
        new ExtractStockMessage(key, amount).sendToServer();
    }
}
