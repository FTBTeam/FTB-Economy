package dev.ftb.mods.ftbeconomy.api.resource;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

/**
 * A single trade resource (e.g. an itemstack, a fluidstack, some currency...)
 * <p>
 * This interface may be implemented by third parties to allow for custom resource types (e.g. some modded concept
 * such as a magical substance of some kind); register the type and associated serializer with
 * {@link TradeResourceTypeRegistry#registerTradeResourceKey(ResourceLocation, TradeResourceSerializer)}.
 * <p>
 * Since trade resource keys are used as keys, <strong>all implementations must provide a sensible implementation
 * of equals() and hashCode()!</strong> At a minimum, the type ID must be included. If the resource key depends on
 * extra data (e.g. the item resource key depends on the item and possible NBT), that must be also be included.
 */
public interface TradeResourceKey {
    Codec<TradeResourceKey> CODEC = FTBEconomyRegistries.TRADE_RESOURCE_KEY_REGISTRY.byNameCodec()
            .dispatch(TradeResourceKey::type, Type::codec);
    StreamCodec<RegistryFriendlyByteBuf, TradeResourceKey> STREAM_CODEC = ByteBufCodecs.registry(FTBEconomyRegistries.TRADE_RESOURCE_KEY)
            .dispatch(TradeResourceKey::type, Type::streamCodec);

    /**
     * Get the type of this resource.
     *
     * @return the resource type
     */
    Type<? extends TradeResourceKey> type();

    /**
     * Get the unique ID for this trade resource key
     * @return the key's ID
     */
    default ResourceLocation id() {
        return type().id();
    }

    /**
     * Get a friendly printable description of this resource for messaging and GUI purposes. This description should
     * include the resource amount.
     *
     * @param amount the resource amount
     * @return the resource description
     */
    Component getDescription(long amount);

    /**
     * Get a friendly printable description of this resource for messaging and GUI purposes, which is indepdenent of
     * the resource amount.
     *
     * @return the resource description
     */
    Component getDescription();

    /**
     * Create a {@link Shipment} of this resource key with the given amount.
     *
     * @param amount the amount of resources in the shipment
     * @return the newly-created Shipment
     * @apiNote this is preferable to using {@link Shipment#of(TradeResourceKey, long)} when the resource type isn't
     * known (i.e. you have a {@code TradeResourceKey}) to keep generics happy.
     */
    default Shipment createShipment(long amount) {
        return new Shipment(this, amount);
    }

    /**
     * Get this resource's natural stack size, which is number of resources extracted from the Stock Manager and
     * Receiving Station when the button is Ctrl-clicked.
     *
     * @return the resource's natural stack size
     */
    int naturalStackSize();

    /**
     * Get the object which handles transferring of the resource to/from a player. This should be a singleton object
     * which doesn't hold any mutable state. Since not all resource types can be transferred to/from a player, this
     * returns an {@code Optional}.
     *
     * @return a player transfer handler, or {@code Optional.empty()} if no transfer handler should be registered
     */
    Optional<PlayerTransferHandler> getPlayerTransferHandler();

    default <T extends TradeResourceKey> Optional<T> cast(Class<T> cls) {
        return getClass().isAssignableFrom(cls) ? Optional.of(cls.cast(this)) : Optional.empty();
    }

    /**
     * A simple trade resource key implementation which can be extended, for keys which don't have any extra data.
     * Simple keys must be immutable singleton objects; implementations should create a single instance object which
     * can be re-used.
     *
     */
    abstract class Simple implements TradeResourceKey {
        private final Component description;
        private final int hash;

        protected Simple(Component description) {
            this.description = description;

            hash = type().id().hashCode();
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object obj) {
            // simple keys are expected to be singleton objects, so this should be safe
            return getClass() == obj.getClass();
        }

        @Override
        public Component getDescription(long amount) {
            return description;
        }
    }

    record Type<P extends TradeResourceKey>(
            ResourceLocation id,
            MapCodec<P> codec,
            StreamCodec<RegistryFriendlyByteBuf, P> streamCodec
    ) { }
}
