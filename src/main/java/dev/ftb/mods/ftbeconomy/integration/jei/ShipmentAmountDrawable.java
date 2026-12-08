package dev.ftb.mods.ftbeconomy.integration.jei;

import com.mojang.blaze3d.systems.RenderSystem;
import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class ShipmentAmountDrawable implements IDrawable {
    private final Component text;
    private final int width;
    private final int height;
    private final int color;

    public ShipmentAmountDrawable(Component text, int width, int height, int color) {
        this.text = text;
        this.width = width;
        this.height = height;
        this.color = color;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public void draw(GuiGraphics guiGraphics, int xOffset, int yOffset) {
        Minecraft minecraft = Minecraft.getInstance();
        Font fontRenderer = minecraft.font;
        int sw = fontRenderer.width(text);
        float scale = sw > width ? (float) width / sw : 1f;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(xOffset + width - sw * scale, yOffset + height - fontRenderer.lineHeight * scale, 0);
        guiGraphics.pose().scale(scale, scale, 1f);
        guiGraphics.drawString(fontRenderer, text, 0, 0, color);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        guiGraphics.pose().popPose();
    }
}
