package dev.ftb.mods.ftbeconomy.client.gui;

import dev.ftb.mods.ftbeconomy.net.ChangeShopMessage;
import dev.ftb.mods.ftbeconomy.net.RequestGUIChangeMessage;
import dev.ftb.mods.ftbeconomy.net.RequestGUIChangeMessage.OpenOp;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.*;
import dev.ftb.mods.ftblibrary.ui.misc.NordColors;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class AbstractEconomyScreen<BE extends AbstractEconomyBlockEntity, M extends AbstractEconomyMenu<BE>>
        extends BaseMenuScreen<M>
        implements SyncListeningScreen
{
    private final BE blockEntity;
    private final Component title;
    private final SimpleTextButton shopSelector;
    private final TextField shopLabel;

    private Component problem = null;
    private int problemTimer = 0;

    public AbstractEconomyScreen(M menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory);

        blockEntity = menu.getBlockEntity();
        this.title = title;

        Component txt = Component.literal(menu.getShopDisplayName()).append(" ▼");
        shopLabel = new TextField(this).setText(txt);
        shopSelector = SimpleTextButton.create(this, txt, Icon.empty(),
                btn -> PacketDistributor.sendToServer(new RequestGUIChangeMessage(Optional.of(blockEntity.getBlockPos()), OpenOp.OPEN_SHOP_SELECT)),
                Component.literal("Change Connected Shop")
        );
    }

    @Override
    public void addWidgets() {
        if (shouldShowServerShops()) {
            add(shopSelector);
        } else {
            add(shopLabel);
        }
    }

    @Override
    public void alignWidgets() {
        shopLabel.setPos(width - shopLabel.width - 5, 4);
        shopSelector.setPos(width - shopSelector.width - 2, 2);
        shopSelector.setHeight(16);

        menu.repositionSlots(width, height);
    }

    @Override
    public void tick() {
        super.tick();

        if (problemTimer > 0 && problem != null && --problemTimer == 0) {
            problem = null;
        }
    }

    @Override
    public void drawBackground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        super.drawBackground(graphics, theme, x, y, w, h);

        // inset panel for resource list
        NordColors.POLAR_NIGHT_0.draw(graphics, x + 5, y + getListTop(), getListWidth(), getListHeight());
        GuiHelper.drawRectWithShade(graphics,x + 5, y + getListTop(), getListWidth(), getListHeight(), NordColors.POLAR_NIGHT_0, -16);
    }

    @Override
    public void drawForeground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        super.drawForeground(graphics, theme, x, y, w, h);

        getTheme().drawString(graphics, title, x + 5, y + 5, NordColors.SNOW_STORM_0.rgb());

        if (problem != null) {
            int txtW = getTheme().getStringWidth(problem);
            getTheme().drawString(graphics, problem.copy().withStyle(NordColors.ORANGE.toStyle()), x + (width - txtW) / 2, y - getTheme().getFontHeight() - 2, Theme.SHADOW);
        }
    }

    @Override
    public void notifyProblem(Component problem) {
        this.problem = problem;
        problemTimer = 60;
    }

    public void showShopSelectionPanel(List<String> shopNames) {
        if (shouldShowServerShops()) {
            String playerName = Minecraft.getInstance().player.getGameProfile().getName();

            ContextMenu menu = new ContextMenu(this, Util.make(new ArrayList<>(), list -> {
                list.add(new ContextMenuItem(Component.literal(playerName), Icons.PLAYER,
                        btn -> sendShopChange(playerName, false)));
                shopNames.forEach(name -> list.add(new ContextMenuItem(Component.literal(name), Icons.GLOBE,
                        btn -> sendShopChange(name, true))));
            }));

            pushModalPanel(menu);
            menu.setPos(shopSelector.getPosX(), shopSelector.getPosY() + shopSelector.height + 1);
        }
    }

    private void sendShopChange(String shopName, boolean isServer) {
        if (!shopName.equals(menu.getShopDisplayName())) {
            BlockPos pos = blockEntity == null ? null : blockEntity.getBlockPos();
            PacketDistributor.sendToServer(new ChangeShopMessage(shopName, isServer, Optional.ofNullable(pos)));
        }
    }

    protected abstract int getListWidth();

    protected abstract int getListHeight();

    protected int getListTop() {
        return 20;
    }

    public boolean shouldShowServerShops() {
        // TODO implement a more sophisticated permission-based check (FTB Ranks maybe?)
        return Minecraft.getInstance().player.hasPermissions(2);
    }

    public boolean isOwnShop() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getUUID().equals(menu.getShopOwnerId());
    }
}
