package dev.ftb.mods.ftbeconomy.util;

import dev.architectury.fluid.FluidStack;
import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.world.item.ItemStack;

public class ExtractionUtil {
    @ExpectPlatform
    public static FluidExtraction extractFluid(ItemStack stack, int amount) {
        throw new AssertionError();
    }

    public static EnergyExtraction extractEnergy(ItemStack stack, int amount) {
        // TODO stub
        return EnergyExtraction.EMPTY;
    }

    public record FluidExtraction(FluidStack fluidStack, ItemStack updatedItemStack) {
        public static final FluidExtraction EMPTY = new FluidExtraction(FluidStack.empty(), ItemStack.EMPTY);
    }

    public record EnergyExtraction(int extracted, ItemStack updatedItemStack) {
        public static final EnergyExtraction EMPTY = new EnergyExtraction(0, ItemStack.EMPTY);
    }
}
