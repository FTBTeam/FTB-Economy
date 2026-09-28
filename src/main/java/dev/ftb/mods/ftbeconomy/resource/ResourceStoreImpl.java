package dev.ftb.mods.ftbeconomy.resource;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.resource.*;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyServerConfig;
import dev.ftb.mods.ftbeconomy.util.CodecUtil;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Map;

public class ResourceStoreImpl implements ResourceStore {
    public static final Codec<ResourceStore> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Shop.StoreType.CODEC.fieldOf("type").forGetter(ResourceStore::getStoreType),
            CodecUtil.mapAsPairListCodec(TradeResourceKey.CODEC, Codec.LONG).fieldOf("store").forGetter(ResourceStore::getAllStored)
    ).apply(builder, ResourceStoreImpl::new));

    private final Map<TradeResourceKey, Long> store;
    private ChangeListener changeListener = (store, key, val) -> { };
    private final Shop.StoreType storeType;

    public ResourceStoreImpl(Shop.StoreType storeType) {
        this.storeType = storeType;
        store = new Object2LongOpenHashMap<>();
    }

    public ResourceStoreImpl(Shop.StoreType storeType, Map<TradeResourceKey,Long> map) {
        this.storeType = storeType;
        store = new Object2LongOpenHashMap<>(map);
    }

//    public static ResourceStoreImpl fromNBT(Shop.StoreType storeType, CompoundTag tag) {
//        Map<TradeResourceKey,Long> map = new Object2LongOpenHashMap<>();
//
//        ListTag list = tag.getList("resources", Tag.TAG_COMPOUND);
//        list.forEach(el -> {
//            if (el instanceof CompoundTag subTag) {
//                TradeResourceKey.fromNBT(subTag).ifPresent(key -> {
//                    long amount = subTag.getLong("amount");
//                    map.put(key, amount);
//                });
//            }
//        });
//
//        return new ResourceStoreImpl(storeType, map);
//    }
//
//    public CompoundTag toNBT() {
//        ListTag list = new ListTag();
//        store.forEach((key, amount) -> {
//            if (amount > 0L) {
//                CompoundTag subTag = TradeResourceKey.toNBT(key);
//                subTag.putLong("amount", amount);
//                list.add(subTag);
//            }
//        });
//
//        return Util.make(new CompoundTag(), tag -> tag.put("resources", list));
//    }

    @Override
    public long getStoredAmount(TradeResourceKey resource) {
        return store.getOrDefault(resource, 0L);
    }

    @Override
    public Map<TradeResourceKey, Long> getAllStored() {
        return Collections.unmodifiableMap(store);
    }

    @Override
    public boolean adjustStock(TradeResourceKey resource, long adjustment) {
        boolean adjusted = doAdjustment(resource, adjustment, store, true);
        if (adjusted) changeListener.onChanged(this, resource, getStoredAmount(resource));
        return adjusted;
    }

    @Override
    public long setStock(TradeResourceKey resource, long level) {
        long prev = getStoredAmount(resource);
        if (level != prev) {
            store.put(resource, level);
            changeListener.onChanged(this, resource, level);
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
        try {
            Shipment shipment1 = shipment.multipleOf(units);
            ResourceSource source = new StorageSourceSink(this);
            source.startTransaction();

            ResourceSink sink = new StorageSourceSink(other);
            sink.startTransaction();

            boolean ok = source.extractResources(shipment1) && sink.insertResources(shipment1);

            source.endTransaction(ok);
            sink.endTransaction(ok);

            return ok;
        } catch (ArithmeticException e) {
            return false;
        }
    }

    @Override
    public boolean moveResources(ResourceStore other, TradeResourceBundle bundle, int units) {
        ResourceSource source = new StorageSourceSink(this);
        source.startTransaction();

        ResourceSink sink = new StorageSourceSink(other);
        sink.startTransaction();

        boolean ok;
        try {
            ok = bundle.getResources().stream()
                    .map(shipment -> shipment.multipleOf(units))
                    .allMatch(shipment -> source.extractResources(shipment) && sink.insertResources(shipment));
        } catch (ArithmeticException e) {
            ok = false;
        }
        source.endTransaction(ok);
        sink.endTransaction(ok);

        return ok;
    }

    static boolean doAdjustment(TradeResourceKey resource, long adjustment, Map<TradeResourceKey, Long> map, boolean removeIfZero) {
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
    public Shop.StoreType getStoreType() {
        return storeType;
    }

//    @FunctionalInterface
//    public interface ChangeListener {
//        void onChanged(ResourceStoreImpl store, @Nullable TradeResourceKey key, long newAmount);
//    }
}
