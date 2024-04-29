package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.gui.widget.CustomStringWidget;
import dev.ftb.mods.ftbeconomy.client.gui.widget.ShipmentWidget;
import dev.ftb.mods.ftbeconomy.client.util.GuiUtil;
import dev.ftb.mods.ftbeconomy.net.PlaceOrderMessage;
import dev.ftb.mods.ftbeconomy.net.RequestGUIChangeMessage;
import dev.ftb.mods.ftbeconomy.net.RequestUpdateBasket;
import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.ui.misc.NordColors;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.mutable.MutableBoolean;

import java.util.*;

public class CheckoutScreen extends Screen implements SyncListeningScreen {
    private final BlockPos pos;
    private BasketList basketList;
    private Rect2i panelRect, listRect;
    private Button placeOrder;
    private Component problem = null;
    private int problemTimer = 0;
    private final Set<TradeOffer> offers;

    public CheckoutScreen(BlockPos pos) {
        super(Component.translatable("ftbeconomy.gui.checkout"));

        this.pos = pos;
        this.offers = new HashSet<>(SyncedResources.getBasket().keySet());
    }

    @Override
    protected void init() {
        super.init();

        int listWidth = 189;
        int listHeight = height * 2 / 3;
        int panelWidth = listWidth + 15;
        int panelHeight = listHeight + 45;
        panelRect = new Rect2i((width - panelWidth) / 2, (height - panelHeight) / 2, panelWidth, panelHeight);
        listRect = new Rect2i(panelRect.getX() + 8, panelRect.getY() + 20, listWidth, listHeight);

        LinearLayout bottomPanel = new LinearLayout(panelRect.getX() + 10, panelRect.getY() + panelRect.getHeight() - 21,
                panelWidth - 20, 20, LinearLayout.Orientation.HORIZONTAL);
        placeOrder = bottomPanel.addChild(Button.builder(Component.translatable("ftbeconomy.gui.place_order"), b -> placeOrder()).size(80, 16).build());
        bottomPanel.addChild(Button.builder(CommonComponents.GUI_BACK, b -> onClose()).size(80, 16).build());
        bottomPanel.arrangeElements();
        bottomPanel.visitWidgets(this::addRenderableWidget);

        basketList = new BasketList(minecraft, listWidth, listHeight, listRect.getY(), listRect.getY() + listHeight);
        basketList.setLeftPos(panelRect.getX() + 5);
        basketList.setRenderBackground(false);
        basketList.setRenderTopAndBottom(false);

        addRenderableWidget(new StringWidget(getTitle(), font).setColor(NordColors.SNOW_STORM_0.rgba()))
                .setPosition(panelRect.getX() + 5, panelRect.getY() + 5);

        addWidget(basketList);
    }

    private void placeOrder() {
        new PlaceOrderMessage(pos).sendToServer();

        onClose();
    }

    @Override
    public void onClose() {
        new RequestGUIChangeMessage(pos, RequestGUIChangeMessage.OpenOp.REOPEN_ORIGINAL).sendToServer();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        GuiUtil.drawBackground(guiGraphics, panelRect);
        GuiUtil.drawPanel(guiGraphics, listRect,
                NordColors.POLAR_NIGHT_0.rgba(), NordColors.POLAR_NIGHT_0.rgba(), GuiUtil.BorderStyle.INSET, 1);

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (basketList != null) {
            basketList.render(guiGraphics, mouseX, mouseY, partialTick);
        }

        if (problem != null) {
            int w = font.width(problem);
            guiGraphics.drawString(font, problem, (panelRect.getWidth() - w) / 2, - font.lineHeight - 2, NordColors.ORANGE.rgb());
        }
    }

    private void adjustBasket(TradeOffer offer, int adjust) {
        if (offers.contains(offer)) {
            PurchasingAgent.BasketEntry entry = SyncedResources.getBasket().getOrDefault(offer, new PurchasingAgent.BasketEntry(0L, 0));
            PurchasingAgent.BasketEntry newEntry = entry.add(Util.getEpochMillis(), adjust);
            if (newEntry.units() != entry.units()) {
                new RequestUpdateBasket(offer.getOfferId(), newEntry.units() - entry.units()).sendToServer();
            }
        }
    }

    @Override
    public void onDataSynced() {
        basketList.addChildren();
    }

    @Override
    public void notifyProblem(Component problem) {
        this.problem = problem;
        problemTimer = 60;
    }

    @Override
    public void tick() {
        if (problemTimer > 0 && problem != null && --problemTimer == 0) {
            problem = null;
        }
    }

    private class BasketList extends AbstractSelectionList<BasketList.BasketElement> {
        public BasketList(Minecraft minecraft, int width, int height, int top, int bottom) {
            super(minecraft, width, height, top, bottom, AbstractTradeDisplayScreen.ELEMENT_HEIGHT);

            addChildren();
        }

        private void addChildren() {
            children().clear();
            Map<TradeOffer, PurchasingAgent.BasketEntry> basket = SyncedResources.getBasket();
            MutableBoolean active = new MutableBoolean(false);

            offers.forEach(offer -> {
                if (basket.containsKey(offer)) {
                    PurchasingAgent.BasketEntry entry = basket.get(offer);
                    children().add(new BasketElement(offer, entry));
                    if (entry.units() > 0) active.setTrue();
                } else {
                    children().add(new BasketElement(offer, new PurchasingAgent.BasketEntry(0L, 0)));
                }
            });

            placeOrder.active = active.booleanValue();
        }

        @Override
        public int getRowWidth() {
            return 189;
        }

        @Override
        protected int getScrollbarPosition() {
            return this.x1 + 8;
        }

        @Override
        public void updateNarration(NarrationElementOutput output) {
        }

        private class BasketElement extends AbstractSelectionList.Entry<BasketElement> {
            private final GridLayout gridLayout;
            private final List<AbstractWidget> children = new ArrayList<>();
            private final ImageButton up, down;

            public BasketElement(TradeOffer offer, PurchasingAgent.BasketEntry entry) {
                this.gridLayout = new GridLayout();

                GridLayout leftPanel = new GridLayout();
                up = leftPanel.addChild(GuiUtil.make16x16ImageButton(Textures.UP_ARROW, b -> adjustBasket(offer, 1)), 0, 0);
                down = leftPanel.addChild(GuiUtil.make16x16ImageButton(Textures.DOWN_ARROW, b -> adjustBasket(offer, -1)), 1, 0);
                leftPanel.addChild(new CustomStringWidget(Component.literal(Integer.toString(entry.units())).withStyle(ChatFormatting.GREEN), font), 0, 1, 2, 1,
                        LayoutSettings.defaults().alignVerticallyMiddle().paddingLeft(5));

                FrameLayout offeringGrid = new FrameLayout().setMinWidth(73);
                LinearLayout l1 = offeringGrid.addChild(new LinearLayout(offer.offering().getResources().size() * 17, 20, LinearLayout.Orientation.HORIZONTAL));
                offer.offering().getResources().forEach(s -> l1.addChild(new ShipmentWidget(16, 16, s, font)));

                FrameLayout askingGrid = new FrameLayout().setMinWidth(73);
                LinearLayout l2 = askingGrid.addChild(new LinearLayout(offer.asking().getResources().size() * 17, 20, LinearLayout.Orientation.HORIZONTAL));
                offer.asking().getResources().forEach(s -> l2.addChild(new ShipmentWidget(16, 16, s, font)));

                gridLayout.addChild(leftPanel, 0, 0, LayoutSettings.defaults().paddingLeft(2));
                gridLayout.addChild(offeringGrid, 0, 1, LayoutSettings.defaults().alignVerticallyMiddle());
                gridLayout.addChild(askingGrid, 0, 2, LayoutSettings.defaults().alignVerticallyMiddle());

                gridLayout.arrangeElements();
                gridLayout.visitWidgets(children::add);
            }

            @Override
            public void renderBack(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
                guiGraphics.hLine(left + 2, left + width - 5, top + height, NordColors.POLAR_NIGHT_1.rgba());
            }

            @Override
            public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
                gridLayout.setPosition(left, top);

                children.forEach(w -> w.render(guiGraphics, mouseX, mouseY, partialTick));
            }

            @Override
            public boolean mouseClicked(double x, double y, int button) {
                return up.mouseClicked(x, y, button) || down.mouseClicked(x, y, button);
            }
        }
    }
}
