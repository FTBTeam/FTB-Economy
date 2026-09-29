package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.gui.widget.ShipmentWidget;
import dev.ftb.mods.ftbeconomy.client.util.DisplayOrder;
import dev.ftb.mods.ftbeconomy.net.RequestUpdateBasketMessage;
import dev.ftb.mods.ftbeconomy.net.RequestWithdrawOfferMessage;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.*;
import dev.ftb.mods.ftblibrary.ui.misc.CompactGridLayout;
import dev.ftb.mods.ftblibrary.ui.misc.NordColors;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public abstract class AbstractTradeDisplayScreen<BE extends AbstractEconomyBlockEntity, M extends AbstractEconomyMenu<BE>>
        extends AbstractEconomyScreen<BE,M>
        implements SyncListeningScreen
{
    private static final int LIST_WIDTH = 185;
    private static final int SCROLLBAR_WIDTH = 12;

    private static DisplayOrder displayOrder = DisplayOrder.AMOUNT_DESC;

    private final TradeListPanel tradeListPanel;
    private final PanelScrollBar scrollBar;
    private final RightSidePanel rightSidePanel;

    public AbstractTradeDisplayScreen(M menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);

        tradeListPanel = new TradeListPanel();
        rightSidePanel = new RightSidePanel();
        scrollBar = new PanelScrollBar(this, ScrollBar.Plane.VERTICAL, tradeListPanel);
    }

    @Override
    public boolean onInit() {
        setWidth(320);
        setHeight(getScreen().getGuiScaledHeight() * 3 / 4);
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

        tradeListPanel.setPosAndSize(8, getListTop(), getListWidth(), getListHeight());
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
        return height - 40;
    }

    @Override
    public void onDataSynced() {
        tradeListPanel.refreshWidgets();
    }

    protected abstract Optional<Button> createActionButton(Panel parent, TradeOffer offer);

    private class TradeListPanel extends Panel {
        private String offerFilter = "";
        private String askFilter = "";

        public TradeListPanel() {
            super(AbstractTradeDisplayScreen.this);
        }

        @Override
        public void addWidgets() {
            List<TradeElementPanel> entries = new ArrayList<>();

            SyncedResources.getOffers().values().forEach(offer -> {
                if (matchFilter(offer.offering(), offerFilter) && matchFilter(offer.asking(), askFilter)) {
                    entries.add(new TradeElementPanel(this, offer));
                }
            });

            addAll(entries.stream().sorted((e1, e2) -> compare(e1.offer, e2.offer)).toList());
        }

        private boolean matchFilter(TradeResourceBundle bundle, String filter) {
            if (filter.isEmpty()) return true;

            return bundle.getResources().stream()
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
                w.setX(4);
                w.setWidth(width - 10);
                w.setHeight(40);
                if (w instanceof Panel p) p.alignWidgets();
            });
            align(WidgetLayout.VERTICAL);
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
            AbstractTradeDisplayScreen.displayOrder = displayOrder;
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

        private class TradeElementPanel extends Panel {
            private final TradeOffer offer;
            private final BlankPanel infoPanel = new BlankPanel(this, "info_and_basket");
            private final BlankPanel rightPanel = new BlankPanel(this, "add_and_remove");
            private final BlankPanel offeringPanel = new BlankPanel(this, "offering");
            private final BlankPanel askingPanel = new BlankPanel(this, "asking");
            private Button actionButton;
            private Button delButton;

            public TradeElementPanel(TradeListPanel panel, TradeOffer offer) {
                super(panel);
                this.offer = offer;
            }

            private boolean shouldAddDelButton() {
                return isOwnShop() || menu.isServerShop() && Minecraft.getInstance().player.hasPermissions(2);
            }

            @Override
            public void addWidgets() {
                // info panel on the left
                int nInBasket = SyncedResources.getBasket().getOrDefault(offer, PurchasingAgent.BasketEntry.EMPTY).units();
                List<Component> tooltipLines = buildInfoTooltip(offer, nInBasket);

                infoPanel.add(new SimpleButton(infoPanel, Component.empty(), Icons.INFO, (b, mb) -> {}) {
                    @Override
                    public void addMouseOverText(TooltipList list) {
                        tooltipLines.forEach(list::add);
                    }
                });
                infoPanel.add(new SimpleButton(infoPanel, Component.empty(), Icon.getIcon(FTBEconomyAPI.id("textures/gui/basket1.png")), (b, mb) -> {}) {
                    @Override
                    public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
                        super.draw(graphics, theme, x, y, w, h);
                        if (nInBasket > 0) {
                            theme.drawString(graphics, String.valueOf(nInBasket), x + 5, y + 5, Color4I.GREEN, Theme.SHADOW);
                        }
                    }
                });

                // then the offering and asking panels
                offer.offering().getResources().forEach(s -> offeringPanel.add(new ShipmentWidget(offeringPanel,16, 16, s)));
                offer.asking().getResources().forEach(s -> askingPanel.add(new ShipmentWidget(askingPanel,16, 16, s)));

                // action button & delete button on the right
                createActionButton(rightPanel, offer).ifPresent(b -> {
                    actionButton = b;
                    rightPanel.add(actionButton);
                });
                if (shouldAddDelButton()) {
                    delButton = new SimpleButton(rightPanel, Component.empty(), Icons.REMOVE, (b, mb) -> requestWithdrawOffer(offer.getOfferId())) {
                        @Override
                        public void addMouseOverText(TooltipList list) {
                            list.add(Component.translatable("ftbeconomy.gui.withdraw_offer"));
                        }
                    };
                    rightPanel.add(delButton);
                } else {
                    delButton = null;
                }

                addAll(List.of(infoPanel, offeringPanel, askingPanel, rightPanel));
            }

            @Override
            public void alignWidgets() {
                infoPanel.getWidgets().forEach(w -> w.setSize(16, 16));
                infoPanel.setSize(20, 32);
                infoPanel.setY(4);
                infoPanel.align(WidgetLayout.VERTICAL);

                int h = offeringPanel.align(new CompactGridLayout(16));
                offeringPanel.setSize((width - 40) / 2, h + 1);
                offeringPanel.setY((height - h) / 2);

                h = askingPanel.align(new CompactGridLayout(16));
                askingPanel.setSize((width - 40) / 2, h + 1);
                askingPanel.setY((height - h) / 2);

                rightPanel.getWidgets().forEach(w -> w.setSize(16, 16));
                rightPanel.setSize(20, 32);
                rightPanel.align(WidgetLayout.VERTICAL);
                rightPanel.setY(4);

                align(new WidgetLayout.Horizontal(0, 2, 0));
            }

            @Override
            public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
                graphics.renderOutline(getX() - 2, getY() + 2, width + 4, height - 4, NordColors.POLAR_NIGHT_4.rgba());
                graphics.vLine(getX() + 18, getY() + 2, getY() + height - 3, NordColors.POLAR_NIGHT_1.rgba());
                graphics.vLine(getX() + 88, getY() + 2, getY() + height - 3, NordColors.POLAR_NIGHT_1.rgba());
                graphics.vLine(getX() + 158, getY() + 2, getY() + height - 3, NordColors.POLAR_NIGHT_1.rgba());
            }

            @NotNull
            private static List<Component> buildInfoTooltip(TradeOffer offer, int nInBasket) {
                List<Component> tooltipLines = new ArrayList<>();
                Component displayName = Component.literal(offer.getShop().getDisplayName()).withStyle(ChatFormatting.AQUA);
                tooltipLines.add(Component.translatable("ftbeconomy.gui.is_selling", displayName).withStyle(ChatFormatting.YELLOW));
                tooltipLines.addAll(offer.offering().getDisplayStrings());
                tooltipLines.add(Component.translatable("ftbeconomy.gui.in_return_for").withStyle(ChatFormatting.YELLOW));
                tooltipLines.addAll(offer.asking().getDisplayStrings());
                if (nInBasket > 0) {
                    tooltipLines.add(Component.empty());
                    tooltipLines.add(Component.literal(nInBasket + " units in Shopping Basket").withStyle(ChatFormatting.GREEN));
                }
                return tooltipLines;
            }
        }
    }

    private class RightSidePanel extends Panel {
        public RightSidePanel() {
            super(AbstractTradeDisplayScreen.this);
        }

        @Override
        public void addWidgets() {

        }

        @Override
        public void alignWidgets() {

        }
    }
}
