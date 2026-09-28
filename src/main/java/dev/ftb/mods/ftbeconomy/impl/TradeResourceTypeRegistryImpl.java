package dev.ftb.mods.ftbeconomy.impl;

import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceSerializer;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceTypeRegistry;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.Validate;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public enum TradeResourceTypeRegistryImpl implements TradeResourceTypeRegistry {
//    INSTANCE;
//
//    private final Map<ResourceLocation, TradeResourceSerializer<?>> SERIALIZERS = new ConcurrentHashMap<>();
//    private final Map<ResourceLocation, PlayerTransferHandler<?>> TRANSFER_HANDLERS = new ConcurrentHashMap<>();
//
//    @Override
//    public <T extends TradeResourceKey<T>> void registerTradeResourceKey(ResourceLocation typeId, @Nullable TradeResourceSerializer<T> serializer, PlayerTransferHandler<T> transferHandler) {
//        Validate.isTrue(!SERIALIZERS.containsKey(typeId), "resource type %s already registered! ", typeId);
//        SERIALIZERS.put(typeId, serializer);
//        if (transferHandler != null) {
//            TRANSFER_HANDLERS.put(typeId, transferHandler);
//        }
//    }
//
//    @Override
//    public <T extends TradeResourceKey<T>> Optional<TradeResourceSerializer<T>> getSerializer(ResourceLocation typeId) {
//        return Optional.ofNullable((TradeResourceSerializer<T>) SERIALIZERS.get(typeId));
//    }
//
//    @Override
//    public <T extends TradeResourceKey<T>> Optional<PlayerTransferHandler<T>> getTransferHandler(TradeResourceKey<T> key) {
//        return Optional.ofNullable((PlayerTransferHandler<T>) TRANSFER_HANDLERS.get(key.id()));
//    }
}
