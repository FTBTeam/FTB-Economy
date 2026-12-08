package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.net.EjectStockMessage;
import dev.ftb.mods.ftbeconomy.net.RequestUpdateRestockRulesMessage;
import dev.ftb.mods.ftbeconomy.registry.block.entity.StockManagerBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.StockManagerMenu;
import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.*;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Optional;

public class StockManagerScreen extends AbstractResourceDisplayScreen<StockManagerBlockEntity,StockManagerMenu> implements SyncListeningScreen {
    private static final Icon ARROW = Icon.getIcon(Textures.ARROW_LEFT);
    private static final Icon FLUID = Icon.getIcon(Textures.FLUID_ICON);
    private static final Icon ENERGY = Icon.getIcon(Textures.ENERGY_BOLT_WHITE);
    private static final Icon EJECT = Icon.getIcon(Textures.EJECT_BUTTON);

    private final Button restockRulesButton;

    public StockManagerScreen(StockManagerMenu menu, Inventory playerInventory) {
        super(menu, playerInventory, Component.translatable("block.ftbeconomy.stock_manager"));

        restockRulesButton = SimpleTextButton.create(rightSidePanel, Component.translatable("ftbeconomy.gui.restock_rules"), Icons.REFRESH,
                brn -> openRestockRulesPanel());
    }

    @Override
    protected List<Widget> getExtraRightSideControls() {
        return List.of(restockRulesButton);
    }

    @Override
    protected Optional<? extends Button> createListEntryButton(Panel parent, TradeResource key) {
        Button b = new SimpleButton(parent, Component.empty(), EJECT, (btn, mb) -> requestEject(key)) {
            @Override
            public void addMouseOverText(TooltipList list) {
                list.add(Component.translatable("ftbeconomy.gui.eject.tooltip", key.naturalStackSize()));
            }
        };
        return Optional.of(b);
    }

    @Override
    protected Shop.StoreType storeType() {
        return Shop.StoreType.STOCK;
    }

    private void openRestockRulesPanel() {
        RestockRulesEditorModal.open(StockManagerScreen.this,
                (updated, deleted) ->
                        PacketDistributor.sendToServer(new RequestUpdateRestockRulesMessage(updated, deleted)));
    }

    private void requestEject(TradeResource key) {
        long amount = 1;
        if (Screen.hasControlDown()) {
            amount = -1;
        } else if (Screen.hasShiftDown()) {
            amount = key.naturalStackSize();
        }
        PacketDistributor.sendToServer(new EjectStockMessage(key, amount));
    }

    @Override
    public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        super.drawBackground(graphics, theme, x, y, w, h);

        int baseX = x + menu.getSlot(0).x - 16;
        int baseY = y + menu.getSlot(0).y - 27;

        Color4I col = Color4I.rgb(0xd5dbe6);
        ARROW.withColor(col).draw(graphics, baseX, baseY, 16, 16);
        col.draw(graphics, baseX + 10, baseY + 6, 87, 3);
        col.draw(graphics, baseX + 22, baseY + 9, 3, 15);
        col.draw(graphics, baseX + 58, baseY + 9, 3, 15);
        col.draw(graphics, baseX + 94, baseY + 9, 3, 15);
    }

    @Override
    public void drawForeground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        super.drawForeground(graphics, theme, x, y, w, h);

        FLUID.draw(graphics, x + menu.getSlot(1).x, y + menu.getSlot(1).y, 16, 16);
        ENERGY.draw(graphics, x + menu.getSlot(2).x, y + menu.getSlot(2).y, 16, 16);
    }

    public static class Wrapper extends MenuScreenWrapper<StockManagerMenu> {
        public Wrapper(StockManagerMenu menu, Inventory playerInventory, Component title) {
            super(new StockManagerScreen(menu, playerInventory), menu, playerInventory, title);
        }
    }
}
