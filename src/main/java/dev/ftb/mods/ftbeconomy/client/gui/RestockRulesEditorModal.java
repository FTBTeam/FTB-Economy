package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.RestockRule;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.gui.widget.ActionButton;
import dev.ftb.mods.ftbeconomy.client.gui.widget.ShipmentWidget;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.*;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftblibrary.ui.misc.LowerButtonPanel;
import dev.ftb.mods.ftblibrary.util.TimeUtils;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.BiConsumer;

import static dev.ftb.mods.ftbeconomy.client.util.GuiUtil.below;
import static dev.ftb.mods.ftbeconomy.client.util.GuiUtil.rightOf;

public class RestockRulesEditorModal extends ModalPanel {
    private static final int BUTTON_SIZE = 16;
    private final BiConsumer<Collection<RestockRule>, Collection<TradeResource>> consumer;

    private final TextField titleField;
    private final TextField searchField;
    private final TextBox searchBox;
    private final RulesListPanel rulesListPanel;
    private final PanelScrollBar scrollBar;
    private final LowerButtonPanel bottomPanel;
    private final ActionButton addButton;
    private final ActionButton editButton;
    private final ActionButton deleteButton;
    private final Map<TradeResource, RestockRule> rulesMap = new HashMap<>();
    private boolean changesMade = false;

    public RestockRulesEditorModal(Panel panel, BiConsumer<Collection<RestockRule>, Collection<TradeResource>> consumer) {
        super(panel);

        this.consumer = consumer;

        SyncedResources.getRestockRules().forEach(rule -> rulesMap.put(rule.resource(), rule));

        titleField = new TextField(this).setText(Component.translatable("ftbeconomy.gui.restock_rules"));

        searchField = new TextField(this).setText(Component.translatable("ftbeconomy.gui.filter"));
        searchBox = new TextBox(this) {
            @Override
            public void onTextChanged() {
                rulesListPanel.refreshWidgets();
            }
        };
        searchBox.ghostText = "Search";

        rulesListPanel = new RulesListPanel();
        scrollBar = new PanelScrollBar(this, rulesListPanel);

        addButton = new ActionButton(this, Component.translatable("gui.add"), Icon.getIcon(Textures.ADD),
                (b, mb) -> addOrEditRule(RestockRule.NONE), () -> true);
        editButton = new ActionButton(this, Component.translatable("ftbeconomy.gui.edit"), Icon.getIcon(Textures.EDIT),
                (b, mb) -> addOrEditRule(rulesListPanel.selected), rulesListPanel::hasSelection);
        deleteButton = new ActionButton(this, Component.translatable("gui.remove"), Icon.getIcon(Textures.REMOVE),
                (b, mb) -> deleteSelectedRule(), rulesListPanel::hasSelection);

        bottomPanel = new LowerButtonPanel(this, this::onAccept, this::onCancel, () -> changesMade);
    }

    private void addOrEditRule(RestockRule rule) {
        AddEditRestockRuleModal.open(this, rule, newRule -> {
            rulesMap.put(newRule.resource(), newRule);
            changesMade = true;
            refreshWidgets();
            rulesListPanel.select(newRule.resource());
        });
    }

    private void deleteSelectedRule() {
        if (rulesListPanel.selected != null) {
            rulesMap.remove(rulesListPanel.selected.resource());
            rulesListPanel.selected = null;
            refreshWidgets();
            changesMade = true;
        }
    }

    public static void open(Panel parent, BiConsumer<Collection<RestockRule>, Collection<TradeResource>> consumer) {
        RestockRulesEditorModal c = new RestockRulesEditorModal(parent, consumer);
        c.setExtraZlevel(300);
        c.getGui().pushModalPanel(c);
        c.setPos(
                (c.getWindow().getGuiScaledWidth() - c.getWidth()) / 2 - parent.getPosX(),
                (c.getWindow().getGuiScaledHeight() - c.getHeight()) / 2 - parent.getPosY()
        );
    }

    @Override
    public void addWidgets() {
        addAll(
                titleField,
                searchField, searchBox,
                rulesListPanel, scrollBar,
                addButton, editButton, deleteButton,
                bottomPanel
        );
    }

    @Override
    public void alignWidgets() {
        int panelW = Math.min(300, getWindow().getGuiScaledWidth() / 2);
        int panelH = Math.min(200, (getGui().getTheme().getFontHeight() + 4) * 10);

        titleField.setPos(4, 4);

        searchField.setPos(8, below(titleField, 10));
        searchBox.setPosAndSize(rightOf(searchField, 2), searchField.getPosY() - 2, 120, searchField.height + 4);

        rulesListPanel.setPosAndSize(2, below(searchField, 4), panelW - 14, panelH);
        scrollBar.setPosAndSize( width - 10, 0, 10, rulesListPanel.getHeight());
        rulesListPanel.alignWidgets();

        int bs = BUTTON_SIZE + 2;
        addButton.setPosAndSize(2, below(rulesListPanel, 1), BUTTON_SIZE, BUTTON_SIZE);
        editButton.setPosAndSize(2 + bs, addButton.getPosY(), BUTTON_SIZE, BUTTON_SIZE);
        deleteButton.setPosAndSize(2 + bs * 2, addButton.getPosY(), BUTTON_SIZE, BUTTON_SIZE);

        bottomPanel.setPosAndSize(0, below(addButton, 2), panelW, 30);
        bottomPanel.alignWidgets();

        setSize(panelW, below(bottomPanel, 0));
    }

    @Override
    public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        theme.drawGui(graphics, x, y, w, h, WidgetType.NORMAL);
    }

    private void onAccept() {
        List<TradeResource> toDelete = new ArrayList<>();
        List<RestockRule> toUpdate = new ArrayList<>();
        Map<TradeResource,RestockRule> existingRules = new HashMap<>();

        SyncedResources.getRestockRules().forEach(rule -> {
            existingRules.put(rule.resource(), rule);
            RestockRule localRule = rulesMap.get(rule.resource());
            if (localRule == null) {
                toDelete.add(rule.resource());  // we've deleted a rule
            } else if (!localRule.equals(rule)) {
                toUpdate.add(localRule);        // we've modified an existing rule
            }
        });
        rulesMap.values().forEach(localRule -> {
            if (!existingRules.containsKey(localRule.resource())) {
                toUpdate.add(localRule);        // we've added a new rule
            }
        });

        if (!toUpdate.isEmpty() || !toDelete.isEmpty()) {
            consumer.accept(toUpdate, toDelete);
        }

        getGui().closeModalPanel(this);
    }

    private void onCancel() {
        getGui().closeModalPanel(this);
    }

    private class RulesListPanel extends Panel {
        @Nullable
        private RestockRule selected = null;
        private final Map<TradeResource, RulesEntry> rulesWidgets = new HashMap<>();

        public RulesListPanel() {
            super(RestockRulesEditorModal.this);
        }

        @Override
        public void addWidgets() {
            rulesMap.values().stream().sorted().forEach(rule -> {
                String search = searchBox.getText();
                if (search.isEmpty() || rule.resource().getDescription().getString().toLowerCase().contains(search)) {
                    RulesEntry entry = new RulesEntry(rule);
                    rulesWidgets.put(rule.resource(), entry);
                    add(entry);
                }
            });
        }

        @Override
        public void alignWidgets() {
            widgets.forEach(w -> {
                w.setX(4);
                w.setSize(width - 8, getGui().getTheme().getFontHeight() + 4);
                if (w instanceof Panel p) p.alignWidgets();
            });
            align(new WidgetLayout.Vertical(2, 2, 0));
        }

        @Override
        public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
            Color4I.BLACK.withAlpha(30).draw(graphics, x, y, w, h);
            GuiHelper.drawHollowRect(graphics, x, y, w, h, Color4I.GRAY.withAlpha(60), false);
        }

        @Override
        public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
            getSelectedRule().ifPresent(sel -> GuiHelper.drawGradientRect(graphics,
                    sel.getX(), (int) (sel.getY() - getScrollY()), sel.width, sel.height,
                    Color4I.WHITE.withAlpha(100), Color4I.WHITE.withAlpha(30))
            );

            super.draw(graphics, theme, x, y, w, h);
        }

        private Optional<RulesEntry> getSelectedRule() {
            return selected != null ? Optional.of(rulesWidgets.get(selected.resource())) : Optional.empty();
        }

        public boolean hasSelection() {
            return selected != null;
        }

        public void select(TradeResource resource) {
            RulesEntry entry = rulesWidgets.get(resource);
            selected = entry == null ? null : entry.rule;
        }

        private class RulesEntry extends Panel {
            private final RestockRule rule;

            public RulesEntry(RestockRule rule) {
                super(RulesListPanel.this);
                this.rule = rule;
            }

            @Override
            public void addWidgets() {
                add(new ShipmentWidget(this, Shipment.of(rule.resource(), 1)).showAmount(false));

                String tgt = "↑" + MiscUtil.friendlyAmount(rule.targetAmount()) + (rule.allowAdjustDown() ? "↓" : "");
                add(new TextField(this).setText(tgt));

                add(new TextField(this).setText(MiscUtil.friendlyAmount(rule.adjustment())));
                add(new TextField(this).setText(TimeUtils.prettyTimeString(rule.interval() / 20)));
            }

            @Override
            public void alignWidgets() {
                widgets.getFirst().setPosAndSize(1, 1, height - 2, height - 2);
                int yPos = (height - getGui().getTheme().getFontHeight()) / 2 + 1;
                widgets.get(1).setPos(width / 10, yPos);
                widgets.get(2).setPos(width * 4 / 10, yPos);
                widgets.get(3).setPos(width * 6 / 10, yPos);
            }

            @Override
            public void addMouseOverText(TooltipList list) {
                super.addMouseOverText(list);

                list.add(Component.translatable("ftbeconomy.gui.restock_rule.resource").append(": ")
                        .append(rule.resource().getDescription().copy().withStyle(ChatFormatting.YELLOW)));
                list.add(Component.translatable("ftbeconomy.gui.restock_rule.target").append(": ")
                        .append(Component.literal(MiscUtil.friendlyAmount(rule.targetAmount())).withStyle(ChatFormatting.YELLOW)));
                list.add(Component.translatable("ftbeconomy.gui.restock_rule.adjust").append(": ")
                        .append(Component.literal(MiscUtil.friendlyAmount(rule.adjustment())).withStyle(ChatFormatting.YELLOW)));
                list.add(Component.translatable("ftbeconomy.gui.restock_rule.interval").append(": ")
                        .append(Component.literal(TimeUtils.prettyTimeString(rule.interval() / 20L)).withStyle(ChatFormatting.YELLOW)));
                if (rule.allowAdjustDown()) {
                    list.add(Component.translatable("ftbeconomy.gui.restock_rule.adjustDown").withStyle(ChatFormatting.YELLOW));
                }
            }

            @Override
            public boolean mousePressed(MouseButton button) {
                if (isMouseOver()) {
                    selected = rule;
                    return true;
                }
                return super.mousePressed(button);
            }

            @Override
            public boolean mouseDoubleClicked(MouseButton button) {
                if (isMouseOver()) {
                    editButton.onClicked(button);
                    return true;
                }
                return super.mouseDoubleClicked(button);
            }
        }
    }
}
