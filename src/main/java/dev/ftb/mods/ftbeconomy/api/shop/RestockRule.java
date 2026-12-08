package dev.ftb.mods.ftbeconomy.api.shop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResource;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

/**
 * Server shops maintain a list of restock rules which are processed regularly by the server to automatically adjust
 * stock levels of certain resources toward a desired level.
 *
 * @param resource the trade resource to maintain
 * @param adjustment the amount to adjust the quantity of the resource by
 * @param targetAmount the amount which should be kept in stock
 * @param interval the frequency (in ticks) to make adjustments
 * @param allowAdjustDown if true, stock amounts may be adjusted downward as well as upward to satisfy the target amount
 */
public record RestockRule(TradeResource resource, long adjustment, long targetAmount, long interval, boolean allowAdjustDown) implements Comparable<RestockRule> {
    public static final Codec<RestockRule> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            TradeResource.CODEC.fieldOf("resource").forGetter(RestockRule::resource),
            Codec.LONG.fieldOf("adjustment").forGetter(RestockRule::adjustment),
            Codec.LONG.fieldOf("target_amount").forGetter(RestockRule::targetAmount),
            Codec.LONG.fieldOf("interval").forGetter(RestockRule::interval),
            Codec.BOOL.optionalFieldOf("allow_adjust_down", false).forGetter(RestockRule::allowAdjustDown)
    ).apply(builder, RestockRule::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, RestockRule> STREAM_CODEC = StreamCodec.composite(
            TradeResource.STREAM_CODEC, RestockRule::resource,
            ByteBufCodecs.VAR_LONG, RestockRule::adjustment,
            ByteBufCodecs.VAR_LONG, RestockRule::targetAmount,
            ByteBufCodecs.VAR_LONG, RestockRule::interval,
            ByteBufCodecs.BOOL, RestockRule::allowAdjustDown,
            RestockRule::new
    );

    public static final RestockRule NONE = new RestockRule(
            // the resource here is arbitrary
            FTBCoinResource.INSTANCE, 0L, 0L, 0L, false
    );

    public boolean isEmpty() {
        return targetAmount == 0L;
    }

    public Icon getIcon() {
        return isEmpty() ? Icons.REMOVE_GRAY : resource.getIcon();
    }

    @Override
    public int compareTo(@NotNull RestockRule o) {
        return TradeResource.COMPARE_BY_DESC.compare(resource, o.resource);
    }
}
