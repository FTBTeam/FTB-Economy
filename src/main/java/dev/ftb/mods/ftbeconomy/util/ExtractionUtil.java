package dev.ftb.mods.ftbeconomy.util;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public class ExtractionUtil {
    public static ExtractionUtil.FluidExtraction extractFluid(ItemStack stack, int amount) {
        return FluidUtil.getFluidHandler(stack).map(fluidHandlerItem -> {
            FluidStack extracted = fluidHandlerItem.drain(amount, IFluidHandler.FluidAction.EXECUTE);
            if (extracted.getAmount() > 0) {
                return new ExtractionUtil.FluidExtraction(extracted, fluidHandlerItem.getContainer());
            } else {
                return ExtractionUtil.FluidExtraction.EMPTY;
            }
        }).orElse(ExtractionUtil.FluidExtraction.EMPTY);
    }

    public static EnergyExtraction extractEnergy(ItemStack stack, int amount) {
        var handler = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (handler != null) {
            int extracted = handler.extractEnergy(amount, false);
            if (extracted > 0) {
                return new ExtractionUtil.EnergyExtraction(amount, stack);
            }
        }
        return EnergyExtraction.EMPTY;
    }

    public record FluidExtraction(FluidStack fluidStack, ItemStack updatedItemStack) {
        public static final FluidExtraction EMPTY = new FluidExtraction(FluidStack.EMPTY, ItemStack.EMPTY);
    }

    public record EnergyExtraction(int extracted, ItemStack updatedItemStack) {
        public static final EnergyExtraction EMPTY = new EnergyExtraction(0, ItemStack.EMPTY);
    }
}
