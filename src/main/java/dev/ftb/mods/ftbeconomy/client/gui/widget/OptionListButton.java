package dev.ftb.mods.ftbeconomy.client.gui.widget;

import com.google.common.collect.ImmutableList;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.SimpleTextButton;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;

public class OptionListButton<T> extends SimpleTextButton {
    private int index;
    private T currentVal;
    private final Component name;
    private final ValueListSupplier<T> values;
    private final Function<T, Component> valueStringifier;
    private final OnValueChange<T> onValueChange;
    private final Function<T, Component> tooltipSupplier;
    private final boolean displayOnlyValue;

    private OptionListButton(Panel parent, Component label, Component name, Icon icon, int index, T currentVal, ValueListSupplier<T> values, Function<T, Component> valueStringifier, OnValueChange<T> onValueChange, Function<T, Component> tooltipSupplier, boolean displayOnlyValue) {
        super(parent, label, icon);

        this.name = name;
        this.index = index;
        this.currentVal = currentVal;
        this.values = values;
        this.valueStringifier = valueStringifier;
        this.onValueChange = onValueChange;
        this.tooltipSupplier = tooltipSupplier;
        this.displayOnlyValue = displayOnlyValue;

        updateValue(currentVal);
    }

    public T getValue() {
        return currentVal;
    }

    public void setValue(T newVal) {
        List<T> list = values.getSelectedList();
        int idx = list.indexOf(newVal);
        if (idx != -1) {
            this.index = idx;
        }

        this.updateValue(newVal);
    }

    @Override
    public void onClicked(MouseButton button) {
        if (Screen.hasShiftDown()) {
            this.cycleValue(-1);
        } else {
            this.cycleValue(1);
        }
    }

    private void cycleValue(int direction) {
        List<T> list = this.values.getSelectedList();
        this.index = Mth.positiveModulo(this.index + direction, list.size());
        T val = list.get(this.index);
        this.updateValue(val);
        this.onValueChange.onValueChange(this, val);
    }

    private void updateValue(T newVal) {
        Component component = this.createLabelForValue(newVal);

        setTitle(component);
        currentVal = newVal;
    }

    @Override
    public void addMouseOverText(TooltipList list) {
        if (tooltipSupplier != null) {
            list.add(tooltipSupplier.apply(currentVal));
        } else {
            super.addMouseOverText(list);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double xDelta, double yDelta) {
        if (isMouseOver) {
            if (mouseY > 0.0) {
                this.cycleValue(-1);
            } else if (mouseY < 0.0) {
                this.cycleValue(1);
            }

            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, xDelta, yDelta);
    }

    public static <T> Builder<T> builder(Panel parent, Function<T,Component> valueStringifier) {
        return new Builder<>(parent, valueStringifier);
    }

    private Component createLabelForValue(T object) {
        return this.displayOnlyValue ? this.valueStringifier.apply(object) : this.createFullName(object);
    }

    private MutableComponent createFullName(T object) {
        return CommonComponents.optionNameValue(this.name, this.valueStringifier.apply(object));
    }

    public interface ValueListSupplier<T> {
        List<T> getSelectedList();

        List<T> getDefaultList();

        static <T> ValueListSupplier<T> create(Collection<T> values) {
            final List<T> list = ImmutableList.copyOf(values);
            return new ValueListSupplier<>() {
                public List<T> getSelectedList() {
                    return list;
                }

                public List<T> getDefaultList() {
                    return list;
                }
            };
        }

        static <T> ValueListSupplier<T> create(final BooleanSupplier booleanSupplier, List<T> def, List<T> selected) {
            final List<T> defI = ImmutableList.copyOf(def);
            final List<T> selectedI = ImmutableList.copyOf(selected);
            return new ValueListSupplier<>() {
                public List<T> getSelectedList() {
                    return booleanSupplier.getAsBoolean() ? selectedI : defI;
                }

                public List<T> getDefaultList() {
                    return defI;
                }
            };
        }
    }

    public interface OnValueChange<T> {
        void onValueChange(OptionListButton<T> cycleButton, T object);
    }

    public static class Builder<T> {
        private int initialIndex;
        @Nullable
        private T initialValue;
        private final Panel parent;
        private final Function<T, Component> valueStringifier;
        private Function<T, Component> tooltipSupplier = null;
        private ValueListSupplier<T> values = ValueListSupplier.create(ImmutableList.of());
        private boolean displayOnlyValue;
        private Icon icon = Icon.empty();
        
        public Builder(Panel parent, Function<T, Component> valueStringifier) {
            this.parent = parent;
            this.valueStringifier = valueStringifier;
        }

        public Builder<T> withValues(Collection<T> collection) {
            return this.withValues(ValueListSupplier.create(collection));
        }

        @SafeVarargs
        public final Builder<T> withValues(T... objects) {
            return this.withValues(ImmutableList.copyOf(objects));
        }

        public Builder<T> withValues(ValueListSupplier<T> valueListSupplier) {
            this.values = valueListSupplier;
            return this;
        }

        public Builder<T> withTooltip(Function<T, Component> tooltipSupplier) {
            this.tooltipSupplier = tooltipSupplier;
            return this;
        }

        public Builder<T> withInitialValue(T object) {
            this.initialValue = object;
            int i = this.values.getDefaultList().indexOf(object);
            if (i != -1) {
                this.initialIndex = i;
            }

            return this;
        }

        public Builder<T> displayOnlyValue() {
            this.displayOnlyValue = true;
            return this;
        }

        public Builder<T> withIcon(Icon icon) {
            this.icon = icon;
            return this;
        }

        public OptionListButton<T> create(Component title) {
            return create(title, (cycleButton, object) -> { });
        }

        public OptionListButton<T> create(Component title, OnValueChange<T> onValueChange) {
            List<T> list = values.getDefaultList();
            if (list.isEmpty()) {
                throw new IllegalStateException("No values for dropdown button");
            } else {
                T currentVal = initialValue != null ? initialValue : list.get(initialIndex);
                Component valStr = valueStringifier.apply(currentVal);
                Component label = displayOnlyValue ? valStr : CommonComponents.optionNameValue(title, valStr);
                return new OptionListButton<>(parent, label, title, icon, initialIndex, currentVal, values, valueStringifier, onValueChange, tooltipSupplier, displayOnlyValue);
            }
        }
    }
}
