package dev.ftb.mods.ftbeconomy.resource;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.resource.*;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyServerConfig;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

public class ResourceStoreImpl implements ResourceStore {
    public static final Codec<ResourceStore> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Shop.StoreType.CODEC.fieldOf("store_type").forGetter(ResourceStore::getStoreType),
            Shipment.CODEC.listOf().fieldOf("store").forGetter(ResourceStore::asShipmentList)
    ).apply(builder, ResourceStoreImpl::new));

    private final Map<TradeResource, Long> store;
    private ChangeListener changeListener = (store, key, val) -> { };
    private final Shop.StoreType storeType;

    public ResourceStoreImpl(Shop.StoreType storeType) {
        this.storeType = storeType;
        store = new Object2LongOpenHashMap<>();
    }

    public ResourceStoreImpl(Shop.StoreType storeType, Collection<Shipment> list) {
        this.storeType = storeType;
        store = list.stream().collect(Collectors.toMap(Shipment::resource, Shipment::amount, (a, b) -> b, Object2LongOpenHashMap::new));
    }

    @Override
    public long getStoredAmount(TradeResource resource) {
        return store.getOrDefault(resource, 0L);
    }

    @Override
    public Map<TradeResource, Long> getAllStored() {
        return Collections.unmodifiableMap(store);
    }

    @Override
    public boolean adjustStock(TradeResource resource, long adjustment) {
        boolean adjusted = doAdjustment(resource, adjustment, store, true);
        if (adjusted) {
            changeListener.onChanged(this, resource, getStoredAmount(resource));
        }
        return adjusted;
    }

    @Override
    public long setStock(TradeResource resource, long level) {
        long prev = getStoredAmount(resource);
        if (level != prev) {
            adjustStock(resource, level - prev);
        }
        return prev;
    }

    @Override
    public int usedSlots() {
        return store.size();
    }

    @Override
    public void clear() {
        store.clear();
        changeListener.onChanged(this, null, 0L);
    }

    @Override
    public boolean moveResources(ResourceStore other, Shipment shipment, int units) {
        return moveShipment(this, other, shipment, units);
    }

    @Override
    public boolean moveResources(ResourceStore other, TradeResourceBundle bundle, int units) {
        return moveBundle(this, other, bundle, units);
    }

    static boolean moveBundle(ResourceStore from, ResourceStore to, TradeResourceBundle bundle, int units) {
        ResourceSource source = new StorageSourceSink(from);
        source.startTransaction();

        ResourceSink sink = new StorageSourceSink(to);
        sink.startTransaction();

        boolean ok;
        try {
            ok = bundle.shipments().stream()
                    .map(shipment -> shipment.multipleOf(units))
                    .allMatch(shipment -> source.extractResources(shipment) && sink.insertResources(shipment));
        } catch (ArithmeticException e) {
            ok = false;
        }
        source.endTransaction(ok);
        sink.endTransaction(ok);

        return ok;
    }

    static boolean moveShipment(ResourceStore from, ResourceStore to, Shipment shipment, int units) {
        try {
            Shipment shipment1 = shipment.multipleOf(units);
            ResourceSource source = new StorageSourceSink(from);
            source.startTransaction();

            ResourceSink sink = new StorageSourceSink(to);
            sink.startTransaction();

            boolean ok = source.extractResources(shipment1) && sink.insertResources(shipment1);

            source.endTransaction(ok);
            sink.endTransaction(ok);

            return ok;
        } catch (ArithmeticException e) {
            return false;
        }
    }

    static boolean doAdjustment(TradeResource resource, long adjustment, Map<TradeResource, Long> map, boolean removeIfZero) {
        long amount = map.getOrDefault(resource, 0L);
        if (adjustment < 0L && amount < Math.abs(adjustment)) {
            return false;
        } else if (adjustment > 0L && FTBEconomyServerConfig.getMaxStorable(resource) - amount < adjustment) {
            return false;
        } else if (removeIfZero && adjustment == -Math.abs(amount)) {
            map.remove(resource);
            return true;
        } else {
            map.put(resource, amount + adjustment);
            return true;
        }
    }

    @Override
    public ResourceStoreImpl onChanged(@NotNull ChangeListener changeListener) {
        this.changeListener = changeListener;
        return this;
    }

    @Override
    public boolean isEmpty() {
        return store.isEmpty();
    }

    @Override
    public Shop.StoreType getStoreType() {
        return storeType;
    }
}
