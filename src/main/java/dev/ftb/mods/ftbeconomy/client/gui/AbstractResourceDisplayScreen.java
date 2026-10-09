package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.gui.widget.OptionListButton;
import dev.ftb.mods.ftbeconomy.client.util.DisplayOrder;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import dev.ftb.mods.ftblibrary.ui.*;
import dev.ftb.mods.ftblibrary.ui.misc.NordColors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Inventory;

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
        setWidth(284);
        setHeight(getScreen().getGuiScaledHeight() * 3 / 4);
        return true;
    }

    @Override
    public void addWidgets() {
        super.addWidgets();

        add(resourceListPanel);
        add(scrollBar);
        add(rightSidePanel);
    }

    @Override
    public void alignWidgets() {
        super.alignWidgets();

        resourceListPanel.setPosAndSize(5, getListTop(), getListWidth(), getListHeight());
        resourceListPanel.alignWidgets();

        scrollBar.setPosAndSize(resourceListPanel.getPosX() + LIST_WIDTH - SCROLLBAR_WIDTH,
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
        int newWidth = (scrollBar.shouldDraw() ? LIST_WIDTH - SCROLLBAR_WIDTH : LIST_WIDTH) /*- mainPanelInset().getFirst() * 2*/;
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
        return LIST_WIDTH;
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
                w.setHeight(25);
                if (w instanceof Panel p) p.alignWidgets();
            });
            align(WidgetLayout.VERTICAL);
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

            public StockElementPanel(ResourceListPanel resourceListPanel, Shipment shipment) {
                super(resourceListPanel);
                this.shipment = shipment;
            }

            @Override
            public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
                super.draw(graphics, theme, x, y, w, h);

                NordColors.POLAR_NIGHT_4.draw(graphics, x, y - 2, width, 1);

                shipment.resource().getIcon().draw(graphics, x + 1, y + (height - 16) / 2, 16, 16);

                FormattedText name = theme.trimStringToWidth(shipment.resource().getDescription(), width - 40);
                Component amount = Component.literal(MiscUtil.friendlyAmount(shipment.amount()))
                        .withStyle(Style.EMPTY.withColor(NordColors.YELLOW.rgb()));

                theme.drawString(graphics, name, x + 20, y + 2, NordColors.SNOW_STORM_0, 0);
                theme.drawString(graphics, amount, x + 25, y + 2 + theme.getFontHeight() + 1, NordColors.SNOW_STORM_0, 0);
            }

            @Override
            public void addWidgets() {
                createListEntryButton(this, shipment.resource()).ifPresent(b -> {
                    add(b);
                    actionButton = b;
                });
            }

            @Override
            public void alignWidgets() {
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
            add(new TextField(this).setText(Component.literal("Filter")));
            add(searchBox);
            add(new VerticalSpaceWidget(this, 5));
            add(displayButton);
        }

        @Override
        public void alignWidgets() {
            searchBox.setSize(width - 20, 16);
            displayButton.setSize(width - 20, 20);
            align(new WidgetLayout.Vertical(0, 2, 0));

        }
    }
}
