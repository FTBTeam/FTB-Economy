package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncPlayerBalanceMessage(long balance) implements CustomPacketPayload {
    static final Type<SyncPlayerBalanceMessage> TYPE = new Type<>(FTBEconomyAPI.id("sync_player_balance"));
    public static final StreamCodec<FriendlyByteBuf, SyncPlayerBalanceMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, SyncPlayerBalanceMessage::balance,
            SyncPlayerBalanceMessage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncPlayerBalanceMessage message, IPayloadContext context) {
        SyncedResources.updatePlayerBalance(message.balance);
    }
}
