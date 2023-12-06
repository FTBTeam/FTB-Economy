package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.Shop.StoreType;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Used to sync part or all of a resource store to a client.
 */
public class SyncResourcesMessage extends BaseS2CMessage {
    private final boolean fullsync;
    private final Map<TradeResourceKey<?>,Long> resources;
    private final StoreType storeType;

    public SyncResourcesMessage(StoreType storeType, Map<TradeResourceKey<?>, Long> resources, boolean fullsync) {
        this.fullsync = fullsync;
        this.storeType = storeType;
        this.resources = resources;
    }

    public SyncResourcesMessage(ResourceStore store, Collection<TradeResourceKey<?>> keys) {
        this.storeType = store instanceof ResourceStoreImpl r ? r.getStoreType() : Shop.StoreType.UNKNOWN;
        if (keys.isEmpty()) {
            fullsync = true;
            resources = store.getAllStored();
        } else {
            fullsync = false;
            resources = new Object2LongOpenHashMap<>();
            keys.forEach(k -> {
                long storedAmount = store.getStoredAmount(k);
                if (storedAmount > 0) {
                    resources.put(k, storedAmount);
                }
            });
        }
    }

    public SyncResourcesMessage(FriendlyByteBuf buf) {
        fullsync = buf.readBoolean();
        storeType = buf.readEnum(StoreType.class);
        resources = new Object2LongOpenHashMap<>();
        int n = buf.readVarInt();
        for (int i = 0; i < n; i++) {
            Optional<TradeResourceKey<?>> key = TradeResourceKey.fromNetwork(buf);
            long amount = buf.readLong();
            key.ifPresent(k -> resources.put(k, amount));
        }
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.SYNC_STOCK;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(fullsync);
        buf.writeEnum(storeType);
        buf.writeVarInt(resources.size());
        resources.forEach((key, amount) -> {
            TradeResourceKey.toNetwork(buf, key);
            buf.writeLong(amount);
        });
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        ResourceStore synced = SyncedResources.getStore(storeType);
        if (fullsync) {
            synced.clear();
        }
        resources.forEach(synced::setStock);
        FTBEconomyClient.refreshGuiIfOpen();
    }

    public static void sync(ServerPlayer player, ResourceStore store) {
        sync(player, store, List.of());
    }

    public static void sync(ServerPlayer player, ResourceStore store, Collection<TradeResourceKey<?>> keys) {
        new SyncResourcesMessage(store, keys).sendTo(player);
    }
}
