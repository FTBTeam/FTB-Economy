package dev.ftb.mods.ftbeconomy.shop;

import com.google.common.base.Preconditions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.resource.TradeResourceBundleImpl;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Objects;
import java.util.UUID;

public class TradeOfferImpl implements TradeOffer {
    // Note: the shop ID is not serialized to disk, but is sent to the client during sync
    public static final Codec<TradeOfferImpl> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.LONG.fieldOf("id").forGetter(TradeOffer::getOfferId),
            TradeResourceBundleImpl.CODEC.fieldOf("offering").forGetter(TradeOffer::offering),
            TradeResourceBundleImpl.CODEC.fieldOf("asking").forGetter(TradeOffer::asking),
            Codec.BOOL.optionalFieldOf("infinite", false).forGetter(TradeOffer::areOfferedResourcesInfinite)
    ).apply(builder, TradeOfferImpl::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, TradeOffer> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, TradeOffer::getOfferId,
            TradeResourceBundleImpl.STREAM_CODEC, TradeOffer::offering,
            TradeResourceBundleImpl.STREAM_CODEC, TradeOffer::asking,
            UUIDUtil.STREAM_CODEC, offer -> offer.getShop().getOwnerId(),
            ByteBufCodecs.BOOL, TradeOffer::areOfferedResourcesInfinite,
            TradeOfferImpl::new
    );

    private final Lazy<Shop> shop = Lazy.of(this::initShop);
    private final long id;
    private final TradeResourceBundle offering;
    private final TradeResourceBundle asking;
    private final int hash;
    private final boolean infinite;
    private UUID shopId;

    private TradeOfferImpl(long id, TradeResourceBundle offering, TradeResourceBundle asking, boolean infinite) {
        this.id = id;
        this.offering = offering;
        this.asking = asking;

        hash = Objects.hash(id);
        this.infinite = infinite;
    }

    private TradeOfferImpl(long id, TradeResourceBundle offering, TradeResourceBundle asking, UUID shopId, boolean infinite) {
        this(id, offering, asking, infinite);

        this.shopId = shopId;
    }

    public static TradeOfferImpl createForShop(Shop shop, TradeResourceBundle offering, TradeResourceBundle asking, boolean infinite) {
        return new TradeOfferImpl(makeRandomId(shop), offering, asking, infinite).setShopId(shop.getOwnerId());
    }

    public static TradeOfferImpl createClientside(UUID shopId, TradeResourceBundle offering, TradeResourceBundle asking, boolean infinite) {
        return new TradeOfferImpl(0, offering, asking, infinite).setShopId(shopId);
    }

    public static TradeOfferImpl copyOf(TradeOffer offer) {
        return new TradeOfferImpl(offer.getOfferId(), offer.offering(), offer.asking(), offer.areOfferedResourcesInfinite())
                .setShopId(offer.getShopId());
    }

    public static TradeOffer copyOf(TradeOffer offer, TradeResourceBundle offering, TradeResourceBundle asking, boolean infinite) {
        return new TradeOfferImpl(offer.getOfferId(), offering, asking, infinite)
                .setShopId(offer.getShopId());
    }

    private static long makeRandomId(Shop shop) {
        long id;
        do {
            id = Math.abs(RandomSource.create().nextLong());
        } while (id == 0L || shop.getOfferById(id).isPresent());
        return id;
    }

    @Override
    public Shop getShop() {
        return shop.get();
    }

    private Shop initShop() {
        // the shop should always be valid at this point
        return FTBEconomyAPI.api().getShopManager().getShop(shopId).orElseThrow();
    }

    public TradeOfferImpl setShopId(UUID shopId) {
        // called as soon as the offer is created, either from deserialization or directly
        // shopId is not a final field because it isn't serialized as part of the offer data
        Preconditions.checkState(this.shopId == null, "can't change shop ID after initial set!");
        this.shopId = shopId;
        return this;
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
    public boolean areOfferedResourcesInfinite() {
        return infinite;
    }

    @Override
    public UUID getShopId() {
        return shopId;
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
