package dev.ftb.mods.ftbeconomy.client.gui.widget;

import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.SimpleButton;
import dev.ftb.mods.ftblibrary.ui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

public class ActionButton extends SimpleButton {
    private final BooleanSupplier enablePred;

    public ActionButton(Panel panel, Component text, Icon icon, Callback c, BooleanSupplier enablePred) {
        super(panel, text, icon, c);
        this.enablePred = enablePred;
    }

    @Override
    public boolean isEnabled() {
        return enablePred.getAsBoolean();
    }

    @Override
    public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        super.draw(graphics, theme, x, y, w, h);
        if (!isEnabled()) {
            Color4I.DARK_GRAY.withAlpha(160).draw(graphics, x, y, w, h);
        }
    }
}
