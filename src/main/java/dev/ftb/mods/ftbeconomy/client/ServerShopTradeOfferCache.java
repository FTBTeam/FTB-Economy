package dev.ftb.mods.ftbeconomy.client;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;

import java.util.Collection;
import java.util.List;

public enum ServerShopTradeOfferCache {
    INSTANCE;

    private final Multimap<TradeResource, TradeOffer> input = HashMultimap.create();
    private final Multimap<TradeResource, TradeOffer> output = HashMultimap.create();
    private boolean refreshNeeded = true;

    public void clear() {
        input.clear();
        output.clear();

        refreshNeeded = true;
    }

    public List<TradeOffer> getOffersAskingFor(TradeResource resource) {
        rebuildIfNeeded();
        return List.copyOf(input.get(resource));
    }

    public List<TradeOffer> getOffersProviding(TradeResource resource) {
        rebuildIfNeeded();
        return List.copyOf(output.get(resource));
    }

    private void rebuildIfNeeded() {
        if (refreshNeeded) {
            SyncedResources.getAllServerShopOffers().forEach(offer -> {
                offer.asking().shipments().forEach(shipment -> input.put(shipment.resource(), offer));
                offer.offering().shipments().forEach(shipment -> output.put(shipment.resource(), offer));
            });
            refreshNeeded = false;
        }
    }
}
