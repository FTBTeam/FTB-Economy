package dev.ftb.mods.ftbeconomy.client.gui.widget;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class ShipmentWidget extends IconWidget {
    private final Component tooltip;
    private final String amount;

    public ShipmentWidget(Panel panel, int pWidth, int pHeight, Shipment shipment) {
        super(panel, pWidth, pHeight, FTBEconomyClient.getResourceKeyIcon(shipment.resource()));

        amount = MiscUtil.friendlyAmount(shipment.amount());
        tooltip = shipment.getDisplayString();
    }

    @Override
    public void addMouseOverText(TooltipList list) {
        super.addMouseOverText(list);

        list.add(tooltip);
    }

    @Override
    public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        super.draw(graphics, theme, x, y, w, h);

        int width = theme.getStringWidth(amount);
        graphics.pose().pushPose();
        graphics.pose().translate(getX() + w - width, getY() + height - theme.getFontHeight() + 2, 200);
        theme.drawString(graphics, amount, 0, 0, Theme.SHADOW);
        graphics.pose().popPose();
    }
}
