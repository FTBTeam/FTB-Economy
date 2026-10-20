package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.gui.widget.OptionListButton;
import dev.ftb.mods.ftbeconomy.client.gui.widget.ShipmentWidget;
import dev.ftb.mods.ftbeconomy.client.util.DisplayOrder;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.ui.*;
import dev.ftb.mods.ftblibrary.ui.misc.NordColors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

import java.util.*;

public abstract class AbstractResourceDisplayScreen<BE extends AbstractEconomyBlockEntity, M extends AbstractEconomyMenu<BE>>
        extends AbstractEconomyScreen<BE,M>
        implements SyncListeningScreen
{
    private static final int LIST_WIDTH = 153;
    private static final int SCROLLBAR_WIDTH = 12;

    private static DisplayOrder displayOrder = DisplayOrder.AMOUNT_DESC; // remember across gui invocations

    private final ResourceListPanel resourceListPanel;
    private final PanelScrollBar scrollBar;
    private final RightSidePanel rightSidePanel;

    public AbstractResourceDisplayScreen(M menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);

        resourceListPanel = new ResourceListPanel();
        rightSidePanel = new RightSidePanel();
        scrollBar = new PanelScrollBar(this, ScrollBar.Plane.VERTICAL, resourceListPanel);
    }

    @Override
    public boolean onInit() {
        setSize(Math.min(MAX_SCREEN_WIDTH, getWindow().getGuiScaledWidth() * 3 / 4), getWindow().getGuiScaledHeight() * 3 / 4);
        return true;
    }

    @Override
    public void addWidgets() {
        super.addWidgets();

        addAll(resourceListPanel, scrollBar, rightSidePanel);
    }

    @Override
    public void alignWidgets() {
        super.alignWidgets();

        resourceListPanel.setPosAndSize(5, getListTop(), getListWidth(), getListHeight());
        resourceListPanel.alignWidgets();

        scrollBar.setPosAndSize(resourceListPanel.getPosX() + getListWidth() - SCROLLBAR_WIDTH,
                resourceListPanel.getPosY(), SCROLLBAR_WIDTH, resourceListPanel.getHeight());

        int rx = resourceListPanel.posX + resourceListPanel.width + 5;
        int rw = width - rx - 5;
        rightSidePanel.setPosAndSize(rx, getListTop(), rw, getListHeight());
        rightSidePanel.alignWidgets();
    }

    @Override
    public void tick() {
        super.tick();

        int prevWidth = resourceListPanel.width;
        int newWidth = (scrollBar.shouldDraw() ? getListWidth() - SCROLLBAR_WIDTH : getListWidth());
        if (prevWidth != newWidth) {
            resourceListPanel.setWidth(newWidth);
            resourceListPanel.alignWidgets();
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double xDelta, double yDelta) {
        return resourceListPanel.isMouseOver() || scrollBar.isMouseOver() ?
                scrollBar.mouseScrolled(mouseX, mouseY, xDelta, yDelta) :
                super.mouseScrolled(mouseX, mouseY, xDelta, yDelta);
    }

    @Override
    protected int getListWidth() {
        return getWidth() - 125 - 10;
    }

    @Override
    protected int getListHeight() {
        return height - 110;
    }

    @Override
    public void onDataSynced() {
        resourceListPanel.refreshWidgets();
    }

    protected abstract Optional<? extends Button> createListEntryButton(Panel parent, TradeResource key);

    protected abstract Shop.StoreType storeType();

    private class ResourceListPanel extends Panel {
        private static final Comparator<Shipment> AMOUNT_THEN_NAME = Comparator.<Shipment>
                comparingLong(Shipment::amount).thenComparing(s -> s.resource().getDescription().getString());
        private static final Comparator<Shipment> NAME_THEN_AMOUNT = Comparator.<Shipment,String>
                comparing(s -> s.resource().getDescription().getString()).thenComparing(Shipment::amount);

        private String filter = "";

        public ResourceListPanel() {
            super(AbstractResourceDisplayScreen.this);
        }

        @Override
        public void addWidgets() {
            List<StockElementPanel> entries = new ArrayList<>();

            SyncedResources.getStore(storeType()).getAllStored().forEach((key, amount) -> {
                if (filter.isEmpty() || key.getDescription().getString().toLowerCase(Locale.ROOT).contains(filter)) {
                    entries.add(new StockElementPanel(this, key.createShipment(amount)));
                }
            });

            addAll(entries.stream().sorted((e1, e2) -> compare(e1.shipment, e2.shipment)).toList());
        }

        @Override
        public void alignWidgets() {
            getWidgets().forEach(w -> {
                w.setX(1);
                w.setWidth(width - 2);
                w.setHeight(20);
                if (w instanceof Panel p) p.alignWidgets();
            });
            align(WidgetLayout.VERTICAL);
            setScrollY(0);
        }

        private int compare(Shipment s1, Shipment s2) {
            return switch (displayOrder) {
                case AMOUNT_ASC -> AMOUNT_THEN_NAME.compare(s1, s2);
                case AMOUNT_DESC -> AMOUNT_THEN_NAME.compare(s2, s1);
                case NAME_ASC -> NAME_THEN_AMOUNT.compare(s1, s2);
                case NAME_DESC -> NAME_THEN_AMOUNT.compare(s2, s1);
            };
        }

        private void onFilterChanged(String filter) {
            this.filter = filter;
            refreshWidgets();
        }

        public void setDisplayOrder(DisplayOrder displayOrder) {
            AbstractResourceDisplayScreen.displayOrder = displayOrder;
            refreshWidgets();
        }

        private class StockElementPanel extends Panel {
            private final Shipment shipment;
            private Button actionButton = null;
            private final ShipmentWidget shipmentWidget;

            public StockElementPanel(ResourceListPanel resourceListPanel, Shipment shipment) {
                super(resourceListPanel);
                this.shipment = shipment;

                shipmentWidget = new ShipmentWidget(this, shipment).showAmount(false).showDesc(true).alwaysShowTooltip(true);
            }

            @Override
            public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
                super.draw(graphics, theme, x, y, w, h);

                Color4I.rgba(0x20606060).draw(graphics, x, y - 1, width, 1);
            }

            @Override
            public void addWidgets() {
                add(shipmentWidget);
                createListEntryButton(this, shipment.resource()).ifPresent(b -> {
                    add(b);
                    actionButton = b;
                });
            }

            @Override
            public void alignWidgets() {
                shipmentWidget.setPosAndSize(2, (height - 16) / 2, width, 16);
                if (actionButton != null) {
                    actionButton.setPos(width - actionButton.width - 2, (height - actionButton.height) / 2);
                }
            }
        }
    }

    private class RightSidePanel extends Panel {
        private final TextBox searchBox;
        private final OptionListButton<DisplayOrder> displayButton;

        public RightSidePanel() {
            super(AbstractResourceDisplayScreen.this);

            searchBox = new TextBox(this) {
                @Override
                public void onTextChanged() {
                    resourceListPanel.onFilterChanged(getText());
                }
            };
            searchBox.ghostText = "Search";

            displayButton = OptionListButton.builder(this, DisplayOrder::getDisplayName)
                    .withValues(DisplayOrder.values())
                    .withInitialValue(displayOrder)
                    .create(Component.translatable("ftbeconomy.gui.display_order"),
                            (btn, val) -> resourceListPanel.setDisplayOrder(val));
        }

        @Override
        public void addWidgets() {
            addAll(
                    new TextField(this).setText(Component.translatable("ftbeconomy.gui.filter")),
                    searchBox,
                    new VerticalSpaceWidget(this, 5),
                    displayButton
            );
        }

        @Override
        public void alignWidgets() {
            searchBox.setSize(width - 20, 16);
            displayButton.setSize(width - 20, 20);
            align(new WidgetLayout.Vertical(0, 2, 0));
        }
    }
}
