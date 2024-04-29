package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.gui.widget.IconWidget;
import dev.ftb.mods.ftbeconomy.client.gui.widget.ShipmentWidget;
import dev.ftb.mods.ftbeconomy.client.util.DisplayOrder;
import dev.ftb.mods.ftbeconomy.client.util.GuiUtil;
import dev.ftb.mods.ftbeconomy.net.RequestGUIChangeMessage;
import dev.ftb.mods.ftbeconomy.net.RequestGUIChangeMessage.OpenOp;
import dev.ftb.mods.ftbeconomy.net.RequestWithdrawOfferMessage;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.misc.NordColors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.layouts.*;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public abstract class AbstractTradeDisplayScreen<BE extends AbstractEconomyBlockEntity, M extends AbstractEconomyMenu<BE>>
        extends AbstractEconomyScreen<BE, M>
        implements SyncListeningScreen
{
    protected static final int ELEMENT_HEIGHT = 36;
    private static DisplayOrder displayOrder = DisplayOrder.AMOUNT_DESC; // remember across gui invocations

    private static final int LIST_WIDTH = 189;

    private TradeList tradeList;

    public AbstractTradeDisplayScreen(M containerMenu, Inventory inventory, Component component) {
        super(containerMenu, inventory, component);

        imageWidth = 320;
        imageHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight() * 3 / 4;

        menu.repositionSlots(imageWidth, imageHeight);
    }

    @Override
    protected void init() {
        super.init();

        tradeList = new TradeList(minecraft, getListWidth(), getListHeight(), getListTop(), topPos + 20 + getListHeight());
        tradeList.setLeftPos(leftPos + 8);
        tradeList.setRenderBackground(false);
        tradeList.setRenderTopAndBottom(false);
        addWidget(tradeList);

        StringWidget offering = addRenderableWidget(new StringWidget(73, font.lineHeight + 2, Component.translatable("ftbeconomy.misc.offering"), font))
                .setColor(NordColors.FROST_0.rgba()).alignCenter();
        offering.setPosition(leftPos + 32, topPos + 20);
        StringWidget asking = addRenderableWidget(new StringWidget(73, font.lineHeight + 2, Component.translatable("ftbeconomy.misc.asking"), font))
                .setColor(NordColors.FROST_0.rgba()).alignCenter();
        asking.setPosition(leftPos + 103, topPos + 20);

        GridLayout gridLayout = new GridLayout().rowSpacing(2);
        gridLayout.setPosition(leftPos + LIST_WIDTH + 22, getListTop());

        gridLayout.addChild(new StringWidget(Component.literal("Filter: offering"), font), 0, 0);
        EditBox searchBoxOffer;
        gridLayout.addChild(searchBoxOffer = new EditBox(font, 0, 0, 100, font.lineHeight + 2, Component.empty()), 1, 0);

        gridLayout.addChild(new SpacerElement(1, 2), 2, 0);

        gridLayout.addChild(new StringWidget(Component.literal("Filter: asking"), font), 3, 0);
        EditBox searchBoxAsk;
        gridLayout.addChild(searchBoxAsk = new EditBox(font, 0, 0, 100, font.lineHeight + 2, Component.empty()), 4, 0);

        gridLayout.addChild(new SpacerElement(1, 5), 6, 0);

        gridLayout.addChild(CycleButton.builder(DisplayOrder::getDisplayName)
                .withValues(DisplayOrder.values())
                .withInitialValue(displayOrder)
                .create(0, 0, 100, font.lineHeight + 8,
                        Component.translatable("ftbeconomy.gui.display_order"),
                        (btn, val) -> tradeList.setDisplayOrder(val)
                ), 7, 0
        );

        gridLayout.arrangeElements();
        gridLayout.visitWidgets(this::addRenderableWidget);

        boolean shouldAddOfferButton = isOwnShop() || getMenu().isServerShop() && minecraft.player.hasPermissions(2);
        boolean shouldAddCheckoutButton = true; // !isOwnShop();

        if (shouldAddOfferButton) {
            Button addOfferButton = TextAndImageButton.builder(Component.translatable("ftbeconomy.gui.add_trade"), b -> requestOpenScreen(OpenOp.OPEN_ADD_TRADE))
                    .build();
            addOfferButton.setPosition(leftPos + LIST_WIDTH + 22, topPos + imageHeight - 24);
            addOfferButton.setWidth(imageWidth - LIST_WIDTH - 28);
            addRenderableWidget(addOfferButton);
        }
        if (shouldAddCheckoutButton) {
            Button basketButton = Button.builder(Component.translatable("ftbeconomy.gui.checkout"), b -> requestOpenScreen(OpenOp.OPEN_CHECKOUT))
                    .build();
            basketButton.setPosition(leftPos + LIST_WIDTH + 22, topPos + imageHeight - (shouldAddOfferButton ? 48 : 24));
            basketButton.setWidth(imageWidth - LIST_WIDTH - 28);
            addRenderableWidget(basketButton);
        }

        searchBoxOffer.setResponder(tradeList::onOfferFilterChanged);
        searchBoxAsk.setResponder(tradeList::onAskFilterChanged);
    }

    private void requestOpenScreen(OpenOp op) {
        new RequestGUIChangeMessage(getMenu().getBlockEntityPos(), op).sendToServer();
    }

    private boolean isOwnShop() {
        return minecraft.player.getUUID().equals(getMenu().getShopOwnerId());
    }

    @Override
    protected AbstractSelectionList<?> getList() {
        return tradeList;
    }

    @Override
    protected int getListWidth() {
        return LIST_WIDTH;
    }

    @Override
    protected int getListHeight() {
        return imageHeight - (getListTop() - topPos) - 5;
    }

    @Override
    protected int getListTop() {
        return super.getListTop() + font.lineHeight + 2;  // space to draw "Asking" & "Offering" labels
    }

    @Override
    public void onDataSynced() {
        tradeList.addChildren();
    }

    protected abstract AbstractWidget createActionButton(TradeOffer offer);

    private class TradeList extends AbstractSelectionList<TradeList.TradeElement> {
        private String offerFilter = "";
        private String askFilter = "";

        public TradeList(Minecraft minecraft, int width, int height, int top, int bottom) {
            super(minecraft, width, height, top, bottom, ELEMENT_HEIGHT);

            addChildren();
        }

        private void addChildren() {
            List<TradeElement> entries = new ArrayList<>();

            SyncedResources.getOffers().values().forEach(offer -> {
                if (matchFilter(offer.offering(), offerFilter) && matchFilter(offer.asking(), askFilter)) {
                    entries.add(new TradeElement(offer));
                }
            });

            children().clear();
            children().addAll(entries.stream().sorted().toList());
        }

        private boolean matchFilter(TradeResourceBundle bundle, String filter) {
            if (filter.isEmpty()) return true;

            return bundle.getResources().stream()
                    .anyMatch(shipment -> shipment.key().getDescription().getString().toLowerCase(Locale.ROOT).contains(filter));
        }

        @Override
        public void updateNarration(NarrationElementOutput narrationElementOutput) {
        }

        @Override
        public int getRowWidth() {
            return getListWidth();
        }

        @Override
        protected int getScrollbarPosition() {
            return leftPos + width + 8;
        }

        private void onOfferFilterChanged(String filter) {
            this.offerFilter = filter.toLowerCase(Locale.ROOT);
            addChildren();
        }

        private void onAskFilterChanged(String filter) {
            this.askFilter = filter.toLowerCase(Locale.ROOT);
            addChildren();
        }

        public void setDisplayOrder(DisplayOrder displayOrder) {
            AbstractTradeDisplayScreen.displayOrder = displayOrder;
            addChildren();
        }


        private void requestWithdrawOffer(long offerId) {
            if (Screen.hasShiftDown()) {
                new RequestWithdrawOfferMessage(offerId, Screen.hasControlDown()).sendToServer();
            }
        }

        public class TradeElement extends Entry<TradeElement> implements Comparable<TradeElement> {
            private final GridLayout gridLayout;
            private final List<AbstractWidget> children = new ArrayList<>();
            private final AbstractWidget actionButton;
            private final AbstractWidget delButton;

            private TradeElement(TradeOffer offer) {
                this.gridLayout = new GridLayout();

                int nInBasket = SyncedResources.getBasket().getOrDefault(offer, PurchasingAgent.BasketEntry.EMPTY).units();

                List<Component> tooltipLines = buildInfoTooltip(offer, nInBasket);

                GridLayout leftPanel = new GridLayout();
                ImageButton infoButton = leftPanel.addChild(GuiUtil.make16x16ImageButton(Textures.INFO, b -> {}), 0, 0,  LayoutSettings.defaults().alignHorizontallyCenter());
                infoButton.setTooltip(Tooltip.create(MiscUtil.multilineComponent(tooltipLines)));
                if (nInBasket > 0) {
                    leftPanel.addChild(new IconWidget(16, 16, Icon.getIcon(Textures.BASKET1).withTint(NordColors.POLAR_NIGHT_4)), 1, 0, LayoutSettings.defaults().alignHorizontallyCenter());
                }
                Component basketCount = nInBasket == 0 ? Component.empty() : Component.literal(String.valueOf(nInBasket)).withStyle(ChatFormatting.GREEN);
                leftPanel.addChild(new StringWidget(22, 16, basketCount, font), 1, 0);
                gridLayout.addChild(leftPanel, 0, 0, LayoutSettings.defaults().alignVerticallyMiddle().paddingTop(1));

                FrameLayout offeringGrid = new FrameLayout().setMinWidth(73);
                LinearLayout l1 = offeringGrid.addChild(new LinearLayout(offer.offering().getResources().size() * 17, 20, LinearLayout.Orientation.HORIZONTAL));
                offer.offering().getResources().forEach(s -> l1.addChild(new ShipmentWidget(16, 16, s, font)));

                FrameLayout askingGrid = new FrameLayout().setMinWidth(73);
                LinearLayout l2 = askingGrid.addChild(new LinearLayout(offer.asking().getResources().size() * 17, 20, LinearLayout.Orientation.HORIZONTAL));
                offer.asking().getResources().forEach(s -> l2.addChild(new ShipmentWidget(16, 16, s, font)));

                gridLayout.addChild(offeringGrid, 0, 1, LayoutSettings.defaults().alignVerticallyMiddle());
                gridLayout.addChild(askingGrid, 0, 2, LayoutSettings.defaults().alignVerticallyMiddle());

                LinearLayout rightPanel = gridLayout.addChild(new LinearLayout(20, 32, LinearLayout.Orientation.VERTICAL), 0, 3);

                this.actionButton = createActionButton(offer);
                if (actionButton != null) {
                    rightPanel.addChild(actionButton);
                }
                if (shouldAddDelButton()) {
                    delButton = rightPanel.addChild(GuiUtil.make16x16ImageButton(Textures.REMOVE, b -> requestWithdrawOffer(offer.getOfferId())));
                    delButton.setTooltip(Tooltip.create(Component.translatable("ftbeconomy.gui.withdraw_offer")));
                } else {
                    delButton = null;
                }

                gridLayout.arrangeElements();

                gridLayout.visitWidgets(children::add);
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

            private boolean shouldAddDelButton() {
                return isOwnShop() || getMenu().isServerShop() && minecraft.player.hasPermissions(2);
            }

            @Override
            public boolean mouseClicked(double x, double y, int button) {
                if (actionButton != null) {
                    actionButton.mouseClicked(x, y, button);
                }
                if (delButton != null) {
                    delButton.mouseClicked(x, y, button);
                }
                return true;
            }

            @Override
            public void renderBack(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
                guiGraphics.renderOutline(left - 2, top - 2, width - 1, ELEMENT_HEIGHT + 1, NordColors.POLAR_NIGHT_4.rgba());
                guiGraphics.vLine(left + 22, top - 2, top + ELEMENT_HEIGHT - 2, NordColors.POLAR_NIGHT_1.rgba());
                guiGraphics.vLine(left + 93, top - 2, top + ELEMENT_HEIGHT - 2, NordColors.POLAR_NIGHT_1.rgba());
                guiGraphics.vLine(left + 166, top - 2, top + ELEMENT_HEIGHT - 2, NordColors.POLAR_NIGHT_1.rgba());
            }

            @Override
            public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
                gridLayout.setPosition(left, top);
                children.forEach(w -> w.render(guiGraphics, mouseX, mouseY, partialTick));
            }

            @Override
            public int compareTo(@NotNull TradeElement tradeElement) {
                return 0;
            }
        }
    }
}
