package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.net.EjectStockMessage;
import dev.ftb.mods.ftbeconomy.registry.block.entity.StockManagerBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.StockManagerMenu;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.Optional;

public class StockManagerScreen extends AbstractResourceDisplayScreen<StockManagerBlockEntity,StockManagerMenu> implements SyncListeningScreen {
    private static final ResourceLocation EJECT_BUTTON = FTBEconomyAPI.rl("textures/gui/eject.png");

    public StockManagerScreen(StockManagerMenu containerMenu, Inventory inventory, Component component) {
        super(containerMenu, inventory, component);
    }

    @Override
    protected Optional<Button> createListEntryButton(TradeResourceKey<?> key) {
        Button button = new ImageButton(0, 0, 16, 16, 0, 0, 0, EJECT_BUTTON, 16, 16,
                b -> requestEject(key));
        button.setTooltip(Tooltip.create(Component.translatable("ftbeconomy.gui.eject.tooltip")));
        return Optional.of(button);
    }

    @Override
    protected Shop.StoreType storeType() {
        return Shop.StoreType.STOCK;
    }

    private void requestEject(TradeResourceKey<?> key) {
        long amount = 1;
        if (Screen.hasControlDown()) {
            amount = -1;
        } else if (Screen.hasShiftDown()) {
            amount = 64;
        }
        new EjectStockMessage(key, amount).sendToServer();
    }
}
