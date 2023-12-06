package dev.ftb.mods.ftbeconomy.client.gui.widget;

import dev.ftb.mods.ftblibrary.icon.Icon;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class IconWidget extends AbstractWidget {
    private final Icon icon;

    public IconWidget(int pWidth, int pHeight, Icon icon) {
        this(0, 0, pWidth, pHeight, icon);
    }

    public IconWidget(int pX, int pY, int pWidth, int pHeight, Icon icon) {
        super(pX, pY, pWidth, pHeight, Component.empty());
        this.icon = icon;
    }

    protected void updateWidgetNarration(NarrationElementOutput pNarrationElementOutput) {
    }

    protected void renderWidget(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        icon.draw(guiGraphics, getX(), getY(), width, height);
    }
}
