package dev.ftb.mods.ftbeconomy.api.shop;

public interface ServerShop extends Shop {
    /**
     * Get this server shop's display name. Although the display name isn't the shop's "primary" key, each server shop
     * must still have a unique display name to avoid player confusion.
     *
     * @return the shop's display name
     */
    String getDisplayName();

    /**
     * Update the display name for this shop.
     *
     * @param displayName the new display name
     * @throws IllegalArgumentException if another server shop is already using this display name
     */
    void setDisplayName(String displayName) throws IllegalArgumentException;
}
