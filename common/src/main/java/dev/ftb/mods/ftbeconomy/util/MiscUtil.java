package dev.ftb.mods.ftbeconomy.util;

import dev.ftb.mods.ftblibrary.snbt.SNBTCompoundTag;

public class MiscUtil {
    public static SNBTCompoundTag singleLineSNBT() {
        SNBTCompoundTag tag = new SNBTCompoundTag();
        tag.singleLine();
        return tag;
    }
}
