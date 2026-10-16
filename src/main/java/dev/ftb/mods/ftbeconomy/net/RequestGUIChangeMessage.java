package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.ServerShop;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;
import java.util.Optional;

/**
 * Sent by client from GUI to notify a new GUI needs to be opened. Server is always informed about a change in GUI,
 * even if the new GUI doesn't use a menu, since an existing menu may need to be closed server-side.
 */
public record RequestGUIChangeMessage(Optional<BlockPos> pos, OpenOp op) implements CustomPacketPayload {
    static final Type<RequestGUIChangeMessage> TYPE = new Type<>(FTBEconomyAPI.id("request_gui_change"));
    public static final StreamCodec<FriendlyByteBuf, RequestGUIChangeMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(BlockPos.STREAM_CODEC), RequestGUIChangeMessage::pos,
            NeoForgeStreamCodecs.enumCodec(OpenOp.class), RequestGUIChangeMessage::op,
            RequestGUIChangeMessage::new
    );
    static void handle(RequestGUIChangeMessage message, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer sp) {
            switch (message.op) {
                case OPEN_SHOP_SELECT -> {
                    // only admins in creative mode can change the shop a block is connected to
                    if (sp.hasPermissions(Commands.LEVEL_GAMEMASTERS) && sp.isCreative()) {
                        message.pos.ifPresent(pos -> {
                            List<String> shops = FTBEconomyAPI.api().getShopManager().allServerShops().stream().map(ServerShop::getShortName).toList();
                            PacketDistributor.sendToPlayer(sp, new OpenShopSelectMessage(pos, shops));
                        });
                    }
                }
                case OPEN_ADD_TRADE, OPEN_CHECKOUT ->
                        message.pos.ifPresent(pos -> PacketDistributor.sendToPlayer(sp, new OpenNonMenuScreenMessage(pos, message.op)));
                case REOPEN_ORIGINAL ->
                        message.pos.ifPresentOrElse(
                        pos -> {
                            if (sp.level().getBlockEntity(pos) instanceof AbstractEconomyBlockEntity be) {
                                be.onOpenGuiServerSide(sp);
                                sp.openMenu(be, be::writeMenuData);
                            }
                        },
                        () -> {
                            // TODO handle case where no block (opened from item)
                        }
                );
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public enum OpenOp {
        OPEN_SHOP_SELECT,
        OPEN_ADD_TRADE,
        OPEN_CHECKOUT,
        REOPEN_ORIGINAL
    }
}
