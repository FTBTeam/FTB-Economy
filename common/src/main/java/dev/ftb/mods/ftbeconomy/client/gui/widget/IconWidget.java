package dev.ftb.mods.ftbeconomy.client.gui.widget;

import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.Widget;
import net.minecraft.client.gui.GuiGraphics;

public class IconWidget extends Widget {
    private final Icon icon;

    public IconWidget(Panel panel, int pWidth, int pHeight, Icon icon) {
        super(panel);

        this.icon = icon;

        setSize(pWidth, pHeight);
    }

    @Override
    public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        icon.draw(graphics, x, y, w, h);
    }
}
