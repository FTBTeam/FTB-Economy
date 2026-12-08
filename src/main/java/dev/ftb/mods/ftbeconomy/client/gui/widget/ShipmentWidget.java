package dev.ftb.mods.ftbeconomy.client.gui.widget;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyClientConfig;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class ShipmentWidget extends IconWidget {
    private Shipment shipment;
    private String amountStr;

    private ResourceStore store = null;
    private boolean showAmount = true;
    private boolean showDesc = false;
    private boolean alwaysTooltip = false;
    private Consumer<Shipment> onSelected = i -> {};
    private boolean infinite;

    public ShipmentWidget(Panel panel, Shipment shipment) {
        super(panel, shipment.resource().getIcon());

        amountStr = MiscUtil.friendlyAmount(shipment.amount());
        this.shipment = shipment;
    }

    public ShipmentWidget showAmount(boolean show) {
        showAmount = show;
        return this;
    }

    public ShipmentWidget showDesc(boolean show) {
        showDesc = show;
        return this;
    }

    public ShipmentWidget alwaysShowTooltip(boolean alwaysTooltip) {
        this.alwaysTooltip = alwaysTooltip;
        return this;
    }

    public ShipmentWidget withStore(ResourceStore store) {
        this.store = store;
        return this;
    }

    public ShipmentWidget withInfiniteStock(boolean infinite) {
        this.infinite = infinite;
        return this;
    }

    public ShipmentWidget onSelected(Consumer<Shipment> consumer) {
        this.onSelected = consumer;
        return this;
    }

    @Override
    public boolean mousePressed(MouseButton button) {
        if (isMouseOver()) {
            onSelected.accept(shipment);
            return true;
        }

        return super.mousePressed(button);
    }

    @Override
    public void addMouseOverText(TooltipList list) {
        super.addMouseOverText(list);

        if (!showDesc || alwaysTooltip && getMouseX() <= getX() + 16) {
            shipment.resource().addTooltip(shipment.amount(), list::add, Minecraft.getInstance().player);
            if (FTBEconomyClientConfig.ADD_MOD_NAME_TOOLTIPS.get()) {
                String modName = shipment.resource().getModName();
                if (!modName.isEmpty()) {
                    list.add(Component.literal(modName).withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC));
                }
            }
        }
        if (infinite) {
            list.add(Component.empty());
            list.add(Component.translatable("ftbeconomy.gui.infinite_offered").withStyle(ChatFormatting.DARK_AQUA));
        } else if (store != null) {
            long inStock = store.getStoredAmount(shipment.resource());
            Component amount = Component.literal(MiscUtil.friendlyAmount(inStock)).withStyle(inStock == 0 ? ChatFormatting.RED : ChatFormatting.AQUA);
            list.add(Component.empty());
            list.add(Component.translatable("ftbeconomy.gui.in_stock", amount).withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    @Override
    public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        super.draw(graphics, theme, x, y, h, h);

        if (showAmount) {
            float width = theme.getStringWidth(amountStr);
            float scale = (float) Math.min(0.75f, Math.floor((w / width) / 0.25f) * 0.25f);
            graphics.pose().pushPose();
            graphics.pose().translate(getX() + h - width * scale, getY() + height - theme.getFontHeight() * scale, 200);
            graphics.pose().scale(scale, scale, 1f);
            theme.drawString(graphics, amountStr, -1, 0, Color4I.BLACK, 0);
            theme.drawString(graphics, amountStr, 1, 0, Color4I.BLACK, 0);
            theme.drawString(graphics, amountStr, 0, -1, Color4I.BLACK, 0);
            theme.drawString(graphics, amountStr, 0, 1, Color4I.BLACK, 0);
            theme.drawString(graphics, amountStr, 0, 0);
            graphics.pose().popPose();
        }

        if (showDesc) {
            int iconW = h + 2;
            int availableW = width - iconW;
            var txt = theme.getFont().substrByWidth(shipment.getDisplayString(), availableW);
            theme.drawString(graphics, txt, x + iconW + 2, y + (h - theme.getFontHeight()) / 2 + 1, Theme.SHADOW);
        }

        if (!infinite && store != null && store.getStoredAmount(shipment.resource()) < shipment.amount()) {
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 200);
            Icons.CANCEL.withColor(Color4I.WHITE.withAlpha(176)).draw(graphics, x + 3, y, w - 6, h - 6);
            graphics.pose().popPose();
        }
    }

    public Shipment getShipment() {
        return shipment;
    }

    public void setShipment(Shipment shipment) {
        this.shipment = shipment;
        amountStr = MiscUtil.friendlyAmount(shipment.amount());
    }
}
