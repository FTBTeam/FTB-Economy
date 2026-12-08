package dev.ftb.mods.ftbeconomy.client.gui;

import com.mojang.authlib.GameProfile;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.net.RequestChangeShopMessage;
import dev.ftb.mods.ftbeconomy.net.RequestShopListMessage;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu.Source;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.*;
import dev.ftb.mods.ftblibrary.ui.misc.NordColors;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.*;

public abstract class AbstractEconomyScreen<BE extends AbstractEconomyBlockEntity, M extends AbstractEconomyMenu<BE>>
        extends BaseMenuScreen<M>
        implements SyncListeningScreen
{
    protected static final int MAX_SCREEN_WIDTH = 500;

    private final BE blockEntity;
    private final Component title;
    private final Button shopSelectorBtn;

    private Component problem = null;
    private int problemTimer = 0;

    public AbstractEconomyScreen(M menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory);

        blockEntity = menu.getBlockEntity();
        this.title = title;

        shopSelectorBtn = new SimpleButton(this, Component.translatable("ftbeconomy.gui.select_shop"), Icons.SETTINGS.withBorder(Color4I.DARK_GRAY, true), (b, mb) -> {
            if (blockEntity != null) {
                PacketDistributor.sendToServer(RequestShopListMessage.INSTANCE);
            }
        }
        );
    }

    @Override
    public void addWidgets() {
        if (shouldShowShopSelector()) {
            add(shopSelectorBtn);
        }
    }

    @Override
    public void alignWidgets() {
        if (shouldShowShopSelector()) {
            shopSelectorBtn.setPosAndSize(2, 2, 12, 12);
        }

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

        Component txt = title.copy().append(" ").append(ComponentUtils.wrapInSquareBrackets(menu.getShopDisplayName()));
        getTheme().drawString(graphics, txt, x + (shouldShowShopSelector() ? 17 : 5), y + 4, 0);

        if (problem != null) {
            int txtW = getTheme().getStringWidth(problem);
            getTheme().drawString(graphics, problem.copy().withStyle(ChatFormatting.GOLD), x + (width - txtW) / 2, y - getTheme().getFontHeight() - 2, Theme.SHADOW);
        }
    }

    @Override
    public void notifyProblem(Component problem) {
        this.problem = problem;
        problemTimer = 60;
    }

    public void showShopSelectionPanel(Map<String, UUID> shopNames) {
        if (shouldShowShopSelector()) {
            GameProfile gameProfile = Minecraft.getInstance().player.getGameProfile();

            ContextMenu menu = new ContextMenu(this, Util.make(new ArrayList<>(), list -> {
                list.add(new ContextMenuItem(Component.literal(gameProfile.getName()), Icons.PLAYER,
                        btn -> sendShopChange(gameProfile.getId(), false)));
                shopNames.keySet().stream().sorted().forEach(name ->
                        list.add(new ContextMenuItem(Component.literal(name), Icons.GLOBE, btn ->
                                sendShopChange(shopNames.get(name), true))));
            }));

            pushModalPanel(menu);
            menu.setPos(shopSelectorBtn.getPosX(), shopSelectorBtn.getPosY() + shopSelectorBtn.height + 1);
        }
    }

    private void sendShopChange(UUID shopId, boolean isServer) {
        if (!shopId.equals(menu.getShopId())) {
            PacketDistributor.sendToServer(new RequestChangeShopMessage(shopId, isServer));
        }
    }

    protected abstract int getListWidth();

    protected abstract int getListHeight();

    protected int getListTop() {
        return 20;
    }

    public boolean shouldShowShopSelector() {
        Player player = Minecraft.getInstance().player;
        return player != null
                && FTBEconomyAPI.playerHasShopAdminRights(player)
                && menu.getSource().type() != Source.Type.COMMAND;
    }

    public boolean isOwnShop() {
        Player player = Minecraft.getInstance().player;
        return player != null && player.getUUID().equals(menu.getShopId());
    }

    public boolean isServerShop() {
        return menu.isServerShop();
    }

    public Component getShopDisplayName() {
        return menu.getShopDisplayName();
    }
}
