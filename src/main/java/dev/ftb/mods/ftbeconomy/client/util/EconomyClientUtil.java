package dev.ftb.mods.ftbeconomy.client.util;

import dev.architectury.hooks.fluid.FluidStackHooks;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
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
}
