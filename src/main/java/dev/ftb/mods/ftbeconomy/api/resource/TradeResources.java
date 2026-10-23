package dev.ftb.mods.ftbeconomy.api.resource;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

public interface TradeResources {
    /**
     * Create an item resource for keying in {@link dev.ftb.mods.ftbeconomy.api.shop.ResourceStore}
     * and related objects. The item ID and possible data components of the supplied item stack are used to make the
     * key unique. The number of items in the stack is irrelevant, and ignored.
     * <p>
     * It is safe (and recommended) to cache the result of this method, since the returned key is an immutable object.
     *
     * @param stack the item stack to use in the key
     * @return a resource key usable to key item resources
     */
    static TradeResource item(ItemStack stack) {
        return FTBEconomyAPI.api().makeItemResource(stack);
    }

    static TradeResource item(Item item) {
        return item(item.getDefaultInstance());
    }

    /**
     * Create a fluid resource for keying in {@link dev.ftb.mods.ftbeconomy.api.shop.ResourceStore}
     * and related objects. The fluid ID and possible data components of the supplied fluid stack are used to make the
     * key unique. The amount of fluid in the stack is irrelevant, and ignored.
     * <p>
     * It is safe (and recommended) to cache the result of this method, since the returned key is an immutable object.
     *
     * @param stack the item stack to use in the key
     * @return a resource key usable to key item resources
     */
    static TradeResource fluid(FluidStack stack) {
        return FTBEconomyAPI.api().makeFluidResource(stack);
    }

    static TradeResource fluid(Fluid fluid) {
        return fluid(new FluidStack(fluid, 1));
    }

    /**
     * Create a resource usable for keying FTBCoin resources in
     * {@link dev.ftb.mods.ftbeconomy.api.shop.ResourceStore} and related objects.
     *
     * @return a resource usable to key FTBCoin resources
     */
    static TradeResource ftbCoin() {
        return FTBEconomyAPI.api().ftbCoinResource();
    }

    /**
     * Create a resource usable for keying player experience resources in
     * {@link dev.ftb.mods.ftbeconomy.api.shop.ResourceStore} and related objects.
     *
     * @return a resource usable to key player experience resources
     */
    static TradeResource playerXP() {
        return FTBEconomyAPI.api().playerXPResource();
    }

    /**
     * Create a resource usable for keying Forge Energy (FE) resources in
     * {@link dev.ftb.mods.ftbeconomy.api.shop.ResourceStore} and related objects.
     *
     * @return a resource usable to key FE resources
     */
    static TradeResource forgeEnergy() {
        return FTBEconomyAPI.api().forgeEnergy();
    }
}
