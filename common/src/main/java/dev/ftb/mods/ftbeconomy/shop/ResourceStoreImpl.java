package dev.ftb.mods.ftbeconomy.shop;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyServerConfig;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ResourceStoreImpl implements ResourceStore {
    private final Map<TradeResourceKey<?>, Long> store;

    public ResourceStoreImpl() {
        store = new HashMap<>();
    }

    public ResourceStoreImpl(Map<TradeResourceKey<?>,Long> map) {
        store = new HashMap<>(map);
    }

    public static ResourceStoreImpl fromNBT(CompoundTag tag) {
        Map<TradeResourceKey<?>,Long> map = new HashMap<>();

        ListTag list = tag.getList("resources", Tag.TAG_COMPOUND);
        list.forEach(el -> {
            if (el instanceof CompoundTag subTag) {
                TradeResourceKey.fromNBT(subTag).ifPresent(key -> {
                    long amount = subTag.getLong("amount");
                    map.put(key, amount);
                });
            }
        });

        return new ResourceStoreImpl(map);
    }

    public CompoundTag toNBT() {
        ListTag list = new ListTag();
        store.forEach((key, amount) -> {
            CompoundTag subTag = TradeResourceKey.toNBT(key);
            subTag.putLong("amount", amount);
            list.add(subTag);
        });

        return Util.make(new CompoundTag(), tag -> tag.put("resources", list));
    }

    @Override
    public long getStoredAmount(TradeResourceKey<?> resource) {
        return store.getOrDefault(resource, 0L);
    }

    @Override
    public Map<TradeResourceKey<?>, Long> getAllStored() {
        return Collections.unmodifiableMap(store);
    }

    @Override
    public boolean adjustStock(TradeResourceKey<?> resource, long adjustment) {
        return doAdjustment(resource, adjustment, store, true);
    }

    @Override
    public int usedSlots() {
        return store.size();
    }

    @Override
    public void clear() {
        store.clear();
    }

    static boolean doAdjustment(TradeResourceKey<?> resource, long adjustment, Map<TradeResourceKey<?>, Long> map, boolean removeIfZero) {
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
}
