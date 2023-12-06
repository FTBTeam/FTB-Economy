package dev.ftb.mods.ftbeconomy.client.gui.widget;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;

public class ShipmentWidget extends IconWidget {
    private final String amount;
    private final Font font;

    public ShipmentWidget(int pWidth, int pHeight, Shipment<?> shipment, Font font) {
        this(0, 0, pWidth, pHeight, shipment, font);
    }

    public ShipmentWidget(int pX, int pY, int pWidth, int pHeight, Shipment<?> shipment, Font font) {
        super(pX, pY, pWidth, pHeight, FTBEconomyClient.getResourceKeyIcon(shipment.key()));
        this.amount = MiscUtil.friendlyAmount(shipment.amount());
        this.font = font;

        setTooltip(Tooltip.create(shipment.getDisplayString()));
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.renderWidget(guiGraphics, pMouseX, pMouseY, pPartialTick);

        int w = font.width(amount);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(getX() + width - w, getY() + height - font.lineHeight + 2, 200);
//        guiGraphics.pose().scale(0.5f, 0.5f, 0.5f);
        guiGraphics.drawString(font, amount, 0, 0, 0xFFFFFFFF);
        guiGraphics.pose().popPose();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }
}
