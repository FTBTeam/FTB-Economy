package dev.ftb.mods.ftbeconomy.net;

import com.google.common.collect.Maps;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.Shop.StoreType;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;
import dev.ftb.mods.ftblibrary.util.NetworkHelper;
import net.minecraft.Util;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Used to sync part or all of a resource store to a client.
 */
public record SyncResourcesMessage(boolean fullsync, Map<TradeResource,Long> resources, StoreType storeType) implements CustomPacketPayload {
    static final StreamCodec<RegistryFriendlyByteBuf, SyncResourcesMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SyncResourcesMessage::fullsync,
            ByteBufCodecs.map(Maps::newHashMapWithExpectedSize, TradeResource.STREAM_CODEC, ByteBufCodecs.VAR_LONG), SyncResourcesMessage::resources,
            NetworkHelper.enumStreamCodec(StoreType.class), SyncResourcesMessage::storeType,
            SyncResourcesMessage::new
    );

    static final Type<SyncResourcesMessage> TYPE = new Type<>(FTBEconomyAPI.id("sync_resources"));

    public static SyncResourcesMessage create(boolean fullsync, Map<TradeResource,Long> resources, StoreType storeType) {
        return new SyncResourcesMessage(fullsync, Map.copyOf(resources), storeType);
    }

    public static SyncResourcesMessage create(ResourceStore store, Collection<TradeResource> keys) {
        StoreType storeType = store instanceof ResourceStoreImpl r ? r.getStoreType() : Shop.StoreType.UNKNOWN;
        if (keys.isEmpty()) {
            return new SyncResourcesMessage(true, store.getAllStored(), storeType);
        } else {
            Map<TradeResource, Long> map = Util.make(new HashMap<>(), m -> keys.forEach(k -> {
                long storedAmount = store.getStoredAmount(k);
                if (storedAmount > 0) {
                    m.put(k, storedAmount);
                }
            }));
            return new SyncResourcesMessage(false, map, storeType);
        }
    }

    static void handle(SyncResourcesMessage message, IPayloadContext ignored) {
        ResourceStore synced = SyncedResources.getStore(message.storeType);
        if (message.fullsync) {
            synced.clear();
        }
        message.resources.forEach(synced::setStock);
        FTBEconomyClient.refreshGuiIfOpen();
    }

    public static void sync(ServerPlayer player, ResourceStore store) {
        sync(player, store, List.of());
    }

    public static void sync(ServerPlayer player, ResourceStore store, Collection<TradeResource> keys) {
        PacketDistributor.sendToPlayer(player, SyncResourcesMessage.create(store, keys));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
