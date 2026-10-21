package dev.ftb.mods.ftbeconomy.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;

import java.text.DecimalFormat;
import java.util.Collection;

public class MiscUtil {
    public static String friendlyAmount(long amount) {
        String res;
        if (amount < 100_000) {
            res = DecimalFormat.getNumberInstance().format(amount);
        } else if (amount < 1_000_000) {
            res = String.format("%.2fK", amount / 1_000f);
        } else if (amount < 1_000_000_000) {
            res = String.format("%.2fM", amount / 1_000_000f);
        } else {
            res = String.format("%.2fG", amount / 1_000_000_000f);
        }
        return res.contains(".00") ? res.substring(0, res.length() - 4) + res.substring(res.length() - 1) : res;
    }
    
    public static boolean isFluidContainerItem(ItemStack stack) {
        return stack.getCount() == 1 && stack.getCapability(Capabilities.FluidHandler.ITEM) != null;
    }

    public static boolean isEnergyContainerItem(ItemStack stack) {
        return stack.getCount() == 1 && stack.getCapability(Capabilities.EnergyStorage.ITEM) != null;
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
