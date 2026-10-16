package dev.ftb.mods.ftbeconomy.resource;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;

import java.util.Map;

public enum InfiniteResourceStore implements ResourceStore {
    INSTANCE;

    @Override
    public long getStoredAmount(TradeResource resource) {
        return resource.naturalStackSize();
    }

    @Override
    public Map<TradeResource, Long> getAllStored() {
        return Map.of();
    }

    @Override
    public boolean adjustStock(TradeResource resource, long adjustment) {
        return true;
    }

    @Override
    public long setStock(TradeResource resource, long level) {
        return level;
    }

    @Override
    public int usedSlots() {
        return Integer.MAX_VALUE;
    }

    @Override
    public void clear() {
    }

    @Override
    public boolean moveResources(ResourceStore other, Shipment shipment, int units) {
        return ResourceStoreImpl.moveShipment(this, other, shipment, units);
    }

    @Override
    public boolean moveResources(ResourceStore other, TradeResourceBundle bundle, int units) {
        return ResourceStoreImpl.moveBundle(this, other, bundle, units);
    }

    @Override
    public Shop.StoreType getStoreType() {
        return Shop.StoreType.ADHOC;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }
}
