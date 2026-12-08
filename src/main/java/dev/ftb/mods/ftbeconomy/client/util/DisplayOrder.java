package dev.ftb.mods.ftbeconomy.client.util;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum DisplayOrder implements StringRepresentable {
    AMOUNT_ASC(0, "amount_asc"),
    AMOUNT_DESC(1, "amount_desc"),
    NAME_ASC(2, "name_asc"),
    NAME_DESC(3, "name_desc");

    private final int id;
    private final String key;

    DisplayOrder(int id, String key) {
        this.id = id;
        this.key = key;
    }

    @Override
    public String getSerializedName() {
        return key;
    }

    public Component getDisplayName() {
        return Component.translatable("ftbeconomy.gui.display_order." + this.key);
    }
}
