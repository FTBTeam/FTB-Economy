package dev.ftb.mods.ftbeconomy.shop;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import java.util.*;
import java.util.function.Supplier;

public class TradeOfferIndex {
    private final Map<TradeResourceKey<?>, Set<TradeOffer>> offeringIndex = new Object2ObjectOpenHashMap<>();
    private final Map<TradeResourceKey<?>, Set<TradeOffer>> askingIndex = new Object2ObjectOpenHashMap<>();
    private final Supplier<Long2ObjectMap<? extends TradeOffer>> offerSupplier;
    private boolean needRebuild = true;

    public TradeOfferIndex(Supplier<Long2ObjectMap<? extends TradeOffer>> offerSupplier) {
        this.offerSupplier = offerSupplier;
    }

    public Set<TradeOffer> getTradesOffering(TradeResourceKey<?> resource) {
        maybeBuildIndexes();
        Set<TradeOffer> offers = offeringIndex.get(resource);
        return offers == null ? Set.of() : Collections.unmodifiableSet(offers);
    }

    public Collection<TradeOffer> getTradesAsking(TradeResourceKey<?> resource) {
        maybeBuildIndexes();
        Set<TradeOffer> offers = askingIndex.get(resource);
        return offers == null ? Set.of() : Collections.unmodifiableSet(offers);
    }

    public void invalidate() {
        needRebuild = true;
    }

    private void maybeBuildIndexes() {
        if (needRebuild) {
            offeringIndex.clear();
            askingIndex.clear();
            offerSupplier.get().values().forEach(offer -> {
                for (Shipment<?> s : offer.offering().getResources()) {
                    offeringIndex.computeIfAbsent(s.key(), k -> new HashSet<>()).add(offer);
                }
                for (Shipment<?> s : offer.asking().getResources()) {
                    askingIndex.computeIfAbsent(s.key(), k -> new HashSet<>()).add(offer);
                }
            });
            needRebuild = false;
        }
    }
}
