package dev.ftb.mods.ftbeconomy.resource;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.resource.TransactionContext;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyServerConfig;
import dev.ftb.mods.ftbeconomy.shop.ResourceStoreImpl;
import dev.ftb.mods.ftbeconomy.shop.ShadowResourceStore;

public class StorageSourceSink extends AbstractSourceSink<ResourceStore> {
    public StorageSourceSink(ResourceStore store) {
        super(() -> new ResourceStoreTxContext(store), () -> TransactionContext.passThrough(store));
    }

    @Override
    public long available(TradeResourceKey<?> resource) {
        return getStore().getStoredAmount(resource);
    }

    @Override
    public boolean extractResources(Shipment<?> shipment) {
        return getStore().adjustStock(shipment.key(), -shipment.amount());
    }

    @Override
    public boolean extractResources(TradeResourceBundle bundle) {
        if (!hasTransaction()) {
            throw new IllegalStateException("extracting a resource bundle requires an active transaction");
        }
        return bundle.getResources().stream().allMatch(this::extractResources);
    }

    @Override
    public boolean canAccept(Shipment<?> shipment) {
        long current = getStore().getStoredAmount(shipment.key());
        if (current == 0 && getStore().usedSlots() >= getStore().maxSlots()) {
            return false;
        }
        return FTBEconomyServerConfig.getMaxStorable(shipment.key()) - current >= shipment.amount();
    }

    @Override
    public boolean insertResources(Shipment<?> shipment) {
        return getStore().adjustStock(shipment.key(), shipment.amount());
    }

    @Override
    public boolean insertResources(TradeResourceBundle bundle) {
        if (!hasTransaction()) {
            throw new IllegalStateException("inserting a resource bundle requires an active transaction");
        }
        return bundle.getResources().stream().allMatch(this::insertResources);
    }

    private static class ResourceStoreTxContext implements TransactionContext<ResourceStore> {
        private final ShadowResourceStore shadow;

        public ResourceStoreTxContext(ResourceStore wrapped) {
            shadow = new ShadowResourceStore(wrapped);
        }

        @Override
        public ResourceStore getStore() {
            return shadow;
        }

        @Override
        public void commit() {
            shadow.commit();
        }
    }
}
