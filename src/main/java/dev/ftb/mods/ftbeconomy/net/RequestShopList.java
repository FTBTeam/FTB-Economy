package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.ServerShop;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import net.minecraft.commands.Commands;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Sent by client from GUI to notify a new GUI needs to be opened. Server is always informed about a change in GUI,
 * even if the new GUI doesn't use a menu, since an existing menu may need to be closed server-side.
 */
public enum RequestShopList implements CustomPacketPayload {
    INSTANCE;

    static final Type<RequestShopList> TYPE = new Type<>(FTBEconomyAPI.id("request_gui_change"));
    public static final StreamCodec<FriendlyByteBuf, RequestShopList> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    static void handle(RequestShopList message, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer sp) {
            // only admins in creative mode can change the shop a block is connected to
            if (sp.hasPermissions(Commands.LEVEL_GAMEMASTERS) && sp.isCreative()) {
                Map<String, UUID> shops = FTBEconomyAPI.api().getShopManager().allServerShops().stream()
                        .collect(Collectors.toMap(ServerShop::getShortName, Shop::getOwnerId, (a, b) -> b));
                PacketDistributor.sendToPlayer(sp, new OpenShopSelectMessage(shops));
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
