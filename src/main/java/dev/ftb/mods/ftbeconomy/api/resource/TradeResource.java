package dev.ftb.mods.ftbeconomy.api.resource;

import com.google.common.base.Preconditions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyRegistries;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import dev.ftb.mods.ftblibrary.icon.Icon;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Comparator;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A single trade resource (e.g. an itemstack, a fluidstack, some currency...). Trade resources do <em>not</em>
 * include quantities; see {@link Shipment} for an object which includes a trade resource and quantity.
 * <p>
 * This interface may be implemented by third parties to allow for custom resource types (e.g. some modded concept
 * such as a magical substance of some kind). Serializers for the implementation must be registered as standard
 * registry objects in {@code FTBEconomyRegistries.TRADE_RESOURCE_TYPE_REGISTRY}. See also {@link TradeResource.Simple}
 * for simple trade resources which have no custom data, e.g. currency or energy.
 * <p>
 * Since trade resource keys are used as keys, <strong>all implementations must provide a useful implementation
 * of equals() and hashCode()!</strong> At a minimum, the type ID must be included. If the resource key depends on
 * extra data (e.g. the item resource key depends on the item and possible data components), that data must be also
 * be included.
 */
public interface TradeResource {
    Codec<TradeResource> CODEC = FTBEconomyRegistries.TRADE_RESOURCE_TYPE_REGISTRY.byNameCodec()
            .dispatch(TradeResource::type, Type::codec);
    StreamCodec<RegistryFriendlyByteBuf, TradeResource> STREAM_CODEC = ByteBufCodecs.registry(FTBEconomyRegistries.TRADE_RESOURCE_TYPE)
            .dispatch(TradeResource::type, Type::streamCodec);

    Comparator<TradeResource> COMPARE_BY_DESC = Comparator.comparing(o -> o.getDescription().getString());

    /**
     * Get the type of this resource.
     *
     * @return the resource type
     */
    Type<? extends TradeResource> type();

    /**
     * Get a friendly printable description of this resource for messaging and GUI purposes. This description should
     * include the resource amount.
     *
     * @param amount the resource amount
     * @return the resource description
     */
    Component getDescription(long amount);

    /**
     * Get a friendly printable description of this resource for messaging and GUI purposes, which is independent of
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
     */
    default Shipment createShipment(long amount) {
        return Shipment.of(this, amount);
    }

    /**
     * Get this resource's natural stack size, which is number of resources extracted from the Stock Manager and
     * Receiving Station when the extract button is Ctrl-clicked.
     *
     * @return the resource's natural stack size
     */
    int naturalStackSize();

    /**
     * Get the object which handles transferring of the resource to/from a player. This should be a singleton object
     * which doesn't hold any mutable state. Since not all resource types can be transferred to/from a player, this
     * method returns an {@code Optional}.
     *
     * @return a player transfer handler, or {@code Optional.empty()} if no transfer handler is in use
     */
    Optional<PlayerTransferHandler> getPlayerTransferHandler();

    /**
     * Add tooltip information for a given amount of this trade resource. In many cases this is as simple as calling
     * {@link #getDescription(long)}, but some trade resource types (e.g. item resources) may need extra attention.
     *
     * @param amount the amount of the resource
     * @param consumer a consumer for the generated tooltip lines
     * @param player the player for whom the tooltip is being generated
     */
    default void addTooltip(long amount, Consumer<Component> consumer, Player player) {
        consumer.accept(getDescription(amount));
    }

    /**
     * Get the icon used to represent this trade resource in client GUIs. This differs from {@link Type#icon()} in
     * that it may be dependent on extra resource data, e.g. the actual item in an item trade resource.
     *
     * @return the icon for the trade resource
     * @apiNote while the {@link Icon} class is safe to reference on the server, <em>this method must
     * not be called server-side</em>, since retrieving the icon may require client-only resources
     * (e.g. fluid texture lookup) !
     */
    Icon getIcon();

    /**
     * A type-safe way of getting a concrete implementation of a trade resource key.
     *
     * @param cls the subclass of {@code TradeResourceKey} to cast to
     * @return an optional of the subclass, or {@code Optional.empty()} if this trade resource key cannot be cast to the given class
     * @param <T> the concrete type
     */
    default <T extends TradeResource> Optional<T> cast(Class<T> cls) {
        return getClass().isAssignableFrom(cls) ? Optional.of(cls.cast(this)) : Optional.empty();
    }

    /**
     * Convenience method to create a text component with the translation key for this resource type's description. Keys
     * are in the form {@code "trade_resource_type.<namespace>.<name>"}
     * <p>
     * {@return a player-friendly description of this resource type}
     *
     * @param typeId the registered resource type ID
     */
    static Component getTypeDescription(ResourceLocation typeId) {
        return Component.translatable(typeId.toLanguageKey("trade_resource_type"));
    }

    /**
     * Get the displayable mod name that this resource comes from, for tooltip purposes.
     *
     * @return the mod name, or the empty string if unknown or not applicable
     */
    default String getModName() {
        return "";
    }

    /**
     * A simple trade resource key implementation which can be extended, for resources which are a simple scalar and
     * don't have any extra data, e.g. a currency amount. Simple keys <strong>must</strong> be immutable singleton objects;
     * implementations should create a single instance object which can be re-used.
     */
    abstract class Simple implements TradeResource {
        private final Lazy<String> descriptionStr = Lazy.of(() -> getDescription().getString());
        private final int hash;

        protected Simple(ResourceLocation id) {
            Preconditions.checkNotNull(id);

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
        public String toString() {
            return descriptionStr.get();
        }

        @Override
        public Component getDescription(long amount) {
            return Component.literal(MiscUtil.friendlyAmount(amount)).append(" ").append(getDescription());
        }

        @Override
        public Component getDescription() {
            return type().description();
        }

        @Override
        public Icon getIcon() {
            return type().icon();
        }
    }

    /**
     * Handles serialization for a trade resource, as well as some meta-information about the resource's type. An
     * instance of this type should be statically created and registered in the
     * {@code FTBEconomyRegistries.TRADE_RESOURCE_KEY_REGISTRY} registry.
     *
     * @param codec the codec to serialize instances of this resource
     * @param streamCodec the stream codec to sync instances of this resource to clients
     * @param icon an icon to represent the trade resource type
     * @param description a very brief (one or two words) description of the trade resource
     * @param defaultInstance a factory method to create a reference instance of this resource
     * @param <T> the trade resource type
     */
    record Type<T extends TradeResource>(
            MapCodec<T> codec,
            StreamCodec<RegistryFriendlyByteBuf, T> streamCodec,
            Icon icon,
            Component description,
            Supplier<T> defaultInstance
    ) { }
}
