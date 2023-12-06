package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.util.GuiUtil;
import dev.ftb.mods.ftbeconomy.net.RequestUpdateBasket;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ShopBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import dev.ftb.mods.ftbeconomy.util.Textures;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ShopScreen extends AbstractTradeDisplayScreen<ShopBlockEntity, ShopMenu> implements SyncListeningScreen {
    public ShopScreen(ShopMenu containerMenu, Inventory inventory, Component component) {
        super(containerMenu, inventory, component);
    }

    @Override
    protected AbstractWidget createActionButton(TradeOffer offer) {
        return GuiUtil.make16x16ImageButton(Textures.ADD, b -> {
            int count = hasShiftDown() ? 5 : 1;
            requestAddOfferToBasket(offer, count);
        });
    }

    private void requestAddOfferToBasket(TradeOffer offer, int count) {
        new RequestUpdateBasket(offer.getOfferId(), count).sendToServer();
    }
}
