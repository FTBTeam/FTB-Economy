package dev.ftb.mods.ftbeconomy.client.gui.widget;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class ShipmentWidget extends IconWidget {
    private final Shipment shipment;
    @Nullable
    private final ResourceStore store;
    private final String amount;
    private boolean showAmount = true;
    private boolean showDesc = false;

    public ShipmentWidget(Panel panel, Shipment shipment, @Nullable ResourceStore store) {
        super(panel, shipment.resource().getIcon());

        amount = MiscUtil.friendlyAmount(shipment.amount());
        this.shipment = shipment;
        this.store = store;
    }

    public ShipmentWidget showAmount(boolean show) {
        showAmount = show;
        return this;
    }

    public ShipmentWidget showDesc(boolean show) {
        showDesc = show;
        return this;
    }

    @Override
    public void addMouseOverText(TooltipList list) {
        super.addMouseOverText(list);

        if (!showDesc) {
            list.add(shipment.getDisplayString());
        }
        if (store != null) {
            list.add(Component.literal("In Stock: " + store.getStoredAmount(shipment.resource())).withStyle(ChatFormatting.BLUE));
        }
    }

    @Override
    public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        super.draw(graphics, theme, x, y, h, h);

        if (showAmount) {
            int width = theme.getStringWidth(amount);
            graphics.pose().pushPose();
            graphics.pose().translate(getX() + h - width, getY() + height - theme.getFontHeight(), 200);
            theme.drawString(graphics, amount, 0, 0, Theme.SHADOW);
            graphics.pose().popPose();
        }

        if (showDesc) {
            theme.drawString(graphics, shipment.getDisplayString(), x + h + 2, y + (h - theme.getFontHeight())/ 2, Theme.SHADOW);
        }
    }
}
