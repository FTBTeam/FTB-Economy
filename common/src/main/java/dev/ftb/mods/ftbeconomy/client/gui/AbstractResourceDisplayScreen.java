package dev.ftb.mods.ftbeconomy.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.gui.widget.IconWidget;
import dev.ftb.mods.ftbeconomy.client.util.DisplayOrder;
import dev.ftb.mods.ftbeconomy.client.util.GuiUtil;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.misc.NordColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public abstract class AbstractResourceDisplayScreen<BE extends AbstractEconomyBlockEntity, M extends AbstractEconomyMenu<BE>>
        extends AbstractContainerScreen<M>
        implements SyncListeningScreen
{
    private static DisplayOrder displayOrder = DisplayOrder.AMOUNT_DESC; // remember across gui invocations

    private StockList sdList;
    private EditBox searchBox;

    public AbstractResourceDisplayScreen(M containerMenu, Inventory inventory, Component component) {
        super(containerMenu, inventory, component);

        imageWidth = 284;
        imageHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight() * 3 / 4;

        menu.repositionPlayerSlots(imageHeight);
    }

    @Override
    protected void init() {
        super.init();

        sdList = new StockList(minecraft, 153, getListHeight(), topPos + 20, topPos + 20 + getListHeight());
        sdList.setLeftPos(leftPos + 8);
        sdList.setRenderBackground(false);
        sdList.setRenderTopAndBottom(false);
        addWidget(sdList);

        GridLayout gridLayout = new GridLayout().rowSpacing(2);
        gridLayout.setPosition(leftPos + 175, topPos + 20);

        gridLayout.addChild(new StringWidget(Component.literal("Filter"), font), 0, 0);
        gridLayout.addChild(searchBox = new EditBox(font, 0, 0, 100, font.lineHeight + 2, Component.literal("Search")), 1, 0);

        gridLayout.addChild(new SpacerElement(1, 5), 2, 0);

        gridLayout.addChild(CycleButton.builder(DisplayOrder::getDisplayName)
                .withValues(DisplayOrder.values())
                .withInitialValue(displayOrder)
                .create(0, 0, 100, font.lineHeight + 8,
                        Component.translatable("ftbeconomy.gui.display_order"),
                        (btn, val) -> sdList.setDisplayOrder(val)
                ), 3, 0
        );

        gridLayout.arrangeElements();
        gridLayout.visitWidgets(this::addRenderableWidget);

        searchBox.setResponder(sdList::onFilterChanged);
    }

    private int getListHeight() {
        return imageHeight - 110;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        sdList.render(guiGraphics, mouseX, mouseY, partialTick);

        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int i, int j) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, NordColors.FROST_0.rgb(), false);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        GuiUtil.drawPanel(guiGraphics, new Rect2i(leftPos, topPos, imageWidth, imageHeight),
                NordColors.POLAR_NIGHT_1.withAlpha(255).rgba(), NordColors.POLAR_NIGHT_1.withAlpha(255).rgba(), GuiUtil.BorderStyle.OUTSET, 2);
        GuiUtil.drawPanel(guiGraphics, new Rect2i(leftPos + 7, topPos + 20, 161, getListHeight()),
                NordColors.POLAR_NIGHT_0.withAlpha(255).rgba(), NordColors.POLAR_NIGHT_0.withAlpha(255).rgba(), GuiUtil.BorderStyle.INSET, 1);

        for (Slot slot : menu.slots) {
            GuiUtil.drawPanel(guiGraphics, new Rect2i(leftPos + slot.x - 1, topPos + slot.y - 1, 17, 17),
                    NordColors.POLAR_NIGHT_0.withAlpha(255).rgba(), NordColors.POLAR_NIGHT_0.withAlpha(255).rgba(), GuiUtil.BorderStyle.INSET, 1);
        }
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        this.width = width;
        this.height = height;

        imageHeight = height * 3 / 4;
        topPos = (this.height - imageHeight) / 2;

        menu.repositionPlayerSlots(imageHeight);
        sdList.updateSize(161, getListHeight(), topPos + 20, topPos + 20 + getListHeight());
        sdList.setLeftPos(leftPos);

        this.repositionElements();
    }

    @Override
    public boolean keyPressed(int pKeyCode, int pScanCode, int pModifiers) {
        if (pKeyCode == InputConstants.KEY_ESCAPE) {
            onClose();
        }

        return searchBox.keyPressed(pKeyCode, pScanCode, pModifiers)
                || searchBox.canConsumeInput()
                || super.keyPressed(pKeyCode, pScanCode, pModifiers);
    }

    @Override
    public void onDataSynced() {
        sdList.addChildren();
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        // because AbstractContainerScreen swallows mouse drag events
        return sdList.mouseDragged(mx, my, button, dx, dy) || super.mouseDragged(mx, my, button, dx, dy);
    }

    protected abstract Optional<Button> createListEntryButton(TradeResourceKey<?> key);

    protected abstract Shop.StoreType storeType();

    private class StockList extends AbstractSelectionList<StockList.StockElement> {
        private static final Comparator<Shipment<?>> AMOUNT_THEN_NAME = Comparator.<Shipment<?>>
                comparingLong(Shipment::amount).thenComparing(s -> s.key().getDescription().getString());
        private static final Comparator<Shipment<?>> NAME_THEN_AMOUNT = Comparator.<Shipment<?>,String>
                comparing(s -> s.key().getDescription().getString()).thenComparing(Shipment::amount);

        private String filter = "";

        public StockList(Minecraft minecraft, int width, int height, int top, int bottom) {
            super(minecraft, width, height, top, bottom, 25);

            addChildren();
        }

        private void addChildren() {
            List<StockElement> entries = new ArrayList<>();

            SyncedResources.getStore(storeType()).getAllStored().forEach((key, amount) -> {
                if (filter.isEmpty() || key.getDescription().getString().toLowerCase(Locale.ROOT).contains(filter)) {
                    entries.add(new StockElement(key.makeShipment(amount)));
                }
            });

            children().clear();
            children().addAll(entries.stream().sorted((e1, e2) -> compare(e1.shipment, e2.shipment)).toList());
        }

        private int compare(Shipment<?> s1, Shipment<?> s2) {
            return switch (displayOrder) {
                case AMOUNT_ASC -> AMOUNT_THEN_NAME.compare(s1, s2);
                case AMOUNT_DESC -> AMOUNT_THEN_NAME.compare(s2, s1);
                case NAME_ASC -> NAME_THEN_AMOUNT.compare(s1, s2);
                case NAME_DESC -> NAME_THEN_AMOUNT.compare(s2, s1);
            };
        }

        @Override
        public int getRowWidth() {
            return 153;
        }

        @Override
        protected int getScrollbarPosition() {
            return leftPos + width + 8;
        }

        @Override
        public void setSelected(@Nullable StockElement entry) {
            super.setSelected(entry);
        }

        @Override
        public void updateNarration(NarrationElementOutput narrationElementOutput) {
        }

        private void onFilterChanged(String filter) {
            this.filter = filter;
            addChildren();
        }

        public void setDisplayOrder(DisplayOrder displayOrder) {
            AbstractResourceDisplayScreen.displayOrder = displayOrder;
            addChildren();
        }

        private class StockElement extends Entry<StockElement> {
            private final Shipment<?> shipment;
            private final GridLayout gridLayout;
            private final List<AbstractWidget> children = new ArrayList<>();
            private final Button actionButton;

            private StockElement(Shipment<?> shipment) {
                this.shipment = shipment;

                Icon icon = FTBEconomyClient.getResourceKeyIcon(shipment.key());

                gridLayout = new GridLayout();

                gridLayout.addChild(new IconWidget(16, 16, icon), 0, 0, LayoutSettings.defaults().padding(2));
                GridLayout subGrid = gridLayout.addChild(new GridLayout(), 0, 1);
                subGrid.addChild(new StringWidget(shipment.key().getDescription(), font), 0, 0,
                                LayoutSettings.defaults().paddingTop(2))
                        .alignLeft().setWidth(107);
                subGrid.addChild(new StringWidget(Component.literal(MiscUtil.friendlyAmount(shipment.amount()))
                                        .withStyle(Style.EMPTY.withColor(NordColors.YELLOW.rgb())), font), 1, 0,
                                LayoutSettings.defaults().paddingTop(2).paddingLeft(5))
                        .alignLeft().setWidth(107);
                actionButton = createListEntryButton(shipment.key())
                        .map(button -> gridLayout.addChild(button, 0, 2, LayoutSettings.defaults().alignVerticallyMiddle()))
                        .orElse(null);
                gridLayout.addChild(new SpacerElement(16, 16), 0, 2);

                subGrid.arrangeElements();
                gridLayout.arrangeElements();

                gridLayout.visitWidgets(children::add);
            }

            @Override
            public boolean mouseClicked(double x, double y, int button) {
                AbstractResourceDisplayScreen.StockList.this.setSelected(this);
                if (actionButton != null) {
                    actionButton.mouseClicked(x, y, button);
                }
                return true;
            }

            @Override
            public void renderBack(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
                guiGraphics.renderOutline(left - 2, top - 2, width - 1, 26, NordColors.POLAR_NIGHT_4.rgba());
            }

            @Override
            public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
                gridLayout.setPosition(left, top);
                children.forEach(w -> w.render(guiGraphics, mouseX, mouseY, partialTick));
            }
        }
    }
}
