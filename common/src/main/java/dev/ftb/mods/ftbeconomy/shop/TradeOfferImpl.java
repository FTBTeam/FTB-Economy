package dev.ftb.mods.ftbeconomy.shop;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.resource.TradeResourceBundleImpl;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;

import java.util.Objects;
import java.util.UUID;

public class TradeOfferImpl implements TradeOffer {
    private final UUID id;
    private final TradeResourceBundle offering;
    private final TradeResourceBundle asking;
    private final Shop shop;
    private final int hash;

    private TradeOfferImpl(Shop shop, UUID id, TradeResourceBundle offering, TradeResourceBundle asking) {
        this.shop = shop;
        this.id = id;
        this.offering = offering;
        this.asking = asking;

        hash = Objects.hash(id);
    }

    public static TradeOfferImpl create(Shop shop, TradeResourceBundle offering, TradeResourceBundle asking) {
        return new TradeOfferImpl(shop, UUID.randomUUID(), offering, asking);
    }

    @Override
    public Shop getShop() {
        return shop;
    }

    @Override
    public UUID getOfferId() {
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

    static class Serializer {
        public static CompoundTag toNBT(TradeOffer offer) {
            return Util.make(new CompoundTag(), tag -> {
                tag.putString("id", offer.getOfferId().toString());
                tag.put("offering", TradeResourceBundleImpl.Serializer.toNBT(offer.offering()));
                tag.put("asking", TradeResourceBundleImpl.Serializer.toNBT(offer.asking()));
            });
        }

        public static TradeOfferImpl fromNBT(Shop shop, CompoundTag tag) {
            UUID id = UUID.fromString(tag.getString("id"));
            TradeResourceBundle offering = TradeResourceBundleImpl.Serializer.fromNBT(tag.getCompound("offering"));
            TradeResourceBundle asking = TradeResourceBundleImpl.Serializer.fromNBT(tag.getCompound("asking"));
            return new TradeOfferImpl(shop, id, offering, asking);
        }
    }
}
