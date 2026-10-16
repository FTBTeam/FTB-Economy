package dev.ftb.mods.ftbeconomy.client.gui.widget;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.ui.*;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class ShipmentsListPanel extends Panel {
    private final ResourceStore shipmentStore;
    private final Map<TradeResource, ShipmentWidget> shipmentWidgets;
    private final Panel shipmentPanel;
    private final PanelScrollBar scrollBar;
    private int entryHeight = 16;
    private boolean editable = false;
    @Nullable
    private TradeResource selected;  // null -> no selection

    public ShipmentsListPanel(Panel parent, ResourceStore store) {
        this(parent, store.asShipmentList());
    }

    public ShipmentsListPanel(Panel parent, List<Shipment> shipments) {
        super(parent);

        this.shipmentStore = new ResourceStoreImpl(Shop.StoreType.ADHOC, shipments);
        this.shipmentWidgets = new HashMap<>();

        this.shipmentPanel = new ShipmentPanel();
        this.scrollBar = new PanelScrollBar(this, shipmentPanel);
    }

    @Override
    public void addWidgets() {
        add(shipmentPanel);
        add(scrollBar);
    }

    @Override
    public void alignWidgets() {
        shipmentPanel.setPosAndSize(0, 0, width, height);
        shipmentPanel.alignWidgets();
        scrollBar.setPosAndSize( width - 10, 0, 10, shipmentPanel.getHeight());
    }

    public ShipmentsListPanel withEntryHeight(int entryHeight) {
        this.entryHeight = entryHeight;
        return this;
    }

    public ShipmentsListPanel setEditable(boolean editable) {
        this.editable = editable;
        return this;
    }

    public Optional<ShipmentWidget> getSelectedShipment() {
        return editable && hasSelection() ?
                Optional.of(shipmentWidgets.get(selected)) :
                Optional.empty();
    }

    public void removeSelectedShipment() {
        if (editable) {
            getSelectedShipment().ifPresent(sw -> {
                shipmentStore.setStock(sw.getShipment().resource(), 0L);
                selected = null;
                refreshWidgets();
            });
        }
    }

    public void addOrUpdateShipment(Shipment newShipment, boolean replacing) {
        if (editable) {
            if (replacing) {
                shipmentStore.setStock(newShipment.resource(), newShipment.amount());
            } else {
                shipmentStore.adjustStock(newShipment.resource(), newShipment.amount());
            }
            refreshWidgets();
        }
    }

    public List<Shipment> getShipments() {
        return shipmentStore.asShipmentList();
    }

    public int getEntryHeight() {
        return entryHeight;
    }

    @Override
    public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        Color4I.BLACK.withAlpha(30).draw(graphics, x, y, w, h);
        GuiHelper.drawHollowRect(graphics, x, y, w, h, Color4I.GRAY.withAlpha(60), false);
    }

    public boolean hasSelection() {
        return selected != null && shipmentWidgets.containsKey(selected);
    }

    public boolean isEmpty() {
        return shipmentStore.isEmpty();
    }

    private class ShipmentPanel extends Panel {
        public ShipmentPanel() {
            super(ShipmentsListPanel.this);
        }

        @Override
        public void addWidgets() {
            shipmentWidgets.clear();
            shipmentStore.stream().sorted(Comparator.comparing(
                    o -> o.resource().getDescription().getString())
            ).forEach(shipment -> {
                ShipmentWidget sw = new ShipmentWidget(this, shipment)
                        .showDesc(true)
                        .showAmount(false)
                        .onSelected(s -> selected = s.resource());
                add(sw);
                shipmentWidgets.put(shipment.resource(), sw);
            });
        }

        @Override
        public void alignWidgets() {
            shipmentWidgets.values().forEach(w -> {
                w.setX(4);
                w.setSize(width - 14, entryHeight);
            });
            align(new WidgetLayout.Vertical(2, 2, 0));
        }

        @Override
        public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
            getSelectedShipment().ifPresent(sel -> GuiHelper.drawGradientRect(graphics,
                    sel.getX(), (int) (sel.getY() - getScrollY()), sel.width, sel.height,
                    Color4I.WHITE.withAlpha(100), Color4I.WHITE.withAlpha(30))
            );

            super.draw(graphics, theme, x, y, w, h);
        }
    }
}
