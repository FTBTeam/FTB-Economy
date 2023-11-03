package dev.ftb.mods.ftbeconomy.client;

import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop.StoreType;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;

import java.util.EnumMap;
import java.util.Map;

/**
 * Tracks resource stores which have been sync'd from the server to this client.
 */
public class SyncedResources {
    private static final Map<StoreType, ResourceStore> synced = new EnumMap<>(StoreType.class);

    public static ResourceStore getStore(StoreType storeType) {
        return synced.computeIfAbsent(storeType, k -> new ResourceStoreImpl(storeType));
    }
}
