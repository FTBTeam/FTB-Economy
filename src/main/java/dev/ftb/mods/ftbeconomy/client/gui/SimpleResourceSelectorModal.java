package dev.ftb.mods.ftbeconomy.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.client.gui.widget.LongValTextBox;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.ui.*;
import dev.ftb.mods.ftblibrary.ui.input.Key;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.function.LongConsumer;

public class SimpleResourceSelectorModal extends ModalPanel {
    private static final int PANEL_WIDTH = 200;
    public static final int BUTTON_PANEL_HEIGHT = 30;

    private final TradeResource resource;

    private final LongValTextBox textBox;
    private final Button okButton, cancelButton;

    private long amount;

    private static final Component AMOUNT = Component.literal("Amount");

    public SimpleResourceSelectorModal(Panel panel, TradeResource resource, long amount, LongConsumer consumer) {
        super(panel);

        this.resource = resource;
        this.amount = amount;

        textBox = new LongValTextBox(this, this::updateAmount, () -> true);
        textBox.setValue(Math.max(1L, amount));

        okButton = SimpleTextButton.accept(this, mb -> {
            consumer.accept(this.amount);
            getGui().closeModalPanel(this);
        });
        cancelButton = SimpleTextButton.cancel(this, mb -> getGui().closeModalPanel(this));
    }

    @Override
    public void addWidgets() {
        add(textBox);
        add(okButton);
        add(cancelButton);
    }

    @Override
    public void alignWidgets() {
        setSize(PANEL_WIDTH, 60 + getGui().getTheme().getFontHeight() * 2);

        textBox.alignWidgets();
        textBox.setPos(20 + getGui().getTheme().getStringWidth(AMOUNT) + 5, 20);

        cancelButton.setPos(PANEL_WIDTH - cancelButton.width - 5, height - BUTTON_PANEL_HEIGHT + (BUTTON_PANEL_HEIGHT - cancelButton.height) / 2);
        okButton.setPos(cancelButton.getPosX() - okButton.width - 5, cancelButton.getPosY());
    }

    @Override
    public boolean keyPressed(Key key) {
        if (key.is(InputConstants.KEY_RETURN)) {
           okButton.onClicked(MouseButton.LEFT);
        }
        return super.keyPressed(key);
    }

    private void updateAmount(long newAmount) {
        amount = newAmount;
    }

    @Override
    public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        theme.drawGui(graphics, x, y, w, h, WidgetType.NORMAL);

        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        resource.getIcon().draw(graphics, 2, 2, 12, 12);
        int fh = theme.getFontHeight();
        theme.drawString(graphics, resource.getDescription(), 20, 3 + (12 - fh) / 2, theme.getContentColor(WidgetType.NORMAL), 0);
        theme.drawString(graphics, AMOUNT, 20, textBox.posY + (textBox.height - fh) / 2, theme.getContentColor(WidgetType.NORMAL), 0);

        graphics.hLine(0, w - 1, h - BUTTON_PANEL_HEIGHT, Color4I.BLACK.withAlpha(BUTTON_PANEL_HEIGHT).rgba());
        graphics.hLine(0, w - 1, h - 29, Color4I.GRAY.withAlpha(BUTTON_PANEL_HEIGHT).rgba());
        graphics.pose().popPose();
    }
}
