package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.simple.BaseC2SMessage;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import net.minecraft.network.FriendlyByteBuf;

public abstract class AbstractC2SResourceMessage extends BaseC2SMessage {
    protected final TradeResourceKey<?> key;
    protected final long amount;

    public AbstractC2SResourceMessage(TradeResourceKey<?> key, long amount) {
        this.key = key;
        this.amount = amount;
    }

    public AbstractC2SResourceMessage(FriendlyByteBuf buf) {
        key = TradeResourceKey.fromNetwork(buf).orElse(null);
        amount = buf.readLong();
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        TradeResourceKey.toNetwork(buf, key);
        buf.writeLong(amount);
    }
}
