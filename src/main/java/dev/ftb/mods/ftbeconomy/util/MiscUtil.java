package dev.ftb.mods.ftbeconomy.util;

import dev.architectury.hooks.fluid.FluidBucketHooks;
import dev.ftb.mods.ftblibrary.snbt.SNBTCompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;

import java.text.DecimalFormat;
import java.util.Collection;

public class MiscUtil {
    public static SNBTCompoundTag singleLineSNBT() {
        SNBTCompoundTag tag = new SNBTCompoundTag();
        tag.singleLine();
        return tag;
    }

    public static String friendlyAmount(long amount) {
        if (amount < 1_000_000) {
            return DecimalFormat.getNumberInstance().format(amount);
        } else if (amount < 1_000_000_000) {
            return String.format("%.2f M", amount / 1_000_000f);
        } else {
            return String.format("%.2f B", amount / 1_000_000_000f);
        }
    }
    
    public static boolean isFluidContainerItem(ItemStack stack) {
        if (stack.getCount() != 1) {
            return false;
        } else if (stack.getItem() instanceof BucketItem b) {
            return FluidBucketHooks.getFluid(b) != null;
        } else {
            return PlatformUtil.isFluidTank(stack);
        }
    }

    public static Component multilineComponent(Collection<Component> lines) {
        MutableComponent res = Component.empty();

        boolean firstLine = true;
        for (Component line : lines) {
            if (!firstLine) {
                res.append("\n");
            }
            res.append(line);
            firstLine = false;
        }

        return res;
    }
}
