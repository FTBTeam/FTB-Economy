package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.client.ShipmentSelectorFactory;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import dev.ftb.mods.ftbeconomy.client.gui.widget.IconWidget;
import dev.ftb.mods.ftbeconomy.client.gui.widget.LongValTextBox;
import dev.ftb.mods.ftbeconomy.registry.ModTradeResourceKeyTypes;
import dev.ftb.mods.ftbeconomy.api.shop.RestockRule;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.*;
import dev.ftb.mods.ftblibrary.ui.misc.LowerButtonPanel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class AddEditRestockRuleModal extends ModalPanel {
    private final Consumer<RestockRule> callback;

    private final LowerButtonPanel bottomPanel;

    @Nullable
    private TradeResource selectedResource;
    private boolean adjustDown;
    private int maxFieldWidth = 50;
    private final List<Row<?>> rows = new ArrayList<>();
    private long targetAmount, adjustment, interval;
    private final boolean addingNew;

    public AddEditRestockRuleModal(Panel panel, RestockRule rule, Consumer<RestockRule> callback) {
        super(panel);

        this.callback = callback;

        addingNew = rule.isEmpty();

        targetAmount = rule.targetAmount();
        adjustment = rule.adjustment();
        interval = rule.interval() / 20L;
        adjustDown = rule.allowAdjustDown();

        rows.add(new Row<>("ftbeconomy.gui.restock_rule.resource", p ->
                new IconWidget(p, this::getResourceIcon, this::showSelectResourceContextMenu), w -> w.setSize(20, 20)));
        rows.add(new Row<>("ftbeconomy.gui.restock_rule.target", p -> new LongValTextBox(p, v -> targetAmount = v, () -> true),
                w -> {
                    w.setValue(targetAmount);
                    w.setWidth(85);
                }));
        rows.add(new Row<>("ftbeconomy.gui.restock_rule.adjust", p -> new LongValTextBox(p, v -> adjustment = v, () -> true),
                w -> w.setValue(adjustment)));
        rows.add(new Row<>("ftbeconomy.gui.restock_rule.interval", p -> new LongValTextBox(p, v -> interval = v, () -> true),
                w -> w.setValue(interval)));
        rows.add(new Row<>("ftbeconomy.gui.restock_rule.adjustDown", p ->
                new ToggleableButton(p, adjustDown, Icons.ACCEPT, Icons.CANCEL, (btn, checked) -> adjustDown = checked).shouldDrawBackground(true)));

        selectedResource = rule.isEmpty() ? null : rule.resource();
        bottomPanel = new LowerButtonPanel(this, this::onAccept, this::onCancel, this::validateRule);

        for (Row<?> row : rows) {
            maxFieldWidth = Math.max(maxFieldWidth, row.textField.width);
        }
    }

    private Icon getResourceIcon() {
        if (selectedResource == null) {
            return Icons.REMOVE_GRAY.withBorder(Color4I.WHITE.withAlpha(60), false);
        }
        Icon icon = selectedResource.getIcon();
        return addingNew ? icon.withBorder(Color4I.WHITE.withAlpha(60), false) : icon;
    }

    public static void open(Panel parent, RestockRule rule, Consumer<RestockRule> callback) {
        AddEditRestockRuleModal c = new AddEditRestockRuleModal(parent, rule, callback);
        c.setExtraZlevel(200);
        c.getGui().pushModalPanel(c);
        c.setPos(
                (c.getWindow().getGuiScaledWidth() - c.getWidth()) / 2 - parent.getPosX(),
                (c.getWindow().getGuiScaledHeight() - c.getHeight()) / 2 - parent.getPosY()
        );
    }

    @Override
    public void addWidgets() {
        addAll(rows);
        add(bottomPanel);
    }

    @Override
    public void alignWidgets() {
        int panelW = Math.min(300, maxFieldWidth + 100);

        int yPos = 5;
        for (Row<?> row : rows) {
            row.alignWidgets();
            row.setPosAndSize(4, yPos, panelW - 8, row.height);
            yPos += row.height + 2;
        }

        bottomPanel.setPosAndSize(0, yPos + 5, panelW, 30);
        bottomPanel.alignWidgets();

        setSize(panelW, bottomPanel.getPosY() + 30);
    }

    @Override
    public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        theme.drawGui(graphics, x, y, w, h, WidgetType.NORMAL);
    }

    private void onAccept() {
        if (validateRule()) {
            RestockRule newRule = new RestockRule(selectedResource,
                    adjustment, targetAmount, interval * 20L,
                    adjustDown
            );
            callback.accept(newRule);
        }

        getGui().closeModalPanel(this);
    }

    private void onCancel() {
        getGui().closeModalPanel(this);
    }

    private boolean validateRule() {
        return selectedResource != null && adjustment > 0L && interval > 0L;
    }

    private void showSelectResourceContextMenu() {
        if (addingNew) {
            List<ContextMenuItem> items = new ArrayList<>();
            ModTradeResourceKeyTypes.TRADE_RESOURCE_KEYS.getEntries().forEach(entry -> {
                var id = entry.getKey().location();
                FTBEconomyClient.getSelectorFactory(id).ifPresent(factory ->
                        items.add(new ContextMenuItem(entry.get().description(), entry.get().icon(),
                                b -> openSelectorPanel(factory, entry.get().defaultInstance().get()))
                        ));
            });
            getGui().openContextMenu(items);
        }
    }

    private void openSelectorPanel(ShipmentSelectorFactory factory, TradeResource resource) {
        var panel = factory.createSelectorPanel(this, resource, 1L,
                newShipment -> {
                    selectedResource = newShipment.resource();
                }
        );
        panel.setExtraZlevel(200);
        getGui().pushModalPanel(panel);
        panel.setPos((getWindow().getGuiScaledWidth() - panel.width) / 2 - this.getX(), (getWindow().getGuiScaledHeight() - panel.height) / 2 - this.getY());
    }

    private class Row<T extends Widget> extends Panel {
        private final TextField textField;
        private final T otherWidget;

        public Row(String key, Function<Panel, T> factory) {
            this(key, factory, w -> {});
        }

        public Row(String key, Function<Panel, T> factory, Consumer<T> setup) {
            super(AddEditRestockRuleModal.this);
            this.textField = new TextField(this).setText(Component.translatable(key));
            this.otherWidget = factory.apply(this);
            setup.accept(this.otherWidget);
        }

        @Override
        public void addWidgets() {
            addAll(textField, otherWidget);
        }

        @Override
        public void alignWidgets() {
            setHeight(otherWidget.height);
            textField.setPos(maxFieldWidth - textField.width, (height - textField.height) / 2);
            otherWidget.setPos(maxFieldWidth + 5, (height - otherWidget.height) / 2);
        }
    }
}
