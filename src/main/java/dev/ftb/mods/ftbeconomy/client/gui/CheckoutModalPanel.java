package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.gui.widget.ShipmentWidget;
import dev.ftb.mods.ftbeconomy.net.PlaceOrderMessage;
import dev.ftb.mods.ftbeconomy.registry.ModSounds;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.ui.*;
import dev.ftb.mods.ftblibrary.util.client.ClientUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.UUID;

public class CheckoutModalPanel extends ModalPanel {
    private static final int PANEL_WIDTH = 200;
    private static final int ENTRY_HEIGHT = 16;

    private final TextField title, buyingLabel, payingLabel;
    private final Panel buyingList, payingList;
    private final ResourceStore buying, paying;
    private final Button okButton, cancelButton;

    public CheckoutModalPanel(Panel panel, UUID shopId) {
        super(panel);

        title = new TextField(this);
        title.setText(Component.translatable("ftbeconomy.gui.checkout"));

        buyingLabel = new TextField(this);
        buyingLabel.setText(Component.translatable("ftbeconomy.gui.buying"));
        buyingList = new ShipmentDisplayPanel(Type.BUYING);

        payingLabel = new TextField(this);
        payingLabel.setText(Component.translatable("ftbeconomy.gui.paying"));
        payingList = new ShipmentDisplayPanel(Type.PAYING);

        buying = new ResourceStoreImpl(Shop.StoreType.ADHOC);
        paying = new ResourceStoreImpl(Shop.StoreType.ADHOC);
        SyncedResources.getBasket().forEach((offer, entry) -> {
            if (offer.getShopId().equals(shopId)) {
                offer.offering().shipments().forEach(s -> buying.adjustStock(s.resource(), s.amount() * entry.units()));
                offer.asking().shipments().forEach(s -> paying.adjustStock(s.resource(), s.amount() * entry.units()));
            }
        });

        okButton = SimpleTextButton.accept(this, mb -> {
            PacketDistributor.sendToServer(PlaceOrderMessage.INSTANCE);
            Minecraft.getInstance().player.playSound(ModSounds.COINS.get());
            getGui().closeModalPanel(this);
        });
        cancelButton = SimpleTextButton.cancel(this, mb -> getGui().closeModalPanel(this));
    }

    public static void open(Panel parent, UUID shopId) {
        CheckoutModalPanel c = new CheckoutModalPanel(parent, shopId);
        c.setExtraZlevel(200);
        c.getGui().pushModalPanel(c);
        c.setPos(
                (c.getWindow().getGuiScaledWidth() - c.getWidth()) / 2 - parent.getPosX(),
                (c.getWindow().getGuiScaledHeight() - c.getHeight()) / 2 - parent.getPosY()
        );
    }

    @Override
    public void addWidgets() {
        addAll(List.of(title, buyingLabel, buyingList, payingLabel, payingList, okButton, cancelButton));
    }

    @Override
    public void alignWidgets() {
        title.setPos((PANEL_WIDTH - title.width) / 2, 5);

        buyingLabel.setPos(5, title.getPosY() + title.height + 10);
        buyingList.setPosAndSize(5, buyingLabel.getPosY() + buyingLabel.height + 5, PANEL_WIDTH - 10,
                4 + (ENTRY_HEIGHT + 2) * Math.min(5, buying.usedSlots()));

        payingLabel.setPos(5, buyingList.getPosY() + buyingList.height + 10);
        payingList.setPosAndSize(5, payingLabel.getPosY() + payingLabel.height + 5, PANEL_WIDTH - 10,
                4 + (ENTRY_HEIGHT + 2) * Math.min(5, paying.usedSlots()));

        cancelButton.setPos(PANEL_WIDTH - cancelButton.width - 5, payingList.getPosY() + payingList.height + 10);
        okButton.setPos(cancelButton.getPosX() - okButton.width - 5, cancelButton.getPosY());

        setSize(PANEL_WIDTH, okButton.getPosY() + okButton.getHeight() + 5);
        setPos((getWindow().getGuiScaledWidth() - PANEL_WIDTH) / 2, (getWindow().getGuiScaledHeight() - height) / 2);
    }

    @Override
    public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        theme.drawGui(graphics, x, y, w, h, WidgetType.NORMAL);
    }

    private class ShipmentDisplayPanel extends Panel {
        private final Type type;

        public ShipmentDisplayPanel(Type type) {
            super(CheckoutModalPanel.this);
            this.type = type;
        }

        @Override
        public void addWidgets() {
            ResourceStore store = type == Type.BUYING ? buying : paying;
            store.asShipmentList().forEach(s -> add(new ShipmentWidget(this, s, null).showDesc(true).showAmount(false)));
        }

        @Override
        public void alignWidgets() {
            widgets.forEach(w -> {
                w.setX(2);
                w.setSize(PANEL_WIDTH - 10, ENTRY_HEIGHT);
            });
            align(new WidgetLayout.Vertical(2, 2, 2));
        }

        @Override
        public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
            Color4I.BLACK.withAlpha(30).draw(graphics, x, y, w, h);
            GuiHelper.drawHollowRect(graphics, x, y, w, h, Color4I.GRAY.withAlpha(60), false);
        }
    }

    public enum Type {
        BUYING,
        PAYING
    }
}
