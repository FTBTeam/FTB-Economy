package dev.ftb.mods.ftbeconomy.util.neoforge;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.NotNull;

public class PlatformUtilImpl {
    public static boolean canItemStacksStack(@NotNull ItemStack s1, @NotNull ItemStack s2) {
        return ItemStack.isSameItemSameComponents(s1, s2);
    }

    public static boolean isFluidTank(ItemStack stack) {
        return stack.getCapability(Capabilities.FluidHandler.ITEM) != null;
    }
}
