package dev.ftb.mods.ftbeconomy.api.resource;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

/**
 * A trade resource serializer. Many serializers are quite trivial; if the trade resource is just a simple numeric
 * quantity (e.g. amount of energy), then the serializer can return an empty {@code CompoundTag} and deserialize
 * to a static instance of the resource key object (see {@link Simple}).
 *
 * @param <T> the trade resource
 */
public interface TradeResourceSerializer<T extends TradeResourceKey> {
//    /**
//     * Get the unique ID of this trade resource type.
//     * @return the type ID
//     */
//    ResourceLocation getId();
//
//    Codec<T> codec();
//
//    StreamCodec<RegistryFriendlyByteBuf, T> streamCodec();
//
////    /**
////     * Deserialize a trade resource from NBT.
////     *
////     * @param tag the compound tag
////     * @return the deserialized trade resource
////     */
////    T fromNBT(CompoundTag tag);
////
////    /**
////     * Serialize this trade resource to NBT.
////     *
////     * @param resourceKey the trade resource
////     * @return the serialized trade resource
////     */
////    CompoundTag toNBT(T resourceKey);
//
//    /**
//     * A convenience base class for simple keys which depend on nothing more than their ID to make them unique.
//     *
//     * @param <T> the key type
//     */
//    class Simple<T extends TradeResourceKey<T>> implements TradeResourceSerializer<T> {
//        private final ResourceLocation id;
//        private final Supplier<T> instance;
//
//        public Simple(ResourceLocation id, Supplier<T> instance) {
//            this.id = id;
//            this.instance = instance;
//        }
//
//        @Override
//        public ResourceLocation getId() {
//            return id;
//        }
//
//        @Override
//        public Codec<T> codec() {
//            return Codec.unit(instance);
//        }
//
//        @Override
//        public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
//            return StreamCodec.unit(instance.get());
//        }
//
//        //        @Override
////        public T fromNBT(CompoundTag tag) {
////            return instance.get();
////        }
////
////        @Override
////        public CompoundTag toNBT(T key) {
////            return new CompoundTag();
////        }
//    }
}
