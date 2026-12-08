package dev.ftb.mods.ftbeconomy.resource;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Collections;
import java.util.Map;

/**
 * A shadow resource store is used during transactions to track changes to a wrapped resource store without affecting
 * the wrapped store directly. Changes in this shadow store are either discarded or copied back to the real store,
 * depending on the transaction outcome.
 */
public class ShadowResourceStore implements ResourceStore {
    private final ResourceStore wrapped;
    private final Map<TradeResource, Long> shadow;
    private final Lazy<Map<TradeResource, Long>> allStoreView = Lazy.of(this::buildAllStoreView);

    public ShadowResourceStore(ResourceStore wrapped) {
        this.wrapped = wrapped;

        shadow = new Object2LongOpenHashMap<>();
    }

    @Override
    public long getStoredAmount(TradeResource resource) {
        return shadow.getOrDefault(resource, wrapped.getStoredAmount(resource));
    }

    @Override
    public Map<TradeResource, Long> getAllStored() {
        return Collections.unmodifiableMap(allStoreView.get());
    }

    @Override
    public boolean adjustStock(TradeResource resource, long adjustment) {
        allStoreView.invalidate();
        shadow.putIfAbsent(resource, wrapped.getStoredAmount(resource));

        return ResourceStoreImpl.doAdjustment(resource, adjustment, shadow, false);
    }

    @Override
    public long setStock(TradeResource resource, long level) {
        long prev = getStoredAmount(resource);
        shadow.put(resource, level);
        return prev;
    }

    @Override
    public int usedSlots() {
        return getAllStored().size();
    }

    private Map<TradeResource, Long> buildAllStoreView() {
        var res = new Object2LongOpenHashMap<>(wrapped.getAllStored());
        shadow.forEach((resource,amount) ->
                res.mergeLong(resource, amount, (l1, l2) -> l2));
        return res;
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
        return Shop.StoreType.ADHOC;
    }

    @Override
    public boolean isEmpty() {
        return getAllStored().isEmpty();
    }

    @Override
    public int maxSlots() {
        return wrapped.maxSlots();
    }

    public void commit() {
        shadow.forEach(wrapped::setStock);
    }
}
