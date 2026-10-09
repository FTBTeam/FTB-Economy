package dev.ftb.mods.ftbeconomy.client.gui.widget;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.util.GuiUtil;
import dev.ftb.mods.ftbeconomy.net.RequestUpdateBasketMessage;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.SimpleButton;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftblibrary.ui.misc.NordColors;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class TradeOfferWidget extends Panel {
    private final TradeOffer offer;
    private final int wantedWidth;
    private Widget basketButton;
    private Widget addButton;
    private Widget removeButton;
    private final List<Widget> offering = new ArrayList<>();
    private final List<Widget> asking = new ArrayList<>();

    private static final int BUTTON_SIZE = 12;
    private static final int SHIPMENT_BUTTON_SIZE = 16;
    private static final int ARROW_WIDTH = 16;

    public TradeOfferWidget(Panel panel, TradeOffer offer, int wantedWidth) {
        super(panel);

        this.offer = offer;
        this.wantedWidth = wantedWidth;
    }

    public TradeOffer getOffer() {
        return offer;
    }

    @Override
    public void addWidgets() {
        add(basketButton = new BasketButton(this));
        add(addButton = new AdjustButton(this, true));
        add(removeButton = new AdjustButton(this, false));

        ResourceStore store = SyncedResources.getStore(Shop.StoreType.STOCK);

        offer.offering().shipments().forEach(s -> offering.add(new ShipmentWidget(this, s, store)));
        addAll(offering);

        offer.asking().shipments().forEach(s -> asking.add(new ShipmentWidget(this, s, null)));
        addAll(asking);
    }

    @Override
    public void alignWidgets() {
        setSize(wantedWidth, BUTTON_SIZE * 2);

        basketButton.setPosAndSize(0, (height - BUTTON_SIZE) / 2, BUTTON_SIZE, BUTTON_SIZE);
        addButton.setPosAndSize(wantedWidth - BUTTON_SIZE, 2, BUTTON_SIZE, BUTTON_SIZE);
        removeButton.setPosAndSize(wantedWidth - BUTTON_SIZE, height - BUTTON_SIZE - 2, BUTTON_SIZE, BUTTON_SIZE);

        int centerW = wantedWidth - BUTTON_SIZE * 2;
        int bundleW = (centerW - ARROW_WIDTH) / 2 - 4;
        int askX = BUTTON_SIZE + 2;
        int offerX = askX + bundleW + ARROW_WIDTH;
        int maxShipmentBtns = bundleW / SHIPMENT_BUTTON_SIZE;

        int xOff = (bundleW - Math.min(offering.size(), maxShipmentBtns) * SHIPMENT_BUTTON_SIZE) / 2;
        for (int i = 0; i < offering.size() && i <= maxShipmentBtns; i++) {
            offering.get(i).setPosAndSize(
                    offerX + xOff  + i * SHIPMENT_BUTTON_SIZE, (height - SHIPMENT_BUTTON_SIZE) / 2,
                    SHIPMENT_BUTTON_SIZE, SHIPMENT_BUTTON_SIZE
            );
        }

        xOff = (bundleW - Math.min(asking.size(), maxShipmentBtns) * SHIPMENT_BUTTON_SIZE) / 2;
        for (int i = 0; i < asking.size() && i <= maxShipmentBtns; i++) {
            asking.get(i).setPosAndSize(
                    askX + xOff + i * SHIPMENT_BUTTON_SIZE, (height - SHIPMENT_BUTTON_SIZE) / 2,
                    SHIPMENT_BUTTON_SIZE, SHIPMENT_BUTTON_SIZE
            );
        }
    }

    @Override
    public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        graphics.renderOutline(getX(), getY(), width, height, NordColors.POLAR_NIGHT_4.rgba());
        graphics.vLine(getX() + BUTTON_SIZE + 2, getY() + 1, getY() + height - 1, NordColors.POLAR_NIGHT_1.rgba());
        graphics.vLine(getX() + getWidth() - BUTTON_SIZE - 2, getY() + 1, getY() + height - 1, NordColors.POLAR_NIGHT_1.rgba());
        int centerW = (wantedWidth - ARROW_WIDTH) / 2;
        Icons.RIGHT.draw(graphics, getX() + centerW - ARROW_WIDTH / 2, getY() + (getHeight() - ARROW_WIDTH) / 2, ARROW_WIDTH, ARROW_WIDTH);
    }

    private class BasketButton extends SimpleButton {
        public BasketButton(Panel panel) {
            super(panel, Component.empty(), Icon.getIcon(FTBEconomyAPI.id("textures/gui/basket1.png")), (b, mb) -> {});
        }

        @Override
        public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
            super.draw(graphics, theme, x, y, w, h);
            int nInBasket = SyncedResources.getBasket().getOrDefault(offer, PurchasingAgent.BasketEntry.EMPTY).units();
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
            int nInBasket = SyncedResources.getBasket().getOrDefault(offer, PurchasingAgent.BasketEntry.EMPTY).units();
            List<Component> tooltipLines = buildInfoTooltip(offer, nInBasket);
            tooltipLines.forEach(list::add);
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

    private class AdjustButton extends SimpleButton {
        public AdjustButton(Panel panel, boolean adding) {
            super(panel, Component.empty(), adding ? Icons.ADD : Icons.REMOVE, (b, mb) -> {
                int count = Screen.hasShiftDown() ? 5 : 1;
                if (!adding) count = -count;
                PacketDistributor.sendToServer(new RequestUpdateBasketMessage(offer.getOfferId(), count));
            });
        }
    }

}
