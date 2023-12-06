package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.client.util.GuiUtil;
import dev.ftb.mods.ftbeconomy.net.ChangeShopMessage;
import dev.ftb.mods.ftbeconomy.net.RequestGUIChangeMessage;
import dev.ftb.mods.ftbeconomy.net.RequestGUIChangeMessage.OpenOp;
import dev.ftb.mods.ftblibrary.ui.misc.NordColors;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.List;

public class ShopSelectionScreen extends Screen {
    private final BlockPos pos;
    private final List<String> serverShopNames;

    private ShopList shopList;
    private Rect2i panelRect, listRect;

    public ShopSelectionScreen(BlockPos pos, List<String> serverShopNames) {
        super(Component.translatable("ftbeconomy.gui.select_shop"));

        this.pos = pos;
        this.serverShopNames = serverShopNames;
    }

    @Override
    protected void init() {
        super.init();

        int listWidth = 150;
        int listHeight = height / 2;
        int panelWidth = listWidth + 8;
        int panelHeight = listHeight + 40;
        panelRect = new Rect2i((width - panelWidth) / 2, (height - panelHeight) / 2, panelWidth, panelHeight);
        listRect = new Rect2i(panelRect.getX() + 5, panelRect.getY() + 20, listWidth, listHeight);

        shopList = new ShopList(minecraft, listWidth, listHeight, listRect.getY(), listRect.getY() + listHeight);
        shopList.setLeftPos(panelRect.getX() + 5);
        shopList.setRenderBackground(false);
        shopList.setRenderTopAndBottom(false);

        addRenderableWidget(new StringWidget(getTitle(), font).setColor(NordColors.SNOW_STORM_0.rgba()))
                .setPosition(panelRect.getX() + 5, panelRect.getY() + 5);

        addWidget(shopList);

        LinearLayout l = new LinearLayout(panelRect.getX() + 5, panelRect.getY() + panelRect.getHeight() - 18,
                panelWidth - 10, 20, LinearLayout.Orientation.HORIZONTAL);
        l.addChild(Button.builder(Component.translatable("gui.done"), b -> onActivate()).size(60, 16).build());
        l.addChild(Button.builder(Component.translatable("gui.cancel"), b -> onClose()).size(60, 16).build());
        l.arrangeElements();
        l.visitWidgets(this::addRenderableWidget);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);

        GuiUtil.drawPanel(guiGraphics, panelRect,
                NordColors.POLAR_NIGHT_1.rgba(), NordColors.POLAR_NIGHT_1.rgba(), GuiUtil.BorderStyle.OUTSET, 2);
        GuiUtil.drawPanel(guiGraphics, listRect,
                NordColors.POLAR_NIGHT_0.rgba(), NordColors.POLAR_NIGHT_0.rgba(), GuiUtil.BorderStyle.INSET, 1);

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        shopList.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        new RequestGUIChangeMessage(pos, OpenOp.REOPEN_ORIGINAL).sendToServer();
    }

    private void onActivate() {
        if (shopList.getSelected() == null) {
            return;
        }

        new ChangeShopMessage(shopList.getSelected().name, shopList.getSelected().serverShop, pos).sendToServer();
    }

    private class ShopList extends AbstractSelectionList<ShopList.ShopEntry> {
        public ShopList(Minecraft minecraft, int width, int height, int top, int bottom) {
            super(minecraft, width, height, top, bottom, font.lineHeight + 6);

            addChildren();
        }

        private void addChildren() {
            children().add(new ShopEntry(minecraft.player.getGameProfile().getName(), false));
            children().addAll(serverShopNames.stream().sorted().map(name -> new ShopEntry(name, true)).toList());
        }

        @Override
        public void updateNarration(NarrationElementOutput narrationElementOutput) {
        }

        @Override
        public int getRowWidth() {
            return 150;
        }

        @Override
        protected int getScrollbarPosition() {
            return this.x1 + 8;
        }

        private class ShopEntry extends Entry<ShopEntry> {
            private final String name;
            private final boolean serverShop;
            private long lastClickTime;

            public ShopEntry(String name, boolean serverShop) {
                this.name = name;
                this.serverShop = serverShop;
            }

            @Override
            public void renderBack(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
                guiGraphics.hLine(left + 2, left + width - 5, top + height, NordColors.POLAR_NIGHT_1.rgba());
            }

            @Override
            public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
                guiGraphics.drawString(font, name, left + 5,top + 2, serverShop ? NordColors.SNOW_STORM_0.rgba() : NordColors.YELLOW.rgba());
            }

            @Override
            public boolean mouseClicked(double x, double y, int button) {
                ShopList.this.setSelected(this);

                if (Util.getMillis() - this.lastClickTime < 250L) {
                    ShopSelectionScreen.this.onActivate();
                    return true;
                } else {
                    this.lastClickTime = Util.getMillis();
                    return false;
                }
            }
        }
    }
}
