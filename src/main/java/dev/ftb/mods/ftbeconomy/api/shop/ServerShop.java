package dev.ftb.mods.ftbeconomy.api.shop;

import net.minecraft.network.chat.Component;

public interface ServerShop extends Shop {
    /**
     * Update the display name for this shop. Although the display name isn't the shop's "primary" key, each server shop
     * must still have a unique display name to avoid player confusion.
     *
     * @param displayName the new display name
     * @throws IllegalArgumentException if another server shop is already using this display name
     */
    void setDisplayName(Component displayName) throws IllegalArgumentException;

    String getShortName();
}
