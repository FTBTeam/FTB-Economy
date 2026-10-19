package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.api.client.ShipmentSelectorFactory;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import dev.ftb.mods.ftbeconomy.client.gui.widget.ShipmentsListPanel;
import dev.ftb.mods.ftbeconomy.registry.ModTradeResourceKeyTypes;
import dev.ftb.mods.ftbeconomy.shop.TradeOfferImpl;
import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.*;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;

public class TradeOfferEditorModal extends ModalPanel {
    private static final Pattern STAGE_PAT = Pattern.compile("^[\\w-]+$");

    private final BundleEditorPanel askPanel;
    private final BundleEditorPanel offerPanel;
    private final ToggleableButton infinityButton;
    private final TextField infinityLabel;
    private final TextField gameStageLabel;
    private final TextBox gameStageBox;
    private final Callback callback;
    private final BottomPanel bottomPanel;
    private final long offerId;
    private final UUID shopId;
    private final boolean serverShop;
    private boolean infiniteResources;

    public TradeOfferEditorModal(Panel panel, TradeOffer offer, Callback callback) {
        super(panel);

        offerId = offer.getOfferId();
        shopId = offer.getShopId();
        this.callback = callback;

        askPanel = new BundleEditorPanel(offer.asking());
        offerPanel = new BundleEditorPanel(offer.offering());
        bottomPanel = new BottomPanel();
        serverShop = panel instanceof ShopScreen s && s.isServerShop();
        Icon blank = Icon.getIcon(Textures.BLANK);
        infinityButton = new ToggleableButton(this, offer.isInfiniteOffer(), blank.combineWith(Icons.ACCEPT), blank.combineWith(Icons.CANCEL),
                (b, val) -> this.infiniteResources = val)
                .setEnabledText(Component.translatable("ftbeconomy.gui.infinite_offered.tooltip"))
                .setDisabledText(Component.translatable("ftbeconomy.gui.infinite_offered.tooltip"));
        infinityLabel = new TextField(this) {
            @Override
            public boolean mousePressed(MouseButton button) {
                if (isMouseOver) {
                    infinityButton.onClicked(button);
                    return true;
                }
                return super.mousePressed(button);
            }
        };
        gameStageBox = new TextBox(this);
        gameStageBox.setFilter(s -> STAGE_PAT.matcher(s).matches());
        gameStageBox.setText(offer.getGameStage());
        gameStageLabel = new TextField(this);
        gameStageLabel.setText(Component.translatable("ftbeconomy.gui.required_stage"));
        infinityLabel.setText(Component.translatable("ftbeconomy.gui.infinite_offered"));
    }

    public static void open(Panel parent, TradeOffer offer, Callback callback) {
        TradeOfferEditorModal c = new TradeOfferEditorModal(parent, offer, callback);
        c.setExtraZlevel(200);
        c.getGui().pushModalPanel(c);
        c.setPos(
                (c.getWindow().getGuiScaledWidth() - c.getWidth()) / 2 - parent.getPosX(),
                (c.getWindow().getGuiScaledHeight() - c.getHeight()) / 2 - parent.getPosY()
        );
    }

    @Override
    public void addWidgets() {
        addAll(askPanel, offerPanel, bottomPanel);
        if (serverShop) {
            addAll(infinityButton, infinityLabel, gameStageLabel, gameStageBox);
        }
    }

    @Override
    public void alignWidgets() {
        int panelW = Math.min(300, getWindow().getGuiScaledWidth() * 3 / 4);

        int listHeight = askPanel.shipmentsListPanel.getEntryHeight() * 6 + BundleEditorPanel.BUTTON_SIZE;
        askPanel.setPosAndSize(4, 15, panelW / 2 - 6, listHeight);
        offerPanel.setPosAndSize(askPanel.getPosX() + askPanel.getWidth() + 4, 15, askPanel.width, askPanel.height);

        infinityButton.setPosAndSize(4, askPanel.getPosY() + askPanel.getHeight() + 2, 16, 16);
        infinityLabel.setPos(infinityButton.getPosX() + infinityButton.getWidth() + 2, infinityButton.getPosY() + (infinityButton.getHeight() - getGui().getTheme().getFontHeight() + 1) / 2);

        gameStageLabel.setPos(4, infinityButton.getPosY() + infinityButton.getHeight() + 4);
        gameStageBox.setPosAndSize(gameStageLabel.getPosX() + gameStageLabel.getWidth() + 5, gameStageLabel.getPosY() - 3, 100, getGui().getTheme().getFontHeight() + 4);

        int yPos = serverShop ? gameStageLabel.getPosY() + gameStageLabel.getHeight() + 5 : askPanel.getPosY() + askPanel.getHeight() + 2;
        bottomPanel.setPosAndSize(0, yPos, panelW, 30);

        askPanel.alignWidgets();
        offerPanel.alignWidgets();
        bottomPanel.alignWidgets();

        setSize(panelW, bottomPanel.getPosY() + bottomPanel.getHeight());
    }

    @Override
    public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        super.draw(graphics, theme, x, y, w, h);

        theme.drawString(graphics, Component.translatable("ftbeconomy.misc.asking"), askPanel.getX(), askPanel.getY() - theme.getFontHeight() - 2);
        theme.drawString(graphics, Component.translatable("ftbeconomy.misc.offering"), offerPanel.getX(), offerPanel.getY() - theme.getFontHeight() - 2);
    }

    @Override
    public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        theme.drawGui(graphics, x, y, w, h, WidgetType.NORMAL);
    }

    private void finished(boolean apply) {
        if (apply) {
            if (askPanel.isEmpty() || offerPanel.isEmpty()) {
                return;
            }
            TradeResourceBundle ask = TradeResourceBundle.of(askPanel.shipmentsListPanel.getShipments());
            TradeResourceBundle offer = TradeResourceBundle.of(offerPanel.shipmentsListPanel.getShipments());
            callback.accept(TradeOfferImpl.createClientside(offerId, shopId, offer, ask, infiniteResources, gameStageBox.getText()));
        }
        getGui().closeModalPanel(this);
    }

    private class BundleEditorPanel extends Panel {
        private final ShipmentsListPanel shipmentsListPanel;
        private final ActionButton addButton;
        private final ActionButton editButton;
        private final ActionButton deleteButton;

        private static final int BUTTON_SIZE = 16;

        public BundleEditorPanel(TradeResourceBundle bundle) {
            super(TradeOfferEditorModal.this);

            shipmentsListPanel = new ShipmentsListPanel(this, bundle.shipments()).setEditable(true);
            addButton = new ActionButton(this, Component.translatable("gui.add"), Icon.getIcon(Textures.ADD),
                    (b, mb) -> showAddShipmentContextMenu(), () -> true);
            editButton = new ActionButton(this, Component.translatable("ftbeconomy.gui.edit"), Icon.getIcon(Textures.EDIT),
                    (b, mb) -> editSelectedShipment(), shipmentsListPanel::hasSelection);
            deleteButton = new ActionButton(this, Component.translatable("gui.remove"), Icon.getIcon(Textures.REMOVE),
                    (b, mb) -> deleteSelectedShipment(), shipmentsListPanel::hasSelection);
        }

        @Override
        public void addWidgets() {
            addAll(List.of(shipmentsListPanel, addButton, editButton, deleteButton));
        }

        @Override
        public void alignWidgets() {
            shipmentsListPanel.setPosAndSize(0, 0, width, height - BUTTON_SIZE - 4);
            shipmentsListPanel.alignWidgets();
            int bs = BUTTON_SIZE + 2;
            addButton.setPosAndSize(0, height - bs, BUTTON_SIZE, BUTTON_SIZE);
            editButton.setPosAndSize(bs, height - bs, BUTTON_SIZE, BUTTON_SIZE);
            deleteButton.setPosAndSize(bs * 2, height - bs, BUTTON_SIZE, BUTTON_SIZE);
        }

        @Override
        public boolean mouseDoubleClicked(MouseButton button) {
            if (isMouseOver()) {
                editSelectedShipment();
                return true;
            }
            return false;
        }

        public boolean isEmpty() {
            return shipmentsListPanel.isEmpty();
        }

        private void editSelectedShipment() {
            shipmentsListPanel.getSelectedShipment().ifPresent(w -> {
                var id = ModTradeResourceKeyTypes.TRADE_RESOURCE_KEYS.getRegistry().get().getKey(w.getShipment().resource().type());
                if (id != null) {
                    FTBEconomyClient.getSelectorFactory(id).ifPresent(f -> openSelectorPanel(f, w.getShipment().resource(), w.getShipment().amount(),true));
                }
            });
        }

        private void deleteSelectedShipment() {
            shipmentsListPanel.removeSelectedShipment();
        }

        private void showAddShipmentContextMenu() {
            List<ContextMenuItem> items = new ArrayList<>();
            ModTradeResourceKeyTypes.TRADE_RESOURCE_KEYS.getEntries().forEach(entry -> {
                var id = entry.getKey().location();
                FTBEconomyClient.getSelectorFactory(id).ifPresent(factory ->
                        items.add(new ContextMenuItem(entry.get().description(), entry.get().icon(),
                                b -> openSelectorPanel(factory, entry.get().defaultInstance().get(), 0L,  false))
                        ));
            });
            getGui().openContextMenu(items);
        }

        private void openSelectorPanel(ShipmentSelectorFactory factory, TradeResource resource, long amount, boolean replacing) {
            var panel = factory.createSelectorPanel(this, resource, amount,
                    newShipment -> shipmentsListPanel.addOrUpdateShipment(newShipment, replacing)
            );
            panel.setExtraZlevel(200);
            getGui().pushModalPanel(panel);
            panel.setPos((getWindow().getGuiScaledWidth() - panel.width) / 2 - this.getX(), (getWindow().getGuiScaledHeight() - panel.height) / 2 - this.getY());
        }
    }

    private class ActionButton extends SimpleButton {
        private final BooleanSupplier enablePred;

        public ActionButton(Panel panel, Component text, Icon icon, Callback c, BooleanSupplier enablePred) {
            super(panel, text, icon, c);
            this.enablePred = enablePred;
        }

        @Override
        public boolean isEnabled() {
            return enablePred.getAsBoolean();
        }

        @Override
        public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
            super.draw(graphics, theme, x, y, w, h);
            if (!isEnabled()) {
                Color4I.DARK_GRAY.withAlpha(160).draw(graphics, x, y, w, h);
            }
        }
    }

    private class BottomPanel extends Panel {
        private final Button okButton, cancelButton;

        public BottomPanel() {
            super(TradeOfferEditorModal.this);

            okButton = SimpleTextButton.acceptBuilder(this, mb -> finished(true))
                    .enabledWhen(() -> !askPanel.isEmpty() && !offerPanel.isEmpty())
                    .build();
            cancelButton = SimpleTextButton.cancel(this, mb -> finished(false));
        }

        @Override
        public void addWidgets() {
            add(okButton);
            add(cancelButton);
        }

        @Override
        public void alignWidgets() {
            cancelButton.setPos(width - cancelButton.width - 5, (height - cancelButton.height) / 2);
            okButton.setPos(cancelButton.getPosX() - okButton.width - 5, cancelButton.getPosY());
        }

        @Override
        public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
            graphics.hLine(x, x + w, y, Color4I.BLACK.withAlpha(30).rgba());
            graphics.hLine(x, x + w, y + 1, Color4I.GRAY.withAlpha(30).rgba());
        }
    }

    @FunctionalInterface
    public interface Callback {
        void accept(TradeOfferImpl newOffer);
//        void accept(TradeResourceBundle buying, TradeResourceBundle selling, boolean infiniteOfferedResources, String gameStage);
    }
}
