package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.net.ExtractStockMessage;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ReceivingStationBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.ReceivingStationMenu;
import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.MenuScreenWrapper;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.SimpleButton;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Optional;

public class ReceivingStationScreen extends AbstractResourceDisplayScreen<ReceivingStationBlockEntity, ReceivingStationMenu> implements SyncListeningScreen {
    private static final Icon EXTRACT = Icon.getIcon(Textures.EXTRACT_BUTTON);

    public static class Wrapper extends MenuScreenWrapper<ReceivingStationMenu> {
        public Wrapper(ReceivingStationMenu menu, Inventory playerInventory, Component title) {
            super(new ReceivingStationScreen(menu, playerInventory), menu, playerInventory, title);
        }
    }

    public ReceivingStationScreen(ReceivingStationMenu containerMenu, Inventory inventory) {
        super(containerMenu, inventory, Component.translatable("block.ftbeconomy.receiving_station"));
    }

    @Override
    protected Optional<? extends Button> createListEntryButton(Panel parent, TradeResourceKey<?> key) {
        if (FTBEconomyAPI.api().getTradeResourceTypeRegistry().getTransferHandler(key).isEmpty()) {
            return Optional.empty();
        }

        Button b = new SimpleButton(parent, Component.empty(), EXTRACT, (btn, mb) -> requestExtract(key)) {
            @Override
            public void addMouseOverText(TooltipList list) {
                list.add(Component.translatable("ftbeconomy.gui.extract.tooltip", key.naturalStackSize()));
            }
        };
        return Optional.of(b);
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
            amount = key.naturalStackSize();
        }
        new ExtractStockMessage(key, amount).sendToServer();
    }
}
