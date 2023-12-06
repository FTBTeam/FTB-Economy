package dev.ftb.mods.ftbeconomy.util;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class PlatformUtil {
    @ExpectPlatform
    public static boolean canItemStacksStack(@NotNull ItemStack s1, @NotNull ItemStack s2) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean isFluidTank(ItemStack stack) {
        throw new AssertionError();
    }
}
