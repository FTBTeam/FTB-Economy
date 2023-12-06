package dev.ftb.mods.ftbeconomy.util.fabric;

import dev.architectury.fluid.FluidStack;
import dev.architectury.hooks.fluid.FluidBucketHooks;
import dev.ftb.mods.ftbeconomy.util.ExtractionUtil;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ExtractionUtilImpl {
    public static ExtractionUtil.FluidExtraction extractFluid(ItemStack stack, int amount) {
        if (stack.getItem() instanceof BucketItem b) {
            return new ExtractionUtil.FluidExtraction(FluidStack.create(FluidBucketHooks.getFluid(b), 1000), new ItemStack(Items.BUCKET));
        }
        return ExtractionUtil.FluidExtraction.EMPTY;
    }
}
