package dev.ftb.mods.ftbeconomy.api.resource;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
public interface TradeResourceKey<T extends TradeResourceKey<T>> {
    /**
     * Get the type of this resource.
     *
     * @return the resource type
     */
    TradeResourceSerializer<T> getSerializer();

    /**
     * Get the unique ID for this trade resource key
     * @return the key's ID
     */
    default ResourceLocation getId() {
        return getSerializer().getId();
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
     * Get any extra NBT data that needs to be serialized along with the key to make it unique. Simple resource keys
     * can just use this default implementation, but resources such as item resources need to include the item type and
     * possible itemstack NBT.
     *
     * @return extra data for the resource key, or {@code Optional.empty()} for simple keys
     */
    default Optional<CompoundTag> extraNBT() {
        return Optional.empty();
    }

    /**
     * Convenience method to serialize a trade resource key to NBT.
     *
     * @param key the key to serialize
     * @return the serialized NBT
     */
    static CompoundTag toNBT(TradeResourceKey<?> key) {
        return Util.make(MiscUtil.singleLineSNBT(), tag -> {
            tag.putString("id", key.getId().toString());
            key.extraNBT().ifPresent(extra -> tag.put("extra", extra));
        });
    }

    /**
     * Convenience method to deserialize a trade resource key from NBT.
     *
     * @param tag the NBT
     * @return the deserialized key, or {@code Optional.empty()} if the NBT did not deserialize
     */
    static Optional<TradeResourceKey<?>> fromNBT(CompoundTag tag) {
        TradeResourceTypeRegistry reg = FTBEconomyAPI.api().getTradeResourceTypeRegistry();
        ResourceLocation id = new ResourceLocation(tag.getString("id"));
        CompoundTag extra = tag.getCompound("extra");
        return Optional.ofNullable(
                reg.getSerializer(id).map(serializer -> serializer.fromNBT(extra)).orElse(null)
        );
    }

    default Shipment<T> makeShipment(long amount) {
        //noinspection unchecked
        return new Shipment<>((T)this, amount);
    }

    /**
     * A simple trade resource key implementation which can be extended, for keys which don't have any extra data.
     * Simple keys must be immutable singleton objects; implementations should create a single instance object which
     * can be re-used.
     * <p>
     * See also {@link TradeResourceSerializer.Simple} for a corresponding serializer implementation.
     *
     * @param <T> the key type
     */
    abstract class Simple<T extends TradeResourceKey<T>> implements TradeResourceKey<T> {
        private final Component description;
        private final int hash;
        private final TradeResourceSerializer<T> serializer;

        protected Simple(ResourceLocation id, Component description, TradeResourceSerializer<T> serializer) {
            this.description = description;
            this.serializer = serializer;

            hash = id.hashCode();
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
        public TradeResourceSerializer<T> getSerializer() {
            return serializer;
        }

        @Override
        public Component getDescription(long amount) {
            return description;
        }
    }
}
