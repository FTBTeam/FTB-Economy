package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.gui.widget.TradeOfferWidget;
import dev.ftb.mods.ftbeconomy.client.util.DisplayOrder;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyServerConfig;
import dev.ftb.mods.ftbeconomy.net.RequestUpdateOfferMessage;
import dev.ftb.mods.ftbeconomy.net.RequestWithdrawOfferMessage;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ShopBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import dev.ftb.mods.ftbeconomy.shop.TradeOfferImpl;
import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ShopScreen extends AbstractEconomyScreen<ShopBlockEntity, ShopMenu> implements SyncListeningScreen {
    private static final int SCROLLBAR_WIDTH = 12;
    public static final int OFFER_WIDGET_INSET = 2;

    private static boolean shopEditMode = false;
    private static DisplayOrder displayOrder = DisplayOrder.AMOUNT_DESC;

    private final TradeListPanel tradeListPanel;
    private final PanelScrollBar scrollBar;
    private final RightSidePanel rightSidePanel;
    private final EditToggleButton editToggleButton;
    private boolean hasBasket;

    public ShopScreen(ShopMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);

        tradeListPanel = new TradeListPanel();
        rightSidePanel = new RightSidePanel();
        scrollBar = new PanelScrollBar(this, ScrollBar.Plane.VERTICAL, tradeListPanel);
        editToggleButton = new EditToggleButton(this);
    }

    @Override
    public boolean onInit() {
        setSize(Math.min(MAX_SCREEN_WIDTH, getWindow().getGuiScaledWidth() * 3 / 4), getWindow().getGuiScaledHeight() * 3 / 4);
        return true;
    }

    @Override
    public void addWidgets() {
        super.addWidgets();

        addAll(tradeListPanel, scrollBar, rightSidePanel);
        if (shouldShowShopSelector() || isOwnShop()) {
            add(editToggleButton);
        }
    }

    @Override
    public void alignWidgets() {
        super.alignWidgets();

        tradeListPanel.setPosAndSize(5, getListTop(), getListWidth(), getListHeight());
        tradeListPanel.alignWidgets();

        scrollBar.setPosAndSize(tradeListPanel.getPosX() + tradeListPanel.getWidth() - SCROLLBAR_WIDTH,
                tradeListPanel.getPosY(), SCROLLBAR_WIDTH, tradeListPanel.getHeight());

        int rx = tradeListPanel.posX + tradeListPanel.width + 5;
        rightSidePanel.setPosAndSize(rx, getListTop(), 125, getListHeight());
        rightSidePanel.alignWidgets();

        editToggleButton.setPosAndSize(width - 18, 2, 16, 16);
    }

    @Override
    public void tick() {
        super.tick();

        int prevWidth = tradeListPanel.width;
        int newWidth = (scrollBar.shouldDraw() ? getListWidth() - SCROLLBAR_WIDTH : getListWidth());
        if (prevWidth != newWidth) {
            tradeListPanel.setWidth(newWidth);
            tradeListPanel.alignWidgets();
        }
    }

    @Override
    protected int getListWidth() {
        return getWidth() - 125 - 10;
    }

    @Override
    protected int getListHeight() {
        return height - getListTop() - 4;
    }

    @Override
    public void onDataSynced() {
        tradeListPanel.refreshWidgets();
    }

    private class TradeListPanel extends Panel {
        private String filter = "";

        public TradeListPanel() {
            super(ShopScreen.this);
        }

        @Override
        public void addWidgets() {
            List<TradeOfferWidget> entries = new ArrayList<>();

            Player player = Minecraft.getInstance().player;
            SyncedResources.getCurrentShopOffers().forEach(offer -> {
                if ((shopEditMode || offer.isGameStageOK(player)) && (matchFilter(offer.offering(), filter) || matchFilter(offer.asking(), filter))) {
                    TradeOfferWidget tw = shopEditMode ?
                            new TradeOfferWidget(this, offer, this::editOffer, this::requestWithdrawOffer) :
                            new TradeOfferWidget(this, offer);
                    entries.add(tw);
                }
            });

            addAll(entries.stream().sorted((e1, e2) -> compare(e1.getOffer(), e2.getOffer())).toList());
        }

        @Override
        public void refreshWidgets() {
            double sy = getScrollY();
            super.refreshWidgets();
            setScrollY(sy);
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
                w.setSize(width - OFFER_WIDGET_INSET * 2, 30);
                w.setX(OFFER_WIDGET_INSET);
                if (w instanceof Panel p) p.alignWidgets();
            });
            align(new WidgetLayout.Vertical(2, 2, 2));

            hasBasket = SyncedResources.getBasket().keySet().stream()
                    .anyMatch(offer -> offer.getShopId().equals(menu.getShopId()));

            setScrollY(0);
        }

        public void setDisplayOrder(DisplayOrder displayOrder) {
            ShopScreen.displayOrder = displayOrder;
            refreshWidgets();
        }

        private void editOffer(TradeOffer offer) {
            TradeOfferEditorModal.open(ShopScreen.this, offer,
                    updated -> PacketDistributor.sendToServer(new RequestUpdateOfferMessage(updated)));
        }

        private void requestWithdrawOffer(long offerId) {
            if (Screen.hasShiftDown()) {
                PacketDistributor.sendToServer(new RequestWithdrawOfferMessage(offerId, Screen.hasControlDown()));
            }
        }

        public void onFilterChanged(String filter) {
            this.filter = filter;
            refreshWidgets();
        }
    }

    private class RightSidePanel extends Panel {
        private final Button checkoutButton;
        private final Button addOfferButton;
        private final TextBox searchBox;

        public RightSidePanel() {
            super(ShopScreen.this);

            checkoutButton = Button.builder(this, b -> CheckoutModal.open(ShopScreen.this, menu.getShopId()))
                    .withLabel(Component.translatable("ftbeconomy.gui.checkout"))
                    .withIcon(Icons.RIGHT)
                    .enabledWhen(() -> hasBasket)
                    .build();

            searchBox = new TextBox(this) {
                @Override
                public void onTextChanged() {
                    tradeListPanel.onFilterChanged(getText());
                }
            };
            searchBox.ghostText = "Search";

            addOfferButton = Button.builder(this, btn -> openTradeCreationPanel())
                    .withLabel(Component.translatable("ftbeconomy.gui.add_trade"))
                    .withIcon(Icons.ADD)
                    .enabledWhen(this::validateTradeOfferAddition)
                    .withExtraTooltipLines(lines -> {
                        if (!validateTradeOfferAddition()) {
                            lines.add(Component.translatable("ftbeconomy.gui.max_trade_offers_reached").withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
                        }
                    })
                    .build();
        }

        private boolean validateTradeOfferAddition() {
            return menu.getConnectedShop().map(shop ->
                    SyncedResources.getCurrentShopOffers().size() < FTBEconomyServerConfig.getMaxTradeOffers(menu.isServerShop())
            ).orElse(false);
        }

        @Override
        public void addWidgets() {
            add(new TextField(this).setText(Component.translatable("ftbeconomy.gui.filter")));
            add(searchBox);
            if (shopEditMode && (shouldShowShopSelector() || isOwnShop())) {
                add(new VerticalSpaceWidget(this,5));
                add(addOfferButton);
            }
            add(checkoutButton);
        }

        @Override
        public void alignWidgets() {
            int w = Math.min(100, width);

            align(new WidgetLayout.Vertical(0, 2, 0));
            searchBox.setPosAndSize(5, searchBox.getPosY(), w - 5, getTheme().getFontHeight() + 4);
            checkoutButton.setPosAndSize(0, height - checkoutButton.height - 5, checkoutButton.width, checkoutButton.height);
        }

        private void openTradeCreationPanel() {
            TradeOfferImpl newOffer = TradeOfferImpl.createClientside(0L, menu.getShopId(),
                    TradeResourceBundle.of(), TradeResourceBundle.of(),
                    false,
                    ""
            );
            TradeOfferEditorModal.open(ShopScreen.this, newOffer,
                    updated -> PacketDistributor.sendToServer(new RequestUpdateOfferMessage(updated)));
        }
    }

    private class EditToggleButton extends SimpleButton {
        private final Icon editIcon, editGrayIcon;

        public EditToggleButton(Panel panel) {
            super(panel, Component.literal("Toggle Offer Editing"), Icon.getIcon(Textures.EDIT_GRAY), (b, mb) -> {
                shopEditMode = !shopEditMode;
                tradeListPanel.refreshWidgets();
                rightSidePanel.refreshWidgets();
            });

            editIcon = Icon.getIcon(Textures.EDIT);
            editGrayIcon = Icon.getIcon(Textures.EDIT_GRAY);
        }

        @Override
        public void drawIcon(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
            if (shopEditMode) {
                editIcon.draw(graphics, x, y, w, h);
            } else {
                editGrayIcon.draw(graphics, x, y, w, h);
            }
        }
    }

    public static class Wrapper extends MenuScreenWrapper<ShopMenu> {
        public Wrapper(ShopMenu menu, Inventory playerInventory, Component title) {
            super(new ShopScreen(menu, playerInventory, Component.translatable("block.ftbeconomy.shop")), menu, playerInventory, title);
        }
    }
}
