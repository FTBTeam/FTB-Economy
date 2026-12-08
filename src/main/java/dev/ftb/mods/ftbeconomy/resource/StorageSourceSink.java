package dev.ftb.mods.ftbeconomy.resource;

import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.resource.TransactionContext;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyServerConfig;

public class StorageSourceSink extends AbstractSourceSink<ResourceStore> {
    public StorageSourceSink(ResourceStore store) {
        super(() -> ResourceStoreTxContext.wrap(store), () -> TransactionContext.passThrough(store));
    }

    @Override
    public long available(TradeResource resource) {
        return getStore().getStoredAmount(resource);
    }

    @Override
    public boolean extractResources(Shipment shipment) {
        return getStore().adjustStock(shipment.resource(), -shipment.amount());
    }

    @Override
    public boolean extractResources(TradeResourceBundle bundle) {
        if (!hasTransaction()) {
            throw new IllegalStateException("extracting a resource bundle requires an active transaction");
        }
        return bundle.shipments().stream().allMatch(this::extractResources);
    }

    @Override
    public boolean canAccept(Shipment shipment) {
        long current = getStore().getStoredAmount(shipment.resource());
        if (current == 0 && getStore().usedSlots() >= getStore().maxSlots()) {
            return false;
        }
        return FTBEconomyServerConfig.getMaxStorable(shipment.resource()) - current >= shipment.amount();
    }

    @Override
    public boolean insertResources(Shipment shipment) {
        return getStore().adjustStock(shipment.resource(), shipment.amount());
    }

    @Override
    public boolean insertResources(TradeResourceBundle bundle) {
        if (!hasTransaction()) {
            throw new IllegalStateException("inserting a resource bundle requires an active transaction");
        }
        return bundle.shipments().stream().allMatch(this::insertResources);
    }

    private record ResourceStoreTxContext(ShadowResourceStore shadowStore) implements TransactionContext<ResourceStore> {
        static ResourceStoreTxContext wrap(ResourceStore store) {
            return new ResourceStoreTxContext(new ShadowResourceStore(store));
        }

        @Override
        public ResourceStore getStore() {
            return shadowStore;
        }

        @Override
        public void commit() {
            shadowStore.commit();
        }
    }
}
