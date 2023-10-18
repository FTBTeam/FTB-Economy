package dev.ftb.mods.ftbeconomy.impl;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceSerializer;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceTypeRegistry;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.Validate;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public enum TradeResourceTypeRegistryImpl implements TradeResourceTypeRegistry {
    INSTANCE;

//    private final Map<ResourceLocation, TradeResourceKey> KEYS = new ConcurrentHashMap<>();
    private final Map<ResourceLocation, TradeResourceSerializer<?>> SERIALIZERS = new ConcurrentHashMap<>();
    private final Map<ResourceLocation, PlayerTransferHandler<?>> TRANSFER_HANDLERS = new ConcurrentHashMap<>();

    @Override
    public <T extends TradeResourceKey<T>> TradeResourceSerializer<T> registerTradeResourceKey(ResourceLocation typeId, @Nullable TradeResourceSerializer<T> serializer, PlayerTransferHandler<T> transferHandler) {
        Validate.isTrue(!SERIALIZERS.containsKey(typeId), "resource type %s already registered! ", typeId);
        SERIALIZERS.put(typeId, serializer);
        if (transferHandler != null) {
            TRANSFER_HANDLERS.put(typeId, transferHandler);
        }
        return serializer;
    }

    @Override
    public <T extends TradeResourceKey<T>> Optional<TradeResourceSerializer<T>> getSerializer(ResourceLocation typeId) {
        return Optional.ofNullable((TradeResourceSerializer<T>) SERIALIZERS.get(typeId));
    }

    @Override
    public Optional<PlayerTransferHandler<?>> getTransferHandler(ResourceLocation typeId) {
        return Optional.ofNullable(TRANSFER_HANDLERS.get(typeId));
    }
}
