package dev.ftb.mods.ftbeconomy.api.event.client;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftblibrary.icon.Icon;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;

import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Fired during client startup to register displayable icons for trade resource keys.
 */
public class TradeResourceKeyIconEvent extends Event {
//    public static final Event<Consumer<TradeResourceKeyIconEvent>> REGISTER_ICONS = EventFactory.createConsumerLoop();

    private final BiConsumer<ResourceLocation, Function<TradeResourceKey, Icon>> callback;

    public TradeResourceKeyIconEvent(BiConsumer<ResourceLocation, Function<TradeResourceKey, Icon>> callback) {
        this.callback = callback;
    }

    /**
     * Register an icon for the given resource key ID. Use this variant for simple resource types, i.e. when the
     * resource key doesn't have any extra data (e.g. FTBCoin)
     *
     * @param keyId the trade resource key ID
     * @param icon the icon to display for the key
     */
    public void register(ResourceLocation keyId, Icon icon) {
        callback.accept(keyId, k -> icon);
    }

    /**
     * Register an icon for the given resource key ID. Use this variant for resource types which need extra data
     * to make them unique, e.g. item or fluid resource types. See also {@link #registerMemoized(ResourceLocation, Function)}
     * which may be preferable if the function needs to perform non-trivial calculation.
     *
     * @param keyId the trade resource key ID
     * @param iconFactory a function to map the key to an icon
     */
    public void register(ResourceLocation keyId, Function<TradeResourceKey, Icon> iconFactory) {
        callback.accept(keyId, iconFactory);
    }

    /**
     * Register a icon for the given resource key ID. Use this variant for resource types which need extra data
     * to make them unique, e.g. item or fluid resource types. This variant memoizes the icon result based on the
     * trade resource key being used.
     *
     * @param keyId the trade resource key ID
     * @param iconFactory a function to map the key to an icon
     */
    public void registerMemoized(ResourceLocation keyId, Function<TradeResourceKey, Icon> iconFactory) {
        callback.accept(keyId, Util.memoize(iconFactory));
    }
}
