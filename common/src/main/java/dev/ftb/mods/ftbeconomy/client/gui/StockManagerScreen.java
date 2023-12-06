package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.client.util.GuiUtil;
import dev.ftb.mods.ftbeconomy.net.EjectStockMessage;
import dev.ftb.mods.ftbeconomy.registry.block.entity.StockManagerBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.StockManagerMenu;
import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.ui.misc.NordColors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Optional;

public class StockManagerScreen extends AbstractResourceDisplayScreen<StockManagerBlockEntity,StockManagerMenu> implements SyncListeningScreen {
    public StockManagerScreen(StockManagerMenu containerMenu, Inventory inventory, Component component) {
        super(containerMenu, inventory, component);
    }

    @Override
    protected Optional<Button> createListEntryButton(TradeResourceKey<?> key) {
        Button button = GuiUtil.make16x16ImageButton(Textures.EJECT_BUTTON, b -> requestEject(key));
        button.setTooltip(Tooltip.create(Component.translatable("ftbeconomy.gui.eject.tooltip", key.naturalStackSize())));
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
            amount = key.naturalStackSize();
        }
        new EjectStockMessage(key, amount).sendToServer();
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(guiGraphics, partialTick, mouseX, mouseY);

        int baseX = leftPos + menu.getSlot(0).x - 16;
        int baseY = topPos + menu.getSlot(0).y - 27;
        guiGraphics.setColor(NordColors.SNOW_STORM_0.redf(), NordColors.SNOW_STORM_0.greenf(),NordColors.SNOW_STORM_0.bluef(), 1f);
        guiGraphics.blit(Textures.ARROW_LEFT, baseX, baseY, 0, 0, 16, 16, 16, 16);
        guiGraphics.fill(baseX + 10, baseY + 6, baseX + 97, baseY + 9, 0xFFFFFFFF);
        guiGraphics.fill(baseX + 22, baseY + 9, baseX + 25, baseY + 24, 0xFFFFFFFF);
        guiGraphics.fill(baseX + 58, baseY + 9, baseX + 61, baseY + 24, 0xFFFFFFFF);
        guiGraphics.fill(baseX + 94, baseY + 9, baseX + 97, baseY + 24, 0xFFFFFFFF);

        guiGraphics.setColor(NordColors.POLAR_NIGHT_3.redf(), NordColors.POLAR_NIGHT_3.greenf(),NordColors.POLAR_NIGHT_3.bluef(), 0.7f);
        guiGraphics.blit(Textures.FLUID_ICON, leftPos + menu.getSlot(1).x, topPos + menu.getSlot(1).y, 0, 0, 16, 16, 16, 16);
        guiGraphics.blit(Textures.ENERGY_ICON, leftPos + menu.getSlot(2).x, topPos + menu.getSlot(2).y, 0, 0, 16, 16, 16, 16);
        guiGraphics.setColor(1f, 1f, 1f, 1f);
    }
}
