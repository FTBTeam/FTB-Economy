package dev.ftb.mods.ftbeconomy.client.util;

import dev.architectury.hooks.fluid.FluidStackHooks;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.FluidTradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResource;
import dev.ftb.mods.ftblibrary.config.FluidConfig;
import dev.ftb.mods.ftblibrary.config.ItemStackConfig;
import dev.ftb.mods.ftblibrary.config.ui.resource.FluidStackResource;
import dev.ftb.mods.ftblibrary.config.ui.resource.ItemStackResource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

public class EconomyClientUtil {
    public static ResourceLocation getStillTexture(FluidStack stack) {
        TextureAtlasSprite stillTexture = FluidStackHooks.getStillTexture(stack.getFluid());
        if (stillTexture == null) return null;
        // don't use try-with-resources here, it will cause a "image not allocated" crash
        return stillTexture.contents().name();
    }

    public static int getFluidColor(FluidStack stack) {
        return FluidStackHooks.getColor(stack.getFluid());
    }

    public static ItemStackConfig createItemConfig(TradeResource resource, long amount) {
        ItemStackConfig config = new ItemStackConfig(false, false);
        if (amount > 0L && resource instanceof ItemTradeResource itr) {
            ItemStack stack = itr.getStack();
            stack.setCount((int) amount);
            config.setResource(new ItemStackResource(stack));
        }
        return config;
    }

    public static FluidConfig createFluidConfig(TradeResource resource, long amount) {
        FluidConfig config = new FluidConfig(false);
        if (amount > 0L && resource instanceof FluidTradeResource ftr) {
            dev.architectury.fluid.FluidStack archFluid = dev.architectury.fluid.FluidStack.create(ftr.getFluidStack().getFluid(), amount);
            config.setResource(new FluidStackResource(archFluid));
        }
        return config;
    }
}
