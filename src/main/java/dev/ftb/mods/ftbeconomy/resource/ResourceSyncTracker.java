package dev.ftb.mods.ftbeconomy.resource;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.Shop.StoreType;
import dev.ftb.mods.ftbeconomy.net.SyncResourcesMessage;
import dev.ftb.mods.ftblibrary.util.NetworkHelper;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Tracks server-side what needs to be sent to clients who are currently observing a resource store via an open GUI.
 */
public enum ResourceSyncTracker {
    INSTANCE;

    private final Map<ServerPlayer, Updates> map = new IdentityHashMap<>();

    /**
     * Mark the given resource in the given resource store type as requiring a sync. Pending resources will be sync'd
     * on the next tick.
     *
     * @param player the player to sync to
     * @param storeType the type of store
     * @param key the resource key, or null to indicate the entire store should be cleared
     * @param newAmount the new amount of the resource
     */
    public void addPendingUpdate(ServerPlayer player, StoreType storeType, @Nullable TradeResource key, long newAmount) {
        map.computeIfAbsent(player, k -> new Updates())
                .addEntry(storeType, key, newAmount);
    }

    public void syncPending() {
        map.keySet().stream()
                .filter(LivingEntity::isAlive)
                .forEach(player -> map.get(player).sync(player));
        map.clear();
    }

    private static class Updates {
        Map<StoreType, Map<TradeResource, Long>> updateMap = new EnumMap<>(StoreType.class);
        boolean fullSync = false;

        private void addEntry(StoreType type, @Nullable TradeResource key, long newAmount) {
            if (key == null) {
                updateMap.clear();
                fullSync = true;
            } else {
                updateMap.computeIfAbsent(type, k -> new Object2LongOpenHashMap<>()).put(key, newAmount);
            }
        }

        public void sync(ServerPlayer player) {
            updateMap.forEach((type, updates) -> {
                PacketDistributor.sendToPlayer(player, SyncResourcesMessage.create(fullSync, updates, type));
                updates.clear();
                fullSync = false;
            });
        }
    }
}
