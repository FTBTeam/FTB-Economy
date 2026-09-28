package dev.ftb.mods.ftbeconomy.shop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;

public record RestockRule(TradeResourceKey key, long amount, long maxAmount, long interval) {
    public static final Codec<RestockRule> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            TradeResourceKey.CODEC.fieldOf("key").forGetter(RestockRule::key),
            Codec.LONG.fieldOf("amount").forGetter(RestockRule::amount),
            Codec.LONG.fieldOf("max_amount").forGetter(RestockRule::maxAmount),
            Codec.LONG.fieldOf("interval").forGetter(RestockRule::interval)
    ).apply(builder, RestockRule::new));

//    public static Optional<RestockRule> fromNBT(CompoundTag tag) {
//        return TradeResourceKey.fromNBT(tag.getCompound("key")).map(key ->new RestockRule(
//                key,
//                tag.getLong("amount"),
//                tag.getLong("max_amount"),
//                tag.getLong("interval")
//        ));
//    }
//
//    public CompoundTag toNBT() {
//        return Util.make(MiscUtil.singleLineSNBT(), tag -> {
//            tag.put("key", TradeResourceKey.toNBT(key));
//            tag.putLong("amount", amount);
//            tag.putLong("max_amount", maxAmount);
//            tag.putLong("interval", interval);
//        });
//    }
}
