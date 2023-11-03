package dev.ftb.mods.ftbeconomy.util;

import dev.ftb.mods.ftblibrary.snbt.SNBTCompoundTag;

import java.text.DecimalFormat;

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
}
