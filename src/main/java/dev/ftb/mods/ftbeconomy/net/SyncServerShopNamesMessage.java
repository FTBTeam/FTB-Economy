package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public record SyncServerShopNamesMessage(Map<UUID, Component> recs, SyncTradeOffersMessage.SyncOp op) implements CustomPacketPayload {
    static final Type<SyncServerShopNamesMessage> TYPE = new Type<>(FTBEconomyAPI.id("sync_server_shop_names"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncServerShopNamesMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, UUIDUtil.STREAM_CODEC, ComponentSerialization.STREAM_CODEC), SyncServerShopNamesMessage::recs,
            NeoForgeStreamCodecs.enumCodec(SyncTradeOffersMessage.SyncOp.class), SyncServerShopNamesMessage::op,
            SyncServerShopNamesMessage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncServerShopNamesMessage message, IPayloadContext context) {
        SyncedResources.updateServerNames(message.recs, message.op);
    }
}
