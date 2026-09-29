package dev.ftb.mods.ftbeconomy.shop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;

public record RestockRule(TradeResource key, long amount, long maxAmount, long interval) {
    public static final Codec<RestockRule> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            TradeResource.CODEC.fieldOf("key").forGetter(RestockRule::key),
            Codec.LONG.fieldOf("amount").forGetter(RestockRule::amount),
            Codec.LONG.fieldOf("max_amount").forGetter(RestockRule::maxAmount),
            Codec.LONG.fieldOf("interval").forGetter(RestockRule::interval)
    ).apply(builder, RestockRule::new));
}
