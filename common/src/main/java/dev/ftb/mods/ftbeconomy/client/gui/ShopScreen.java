package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.net.RequestUpdateBasket;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ShopBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.MenuScreenWrapper;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.SimpleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Optional;

public class ShopScreen extends AbstractTradeDisplayScreen<ShopBlockEntity, ShopMenu> implements SyncListeningScreen {
    public ShopScreen(ShopMenu menu, Inventory playerInventory) {
        super(menu, playerInventory, Component.translatable("block.ftbeconomy.shop"));
    }

    @Override
    protected Optional<Button> createActionButton(Panel parent, TradeOffer offer) {
        return Optional.of(new SimpleButton(parent, Component.empty(), Icons.ADD, (b, mb) -> {
            int count = Screen.hasShiftDown() ? 5 : 1;
            new RequestUpdateBasket(offer.getOfferId(), count).sendToServer();
        }));
    }

    public static class Wrapper extends MenuScreenWrapper<ShopMenu> {
        public Wrapper(ShopMenu menu, Inventory playerInventory, Component title) {
            super(new ShopScreen(menu, playerInventory), menu, playerInventory, title);
        }
    }
}
