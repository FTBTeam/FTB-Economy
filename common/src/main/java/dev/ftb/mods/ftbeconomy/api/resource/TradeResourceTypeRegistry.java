package dev.ftb.mods.ftbeconomy.api.resource;

import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public interface TradeResourceTypeRegistry {
    default <T extends TradeResourceKey<T>> TradeResourceSerializer<T> registerTradeResourceKey(ResourceLocation typeId, TradeResourceSerializer<T> type) {
        return registerTradeResourceKey(typeId, type, null);
    }

    <T extends TradeResourceKey<T>> TradeResourceSerializer<T> registerTradeResourceKey(ResourceLocation typeId, TradeResourceSerializer<T> type, PlayerTransferHandler<T> transferHandler);

    <T extends TradeResourceKey<T>> Optional<TradeResourceSerializer<T>> getSerializer(ResourceLocation typeId);

    Optional<PlayerTransferHandler<?>> getTransferHandler(ResourceLocation typeId);

}
