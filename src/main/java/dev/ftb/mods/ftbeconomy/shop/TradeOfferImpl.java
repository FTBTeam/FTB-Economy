package dev.ftb.mods.ftbeconomy.shop;

import com.google.common.base.Preconditions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.resource.TradeResourceBundleImpl;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;

import java.util.Objects;

public class TradeOfferImpl implements TradeOffer {
    public static final Codec<TradeOfferImpl> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.LONG.fieldOf("id").forGetter(TradeOffer::getOfferId),
            TradeResourceBundleImpl.CODEC.fieldOf("offering").forGetter(TradeOffer::offering),
            TradeResourceBundleImpl.CODEC.fieldOf("asking").forGetter(TradeOffer::asking)
    ).apply(builder, TradeOfferImpl::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, TradeOffer> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, TradeOffer::getOfferId,
            TradeResourceBundleImpl.STREAM_CODEC, TradeOffer::offering,
            TradeResourceBundleImpl.STREAM_CODEC, TradeOffer::asking,
            TradeOfferImpl::new
    );

    private Shop shop;
    private final long id;
    private final TradeResourceBundle offering;
    private final TradeResourceBundle asking;
    private final int hash;

    public TradeOfferImpl(long id, TradeResourceBundle offering, TradeResourceBundle asking) {
        this.id = id;
        this.offering = offering;
        this.asking = asking;

        hash = Objects.hash(id);
    }

    public static TradeOfferImpl createForShop(Shop shop, TradeResourceBundle offering, TradeResourceBundle asking) {
        var offer = new TradeOfferImpl(makeRandomId(shop), offering, asking);
        offer.setShop(shop);
        return offer;
    }

    private static long makeRandomId(Shop shop) {
        long id;
        do {
            id = Math.abs(RandomSource.create().nextLong());
        } while (shop.getOfferById(id).isPresent());
        return id;
    }

    @Override
    public Shop getShop() {
        return shop;
    }

    public void setShop(Shop shop) {
        Preconditions.checkState(this.shop == null, "can't change shop after initial set!");
        this.shop = shop;
    }

    @Override
    public long getOfferId() {
        return id;
    }

    @Override
    public TradeResourceBundle offering() {
        return offering;
    }

    @Override
    public TradeResourceBundle asking() {
        return asking;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TradeOfferImpl that = (TradeOfferImpl) o;
        return hash == that.hash;
    }

    @Override
    public int hashCode() {
        return hash;
    }
}
