package dev.ftb.mods.ftbeconomy.util.forge;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.NotNull;

public class PlatformUtilImpl {
    public static boolean canItemStacksStack(@NotNull ItemStack s1, @NotNull ItemStack s2) {
        return ItemHandlerHelper.canItemStacksStack(s1, s2);
    }
}
