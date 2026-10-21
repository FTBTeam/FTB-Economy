package dev.ftb.mods.ftbeconomy.client.gui.widget;

import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.SimpleTextButton;
import dev.ftb.mods.ftblibrary.ui.TextBox;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.LongConsumer;
import java.util.regex.Pattern;

public class LongValTextBox extends Panel {
    private final CountTextBox countBox;
    private final Button upBtn, downBtn;
    private final LongConsumer onChanged;
    private final BooleanSupplier drawPredicate;

    public LongValTextBox(Panel panel, LongConsumer onChanged, BooleanSupplier drawPredicate) {
        super(panel);
        this.onChanged = onChanged;
        this.drawPredicate = drawPredicate;

        countBox = new CountTextBox();
        upBtn = new AdjusterButton(true);
        downBtn = new AdjusterButton(false);

        setSize(58, 28);
    }

    public LongValTextBox(Panel panel) {
        this(panel, l -> {}, () -> true);
    }

    @Override
    public void addWidgets() {
        add(countBox);
        add(upBtn);
        add(downBtn);
    }

    @Override
    public void alignWidgets() {
        countBox.setPosAndSize(0, 4, width - 13, 16);
        upBtn.setPosAndSize(countBox.posX + countBox.width + 1, 0, 12, 12);
        downBtn.setPosAndSize(countBox.posX + countBox.width + 1, 12, 12, 12);
    }

    public void setValue(long value) {
        countBox.setText(Long.toString(value));
    }

    public long getValue() {
        return countBox.getCount();
    }

    private class CountTextBox extends TextBox {
        private static final Pattern INTEGER = Pattern.compile("^\\d+$");

        public CountTextBox() {
            super(LongValTextBox.this);
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double xDelta, double yDelta) {
            if (!isMouseOver) return false;

            var directionlessDelta = xDelta != 0 ? xDelta : yDelta;
            if (isShiftKeyDown()) {
                long adj = directionlessDelta > 0 ? getCount() : -getCount() / 2;
                adjust(adj);
            } else {
                adjust((int) Math.signum(directionlessDelta));
            }
            return true;
        }

        @Override
        public void onTextChanged() {
            LongValTextBox.this.onChanged.accept(Math.max(1, getCount()));
        }

        @Override
        public boolean isValid(String txt) {
            return INTEGER.matcher(txt).matches();
        }

        private long getCount() {
            try {
                return Long.parseLong(getText());
            } catch (NumberFormatException ignored) {
                return 1;
            }
        }

        void adjust(long offset) {
            long count = Math.max(1L, getCount() + offset);
            setText(Long.toString(count));
        }

        @Override
        public boolean shouldDraw() {
            return drawPredicate.getAsBoolean();
//            return config.fixedResourceSize().isEmpty() && !selectedStack.isEmpty();
        }
    }

    private class AdjusterButton extends SimpleTextButton {
        private final boolean up;

        public AdjusterButton(boolean up) {
            super(LongValTextBox.this, Component.literal(up ? "+" : "-"), Icon.empty());
            this.up = up;
        }

        @Override
        public void onClicked(MouseButton button) {
            long amt = isShiftKeyDown() ? (up ? countBox.getCount() : countBox.getCount() / 2) : 1;
            if (amt != 0) {
                countBox.adjust(up ? amt : -amt);
            }
        }

        @Override
        public boolean shouldDraw() {
            return drawPredicate.getAsBoolean();
//            return config.fixedResourceSize().isEmpty() && !selectedStack.isEmpty();
        }

        @Override
        public void addMouseOverText(TooltipList list) {
            // none
        }
    }
}
