package dev.ftb.mods.ftbeconomy.client.gui.widget;

import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent.BasketEntry;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.gui.AbstractEconomyScreen;
import dev.ftb.mods.ftbeconomy.client.util.GuiUtil;
import dev.ftb.mods.ftbeconomy.net.RequestUpdateBasketMessage;
import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.*;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftblibrary.ui.misc.NordColors;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import dev.ftb.mods.ftblibrary.util.client.ClientUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.LongConsumer;

public class TradeOfferWidget extends Panel {
    private final TradeOffer offer;
    private final boolean editMode;
    private final Button basketButton;
    private final Button addButton;
    private final Button removeButton;
    private final Button editButton;
    private final Widget withdrawButton;
    private final List<Widget> offering = new ArrayList<>();
    private final List<Widget> asking = new ArrayList<>();

    private static final int BUTTON_SIZE = 12;
    private static final int ADJUST_BUTTON_SIZE = 12;
    private static final int ARROW_WIDTH = 16;

    public TradeOfferWidget(Panel panel, TradeOffer offer) {
        this(panel, offer, id -> {}, id -> {}, false);
    }

    public TradeOfferWidget(Panel panel, TradeOffer offer, Consumer<TradeOffer> editCallback, LongConsumer withdrawCallback) {
        this (panel, offer, editCallback, withdrawCallback, true);
    }

    private TradeOfferWidget(Panel panel, TradeOffer offer, Consumer<TradeOffer> editCallback, LongConsumer withdrawCallback, boolean editMode) {
        super(panel);

        this.offer = offer;
        this.editMode = editMode;

        basketButton = new BasketButton(this);
        addButton = Button.builder(this, b -> doAdjustment(true))
                .withIcon(Icon.getIcon(Textures.UP_ARROW))
                .build();
        removeButton = Button.builder(this, b -> doAdjustment(false))
                .withIcon(Icon.getIcon(Textures.DOWN_ARROW))
                .withDisabledIcon(Icon.getIcon(Textures.DOWN_ARROW).combineWith(Color4I.BLACK.withAlpha(128)))
                .enabledWhen(() -> SyncedResources.getBasket().getOrDefault(offer, BasketEntry.EMPTY).units() > 0)
                .build();
        editButton = new SimpleButton(this, Component.translatable("ftbeconomy.gui.edit"), Icon.getIcon(Textures.EDIT),
                (b, mb) -> editCallback.accept(offer));
        withdrawButton = new SimpleButton(this, Component.translatable("ftbeconomy.gui.withdraw_offer"), Icon.getIcon(Textures.REMOVE),
                (b, mb) -> withdrawCallback.accept(offer.getOfferId()));
    }

    private void doAdjustment(boolean adding) {
        int count = Screen.hasShiftDown() ? 5 : 1;
        if (!adding) count = -count;
        PacketDistributor.sendToServer(new RequestUpdateBasketMessage(offer.getOfferId(), count));
    }

    public TradeOffer getOffer() {
        return offer;
    }

    @Override
    public void addWidgets() {
        add(basketButton);
        addAll(editMode ? List.of(editButton, withdrawButton) : List.of(addButton, removeButton));

        offer.offering().shipments().forEach(s -> offering.add(new ShipmentWidget(this, s)
                .withInfiniteStock(offer.isInfiniteOffer())
                .withStore(SyncedResources.getStore(Shop.StoreType.STOCK))));  // so GUI can show remaining stock
        addAll(offering);

        offer.asking().shipments().forEach(s -> asking.add(new ShipmentWidget(this, s)));
        addAll(asking);
    }

    @Override
    public void alignWidgets() {
        basketButton.setPosAndSize(2, (height - BUTTON_SIZE) / 2, BUTTON_SIZE, BUTTON_SIZE);
        if (editMode) {
            editButton.setPosAndSize(width - ADJUST_BUTTON_SIZE - 2, 2, ADJUST_BUTTON_SIZE, ADJUST_BUTTON_SIZE);
            withdrawButton.setPosAndSize(width - ADJUST_BUTTON_SIZE - 2, height - ADJUST_BUTTON_SIZE - 2, ADJUST_BUTTON_SIZE, ADJUST_BUTTON_SIZE);
        } else {
            addButton.setPosAndSize(width - ADJUST_BUTTON_SIZE - 2, 2, ADJUST_BUTTON_SIZE, ADJUST_BUTTON_SIZE);
            removeButton.setPosAndSize(width - ADJUST_BUTTON_SIZE - 2, height - ADJUST_BUTTON_SIZE - 2, ADJUST_BUTTON_SIZE, ADJUST_BUTTON_SIZE);
        }

        int centerW = width - BUTTON_SIZE * 2 - 4;
        int bundleW = (centerW - ARROW_WIDTH) / 2 - 4;
        int askX = BUTTON_SIZE + 4;
        int offerX = askX + bundleW + ARROW_WIDTH + 4;

        int btnSize = Mth.clamp((bundleW - offering.size() * 2) / offering.size(), 8, 20);
        int btnSize2 = btnSize + 2;
        int maxShipmentBtns = bundleW / btnSize2;

        int xOff = (bundleW - Math.min(offering.size(), maxShipmentBtns) * btnSize) / 2;
        for (int i = 0; i < offering.size() && i < maxShipmentBtns; i++) {
            offering.get(i).setPosAndSize(
                    offerX + xOff + i * btnSize2, (height - btnSize2) / 2,
                    btnSize, btnSize
            );
        }

        btnSize = Mth.clamp((bundleW - asking.size() * 2) / asking.size(), 8, 20);
        btnSize2 = btnSize + 2;
        maxShipmentBtns = bundleW / btnSize2;

        xOff = (bundleW - Math.min(asking.size(), maxShipmentBtns) * btnSize) / 2;
        for (int i = 0; i < asking.size() && i < maxShipmentBtns; i++) {
            asking.get(i).setPosAndSize(
                    askX + xOff + i * btnSize2, (height - btnSize2) / 2,
                    btnSize, btnSize
            );
        }
    }

    @Override
    public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        var bgCol = editMode ? Color4I.GREEN.withAlpha(30) : Color4I.BLACK.withAlpha(70);

        bgCol.draw(graphics, x, y, w, h);
        graphics.renderOutline(getX(), getY(), width, height, Color4I.WHITE.withAlpha(50).rgba());
        graphics.vLine(getX() + BUTTON_SIZE + 4, getY(), getY() + height - 1, Color4I.GRAY.withAlpha(40).rgba());
        graphics.vLine(getX() + getWidth() - BUTTON_SIZE - 4, getY(), getY() + height - 1, NordColors.POLAR_NIGHT_1.rgba());
        Icon.getIcon(Textures.ARROW_RIGHT).withColor(Color4I.GRAY)
                .draw(graphics, getX() + (getWidth() - ARROW_WIDTH) / 2, getY() + (getHeight() - ARROW_WIDTH) / 2, ARROW_WIDTH, ARROW_WIDTH);
    }

    @Override
    public boolean mouseDoubleClicked(MouseButton button) {
        if (isMouseOver() && editMode) {
            editButton.onClicked(MouseButton.LEFT);
            return true;
        }
        return super.mouseDoubleClicked(button);
    }

    private class BasketButton extends SimpleButton {
        public BasketButton(Panel panel) {
            super(panel, Component.empty(), Icon.getIcon(Textures.BASKET), (b, mb) -> {});
        }

        @Override
        public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
            super.draw(graphics, theme, x, y, w, h);
            int nInBasket = SyncedResources.getBasket().getOrDefault(offer, BasketEntry.EMPTY).units();
            if (nInBasket > 0) {
                graphics.pose().pushPose();
                String text = String.valueOf(nInBasket);
                graphics.pose().translate(x + + (w - theme.getStringWidth(text) / 2f), y + h - theme.getFontHeight() / 2f, 0);
                graphics.pose().scale(0.75f, 0.75f, 1f);
                GuiUtil.drawBoxedText(graphics, theme.getFont(), text);
                graphics.pose().popPose();
            }
        }

        @Override
        public void addMouseOverText(TooltipList list) {
            int nInBasket = SyncedResources.getBasket().getOrDefault(offer, BasketEntry.EMPTY).units();
            List<Component> tooltipLines = buildInfoTooltip(offer, nInBasket);
            tooltipLines.forEach(list::add);
        }

        @NotNull
        private static List<Component> buildInfoTooltip(TradeOffer offer, int nInBasket) {
            AbstractEconomyScreen<?,?> econScreen = ClientUtils.getCurrentGuiAs(AbstractEconomyScreen.class);
            Component displayName = econScreen != null ?
                    econScreen.getShopDisplayName() :
                    Component.translatable("block.ftbeconomy.shop");

            List<Component> tooltipLines = new ArrayList<>();
            addToTooltip(displayName, offer, nInBasket, tooltipLines::add);
//            tooltipLines.add(Component.translatable("ftbeconomy.gui.is_selling", displayName).withStyle(ChatFormatting.YELLOW));
//            offer.offering().getDisplayStrings().forEach(s -> tooltipLines.add(s.copy().withStyle(ChatFormatting.WHITE)));
//            tooltipLines.add(Component.translatable("ftbeconomy.gui.in_return_for").withStyle(ChatFormatting.YELLOW));
//            offer.asking().getDisplayStrings().forEach(s -> tooltipLines.add(s.copy().withStyle(ChatFormatting.WHITE)));
//            if (nInBasket > 0) {
//                tooltipLines.add(Component.empty());
//                tooltipLines.add(Component.literal(nInBasket + " units in Shopping Basket").withStyle(ChatFormatting.GREEN));
//            }
            return tooltipLines;
        }
    }

    public static void addToTooltip(Component shopName, TradeOffer offer, int nInBasket, Consumer<Component> tooltipLines) {
        tooltipLines.accept(Component.translatable("ftbeconomy.gui.is_selling", shopName).withStyle(ChatFormatting.YELLOW));
        offer.offering().getDisplayStrings().forEach(s -> tooltipLines.accept(s.copy().withStyle(ChatFormatting.WHITE)));
        tooltipLines.accept(Component.translatable("ftbeconomy.gui.in_return_for").withStyle(ChatFormatting.YELLOW));
        offer.asking().getDisplayStrings().forEach(s -> tooltipLines.accept(s.copy().withStyle(ChatFormatting.WHITE)));
        if (nInBasket > 0) {
            tooltipLines.accept(Component.empty());
            tooltipLines.accept(Component.literal(nInBasket + " units in Shopping Basket").withStyle(ChatFormatting.GREEN));
        }
    }
}
