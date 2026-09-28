package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.function.BiFunction;

public abstract class AbstractC2SResourceMessage implements CustomPacketPayload {
    protected final TradeResourceKey key;
    protected final long amount;

    static <T extends AbstractC2SResourceMessage> StreamCodec<RegistryFriendlyByteBuf, T> streamCodec(BiFunction<TradeResourceKey, Long, T> factory) {
        return StreamCodec.composite(
                TradeResourceKey.STREAM_CODEC, m -> m.key,
                ByteBufCodecs.VAR_LONG, m -> m.amount,
                factory
        );
    }

    public AbstractC2SResourceMessage(TradeResourceKey key, long amount) {
        this.key = key;
        this.amount = amount;
    }
}
