package dev.ftb.mods.ftbeconomy.client.gui.widget;

import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class IconWidget extends Widget {
    private final Supplier<Icon> iconSupplier;
    private final Runnable onClicked;

    public IconWidget(Panel panel, Icon icon) {
        this(panel, () -> icon, () -> {});
    }

    public IconWidget(Panel panel, Icon icon, Runnable onClicked) {
        this(panel, () -> icon, onClicked);
    }

    public IconWidget(Panel panel, Supplier<Icon> iconSupplier, Runnable onClicked) {
        super(panel);

        this.iconSupplier = iconSupplier;
        this.onClicked = onClicked;
    }

    @Override
    public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        iconSupplier.get().draw(graphics, x, y, w, h);
    }

    @Override
    public boolean mousePressed(MouseButton button) {
        if (isMouseOver()) {
            onClicked.run();
            return true;
        }
        return super.mousePressed(button);
    }
}
