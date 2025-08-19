package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import dev.architectury.registry.menu.MenuRegistry;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * Sent by client from GUI to notify a new GUI needs to be opened. Server is always informed about a change in GUI,
 * even if the new GUI doesn't use a menu, since an existing menu may need to be closed server-side.
 */
public class RequestGUIChangeMessage extends BaseC2SMessage {
    private final BlockPos pos;
    private final OpenOp op;

    public RequestGUIChangeMessage(BlockPos pos, OpenOp op) {
        this.pos = pos;
        this.op = op;
    }

    public RequestGUIChangeMessage(FriendlyByteBuf buf) {
        pos = buf.readNullable(FriendlyByteBuf::readBlockPos);
        op = buf.readEnum(OpenOp.class);
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.REQUEST_GUI_CHANGE;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeNullable(pos, FriendlyByteBuf::writeBlockPos);
        buf.writeEnum(op);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (context.getPlayer() instanceof ServerPlayer sp) {
            switch (op) {
                case OPEN_SHOP_SELECT -> {
                    if (sp.hasPermissions(2)) {
                        // only admins can change the shop a block is connected to
                        List<String> shops = FTBEconomyAPI.api().getShopManager().allServerShops().stream().map(Shop::getDisplayName).toList();
//                        sp.closeContainer();
                        new OpenShopSelectMessage(pos, shops).sendTo(sp);
                    }
                }
                case OPEN_ADD_TRADE, OPEN_CHECKOUT -> {
//                    sp.closeContainer();
                    new OpenNonMenuScreenMessage(pos, op).sendTo(sp);
                }
                case REOPEN_ORIGINAL -> {
                    if (pos != null) {
                        if (sp.level().getBlockEntity(pos) instanceof AbstractEconomyBlockEntity be) {
                            be.onOpenGuiServerSide(sp);
                            MenuRegistry.openExtendedMenu(sp, be);
                        }
                    } else {
                        // TODO handle case where no block (opened from item)
                    }
                }
            }
        }
    }

    public enum OpenOp {
        OPEN_SHOP_SELECT,
        OPEN_ADD_TRADE,
        OPEN_CHECKOUT,
        REOPEN_ORIGINAL
    }
}
