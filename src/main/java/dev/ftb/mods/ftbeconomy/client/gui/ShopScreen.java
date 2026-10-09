package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.gui.widget.TradeOfferWidget;
import dev.ftb.mods.ftbeconomy.client.util.DisplayOrder;
import dev.ftb.mods.ftbeconomy.net.RequestUpdateBasketMessage;
import dev.ftb.mods.ftbeconomy.net.RequestWithdrawOfferMessage;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ShopBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.*;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ShopScreen extends AbstractEconomyScreen<ShopBlockEntity, ShopMenu> implements SyncListeningScreen {
    private static final int LIST_WIDTH = 225;
    private static final int SCROLLBAR_WIDTH = 12;
    public static final int OFFER_WIDGET_INSET = 4;

    private static DisplayOrder displayOrder = DisplayOrder.AMOUNT_DESC;

    private final TradeListPanel tradeListPanel;
    private final PanelScrollBar scrollBar;
    private final RightSidePanel rightSidePanel;
    private boolean hasBasket;

    public ShopScreen(ShopMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);

        tradeListPanel = new TradeListPanel();
        rightSidePanel = new RightSidePanel();
        scrollBar = new PanelScrollBar(this, ScrollBar.Plane.VERTICAL, tradeListPanel);
    }

    @Override
    public boolean onInit() {
        setWidth(320);
        setHeight(getWindow().getGuiScaledHeight() * 3 / 4);
        return true;
    }

    @Override
    public void addWidgets() {
        super.addWidgets();

        add(tradeListPanel);
        add(scrollBar);
        add(rightSidePanel);
    }

    @Override
    public void alignWidgets() {
        super.alignWidgets();

        tradeListPanel.setPosAndSize(5, getListTop(), getListWidth(), getListHeight());
        tradeListPanel.alignWidgets();

        scrollBar.setPosAndSize(tradeListPanel.getPosX() + LIST_WIDTH - SCROLLBAR_WIDTH,
                tradeListPanel.getPosY(), SCROLLBAR_WIDTH, tradeListPanel.getHeight());

        int rx = tradeListPanel.posX + tradeListPanel.width + 5;
        int rw = width - rx - 5;
        rightSidePanel.setPosAndSize(rx, getListTop(), rw, getListHeight());
        rightSidePanel.alignWidgets();
    }

    @Override
    protected int getListWidth() {
        return LIST_WIDTH;
    }

    @Override
    protected int getListHeight() {
        return height - getListTop() - 5;
    }

    @Override
    public void onDataSynced() {
        tradeListPanel.refreshWidgets();
    }

    private class TradeListPanel extends Panel {
        private String offerFilter = "";
        private String askFilter = "";

        public TradeListPanel() {
            super(ShopScreen.this);
        }

        @Override
        public void addWidgets() {
            List<TradeOfferWidget> entries = new ArrayList<>();

            SyncedResources.getOffers().values().forEach(offer -> {
                if (matchFilter(offer.offering(), offerFilter) && matchFilter(offer.asking(), askFilter)) {
                    entries.add(new TradeOfferWidget(this, offer, LIST_WIDTH - OFFER_WIDGET_INSET * 2));
                }
            });

            addAll(entries.stream().sorted((e1, e2) -> compare(e1.getOffer(), e2.getOffer())).toList());
        }

        private boolean matchFilter(TradeResourceBundle bundle, String filter) {
            if (filter.isEmpty()) return true;

            return bundle.shipments().stream()
                    .anyMatch(shipment -> shipment.resource().getDescription().getString().toLowerCase(Locale.ROOT).contains(filter));
        }

        private int compare(TradeOffer s1, TradeOffer s2) {
            // TODO trade offer comparison
            return 0;
//            return switch (displayOrder) {
//                case AMOUNT_ASC -> AMOUNT_THEN_NAME.compare(s1, s2);
//                case AMOUNT_DESC -> AMOUNT_THEN_NAME.compare(s2, s1);
//                case NAME_ASC -> NAME_THEN_AMOUNT.compare(s1, s2);
//                case NAME_DESC -> NAME_THEN_AMOUNT.compare(s2, s1);
//            };
        }

        @Override
        public void alignWidgets() {
            getWidgets().forEach(w -> {
                w.setX(OFFER_WIDGET_INSET);
                if (w instanceof Panel p) p.alignWidgets();
            });
            align(new WidgetLayout.Vertical(4, 2, 4));

            hasBasket = SyncedResources.getBasket().keySet().stream()
                    .anyMatch(offer -> offer.getShopId().equals(menu.getShopId()));
        }

        private void onOfferFilterChanged(String filter) {
            this.offerFilter = filter.toLowerCase(Locale.ROOT);
            refreshWidgets();
        }

        private void onAskFilterChanged(String filter) {
            this.askFilter = filter.toLowerCase(Locale.ROOT);
            refreshWidgets();
        }

        public void setDisplayOrder(DisplayOrder displayOrder) {
            ShopScreen.displayOrder = displayOrder;
            refreshWidgets();
        }

        private void requestWithdrawOffer(long offerId) {
            if (Screen.hasShiftDown()) {
                PacketDistributor.sendToServer(new RequestWithdrawOfferMessage(offerId, Screen.hasControlDown()));
            } else {
                int count = -1;
                PacketDistributor.sendToServer(new RequestUpdateBasketMessage(offerId, count));
            }
        }
    }

    private class RightSidePanel extends Panel {
        private final Button checkoutButton;

        public RightSidePanel() {
            super(ShopScreen.this);

            checkoutButton = new SimpleTextButton(this, Component.literal("Checkout..."), Icons.RIGHT) {
                @Override
                public void onClicked(MouseButton mouseButton) {
                    if (hasBasket) {
                        playClickSound();
                        CheckoutModalPanel.open(ShopScreen.this, menu.getShopId());
                    }
                }

                @Override
                public boolean isEnabled() {
                    return hasBasket;
                }

                @Override
                public WidgetType getWidgetType() {
                    return isEnabled() ? super.getWidgetType() : WidgetType.DISABLED;
                }
            };
        }

        @Override
        public void addWidgets() {
            add(checkoutButton);
        }

        @Override
        public void alignWidgets() {
            checkoutButton.setPosAndSize(5, height - checkoutButton.height - 5, width - 10, checkoutButton.height);
        }
    }

    public static class Wrapper extends MenuScreenWrapper<ShopMenu> {
        public Wrapper(ShopMenu menu, Inventory playerInventory, Component title) {
            super(new ShopScreen(menu, playerInventory, Component.translatable("block.ftbeconomy.shop")), menu, playerInventory, title);
        }
    }
}
