package dev.ftb.mods.ftbeconomy.api.resource;

import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

/**
 * Registry of known trade resource types. A trade resource has an associated serializer registered with it, and
 * possibly a player transfer handler.
 */
public interface TradeResourceTypeRegistry {
//    /**
//     * Register a new trade resource type. If the returned key is a simple key (e.g. FTBCoin) then it can be saved and
//     * made available for public usage. If the key is not a simple key (e.g. item resources), then API should also be
//     * provided to make instances of the key based on the data need to make unique instances.
//     * <p>
//     * <em>In all cases, keys are immutable objects.</em>
//     *
//     * @param typeId an unique ID for the resource type
//     * @param serializer a serializer for the resource type
//     * @param <T> the type of the resource represented by the key
//     */
//    default <T extends TradeResourceKey<T>> void registerTradeResourceKey(ResourceLocation typeId, TradeResourceSerializer<T> serializer) {
//        registerTradeResourceKey(typeId, serializer, null);
//    }
//
//    /**
//     * Register a new trade resource type. See {@link #registerTradeResourceKey(ResourceLocation, TradeResourceSerializer)}
//     * for more information.
//     *
//     * @param typeId an unique ID for the resource type
//     * @param serializer a serializer for the resource type
//     * @param transferHandler a transfer handler for transferring resources to and from a player
//     * @param <T> the resource type
//     */
//    <T extends TradeResourceKey<T>> void registerTradeResourceKey(ResourceLocation typeId, TradeResourceSerializer<T> serializer, PlayerTransferHandler<T> transferHandler);
//
//    /**
//     * Get the serializer for the given resource type ID.
//     *
//     * @param typeId the resource location that the resource type was registered with
//     * @return a serializer for the resource type
//     * @param <T> the resource type
//     */
//    <T extends TradeResourceKey<T>> Optional<TradeResourceSerializer<T>> getSerializer(ResourceLocation typeId);
//
//    /**
//     * Get the serializer for the given resource type.
//     *
//     * @param typeId the trade resource key for the type
//     * @return a transfer handler for the resource type, or {@code Optional.empty()} if none was registered
//     * @param <T> the resource type
//     */
//    <T extends TradeResourceKey<T>> Optional<PlayerTransferHandler<T>> getTransferHandler(TradeResourceKey<T> typeId);

}
