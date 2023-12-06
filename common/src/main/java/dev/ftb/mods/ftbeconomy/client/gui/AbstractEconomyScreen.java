package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.client.util.GuiUtil;
import dev.ftb.mods.ftbeconomy.net.RequestGUIChangeMessage;
import dev.ftb.mods.ftbeconomy.net.RequestGUIChangeMessage.OpenOp;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu;
import dev.ftb.mods.ftblibrary.ui.misc.NordColors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public abstract class AbstractEconomyScreen<BE extends AbstractEconomyBlockEntity, M extends AbstractEconomyMenu<BE>>
        extends AbstractContainerScreen<M>
        implements SyncListeningScreen
{
    private final BE blockEntity;
    private Component problem = null;
    private int problemTimer = 0;

    public AbstractEconomyScreen(M abstractContainerMenu, Inventory inventory, Component component) {
        super(abstractContainerMenu, inventory, component);

        blockEntity = getMenu().getBlockEntity();
    }

    @Override
    protected void init() {
        super.init();

        Component txt = Component.literal(getMenu().getShopDisplayName());
        int w = font.width(txt);
        if (Minecraft.getInstance().player.hasPermissions(2)) {
            // TODO handle case where no block entity (using shopping tablet)
            BlockPos pos = blockEntity == null ? null : blockEntity.getBlockPos();
            addRenderableWidget(Button.builder(txt, b -> new RequestGUIChangeMessage(pos, OpenOp.OPEN_SHOP_SELECT).sendToServer())
                    .pos(leftPos + imageWidth - 10 - w, topPos + 2)
                    .size(w + 8, 16)
                    .tooltip(Tooltip.create(Component.literal("Change Connected Shop"))).build());
        } else {
            addRenderableWidget(new StringWidget(leftPos + imageWidth - 16 - w, topPos + 2, txt, font));
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();

        if (problemTimer > 0 && problem != null && --problemTimer == 0) {
            problem = null;
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int i, int j) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, NordColors.SNOW_STORM_0.rgb(), false);

        if (problem != null) {
            int w = font.width(problem);
            guiGraphics.drawString(font, problem, (imageWidth - w) / 2, - font.lineHeight - 2, NordColors.ORANGE.rgb());
        }
    }

    @Override
    public void notifyProblem(Component problem) {
        this.problem = problem;
        problemTimer = 60;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        getList().render(guiGraphics, mouseX, mouseY, partialTick);

        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        GuiUtil.drawPanel(guiGraphics, new Rect2i(leftPos, topPos, imageWidth, imageHeight),
                NordColors.POLAR_NIGHT_1.withAlpha(255).rgba(), NordColors.POLAR_NIGHT_1.withAlpha(255).rgba(), GuiUtil.BorderStyle.OUTSET, 2);
        GuiUtil.drawPanel(guiGraphics, new Rect2i(leftPos + 7, getListTop(), getListWidth() + 8, getListHeight()),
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

        menu.repositionSlots(imageWidth, imageHeight);

        getList().updateSize(161, getListHeight(), topPos + 20, topPos + 20 + getListHeight());
        getList().setLeftPos(leftPos);

        this.repositionElements();
    }


    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        // because AbstractContainerScreen swallows mouse drag events
        return getList().mouseDragged(mx, my, button, dx, dy) || super.mouseDragged(mx, my, button, dx, dy);
    }

    protected abstract AbstractSelectionList<?> getList();

    protected abstract int getListWidth();

    protected abstract int getListHeight();

    protected int getListTop() {
        return topPos + 20;
    }

}
