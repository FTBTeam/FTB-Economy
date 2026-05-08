package dev.ftb.mods.ftbeconomy.util.neoforge;

import dev.architectury.hooks.fluid.forge.FluidStackHooksForge;
import dev.ftb.mods.ftbeconomy.util.ExtractionUtil;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public class ExtractionUtilImpl {
    public static ExtractionUtil.FluidExtraction extractFluid(ItemStack stack, int amount) {
        return FluidUtil.getFluidHandler(stack).map(fluidHandlerItem -> {
            FluidStack extracted = fluidHandlerItem.drain(amount, IFluidHandler.FluidAction.EXECUTE);
            if (extracted.getAmount() > 0) {
                dev.architectury.fluid.FluidStack archFluid = FluidStackHooksForge.fromForge(extracted);
                return new ExtractionUtil.FluidExtraction(archFluid, fluidHandlerItem.getContainer());
            } else {
                return ExtractionUtil.FluidExtraction.EMPTY;
            }
        }).orElse(ExtractionUtil.FluidExtraction.EMPTY);
    }
}
