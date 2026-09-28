package dev.ftb.mods.ftbeconomy.resource;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;

import java.util.Collections;
import java.util.Map;

public class ShadowResourceStore implements ResourceStore {
    private final ResourceStore wrapped;
    private final Map<TradeResourceKey, Long> shadow;
    private Map<TradeResourceKey, Long> allStoreView = null;

    public ShadowResourceStore(ResourceStore wrapped) {
        this.wrapped = wrapped;

        shadow = new Object2LongOpenHashMap<>();
    }

    @Override
    public long getStoredAmount(TradeResourceKey resource) {
        return shadow.getOrDefault(resource, wrapped.getStoredAmount(resource));
    }

    @Override
    public Map<TradeResourceKey, Long> getAllStored() {
        return Collections.unmodifiableMap(getAllStoreView());
    }

    @Override
    public boolean adjustStock(TradeResourceKey resource, long adjustment) {
        allStoreView = null;
        shadow.putIfAbsent(resource, wrapped.getStoredAmount(resource));

        return ResourceStoreImpl.doAdjustment(resource, adjustment, shadow, false);
    }

    @Override
    public long setStock(TradeResourceKey resource, long level) {
        long prev = getStoredAmount(resource);
        shadow.put(resource, level);
        return prev;
    }

    @Override
    public int usedSlots() {
        return getAllStoreView().size();
    }

    private Map<TradeResourceKey, Long> getAllStoreView() {
        if (allStoreView == null) {
            allStoreView = new Object2LongOpenHashMap<>(wrapped.getAllStored());
            shadow.forEach((resource,amount) ->
                    allStoreView.merge(resource, amount, (l1, l2) -> l2));
        }
        return allStoreView;
    }

    @Override
    public void clear() {
        shadow.clear();
        wrapped.getAllStored().keySet().forEach(resource -> shadow.put(resource, 0L));
    }

    @Override
    public boolean moveResources(ResourceStore other, Shipment shipment, int units) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean moveResources(ResourceStore other, TradeResourceBundle bundle, int units) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Shop.StoreType getStoreType() {
        return Shop.StoreType.UNKNOWN;
    }

    @Override
    public int maxSlots() {
        return wrapped.maxSlots();
    }

    public void commit() {
        shadow.forEach(wrapped::setStock);
    }
}
