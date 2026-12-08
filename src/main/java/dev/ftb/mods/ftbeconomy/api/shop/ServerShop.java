package dev.ftb.mods.ftbeconomy.api.shop;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import net.minecraft.network.chat.Component;

import java.util.Collection;

public interface ServerShop extends Shop {
    /**
     * Update the display name for this shop.
     *
     * @param displayName the new display name
     */
    void setDisplayName(Component displayName) throws IllegalArgumentException;

    /**
     * Get the server shop's short name. This is unique across all server shops and is used as more convenient
     * alternative to specifying the full UUID for the server shop in commands etc.
     * 
     * @return the server shop short name
     */
    String getShortName();

    Collection<RestockRule> getRestockRules();

    boolean addOrUpdateRestockRule(RestockRule rule);

    boolean deleteRestockRule(TradeResource key);
}
