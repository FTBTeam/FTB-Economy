package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

/**
 * Sent by server when opening a server shop. Since clients already know all server trades, we can just send the server
 * shop ID, rather than all trades in the shop.
 *
 * @param shopId the server shop UUID
 */
public record SyncServerShopTradesMessage(UUID shopId) implements CustomPacketPayload {
    static final Type<SyncServerShopTradesMessage> TYPE = new Type<>(FTBEconomyAPI.id("sync_server_shop_trades"));

    public static final StreamCodec<FriendlyByteBuf, SyncServerShopTradesMessage> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, SyncServerShopTradesMessage::shopId,
            SyncServerShopTradesMessage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncServerShopTradesMessage message, IPayloadContext ignoredContext) {
        SyncedResources.syncServerShopTrades(message.shopId);
    }
}
