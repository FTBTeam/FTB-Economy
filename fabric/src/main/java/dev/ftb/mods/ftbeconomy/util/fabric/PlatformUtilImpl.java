package dev.ftb.mods.ftbeconomy.util.fabric;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class PlatformUtilImpl {
    public static boolean canItemStacksStack(@NotNull ItemStack s1, @NotNull ItemStack s2) {
        return !s1.isEmpty()
                && ItemStack.isSameItem(s1, s2)
                && s1.hasTag() == s2.hasTag()
                && (!s1.hasTag() || s1.getTag().equals(s2.getTag()));
    }

    public static boolean isFluidTank(ItemStack stack) {
        // TODO is there a suitable fabric API we can use here?
        return false;
    }
}
