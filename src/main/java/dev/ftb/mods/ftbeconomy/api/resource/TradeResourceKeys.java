package dev.ftb.mods.ftbeconomy.api.resource;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraft.world.item.ItemStack;

public interface TradeResourceKeys {
    /**
     * Create a resource key for keying item resources in {@link dev.ftb.mods.ftbeconomy.api.shop.ResourceStore}
     * and related objects. The item ID and possible data components of the supplied item stack are used to make the
     * key unique. The number of items in the stack is irrelevant, and ignored.
     * <p>
     * It is safe (and recommended) to cache the result of this method, since the returned key is an immutable object.
     *
     * @param stack the item stack to use in the key
     * @return a resource key usable to key item resources
     */
    static TradeResourceKey item(ItemStack stack) {
        return FTBEconomyAPI.api().makeItemResourceKey(stack);
    }

    /**
     * Create a resource key usable for keying FTBCoin resources in
     * {@link dev.ftb.mods.ftbeconomy.api.shop.ResourceStore} and related objects.
     *
     * @return a resource key usable to key FTBCoin resources
     */
    static TradeResourceKey ftbCoin() {
        return FTBEconomyAPI.api().ftbCoinResourceKey();
    }

    /**
     * Create a resource key usable for keying player experience resources in
     * {@link dev.ftb.mods.ftbeconomy.api.shop.ResourceStore} and related objects.
     *
     * @return a resource key usable to key player experience resources
     */
    static TradeResourceKey playerXP() {
        return FTBEconomyAPI.api().playerXPResourceKey();
    }
}
