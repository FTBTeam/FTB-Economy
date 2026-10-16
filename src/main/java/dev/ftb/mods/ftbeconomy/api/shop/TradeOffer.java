package dev.ftb.mods.ftbeconomy.api.shop;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a trade offer which has been added to a shop.
 */
public interface TradeOffer {
    /**
     * Get the shop this offer belongs to. All offers belong to exactly one shop.
     *
     * @return the shop
     */
    Shop getShop();

    /**
     * Get the unique ID for this offer.
     *
     * @return the offer ID
     */
    long getOfferId();

    /**
     * Get the resource being offered.
     *
     * @return the offering resource bundle
     */
    TradeResourceBundle offering();

    /**
     * Get the resources being asked for in return.
     *
     * @return the asked-for resource bundle
     */
    TradeResourceBundle asking();

    /**
     * If true, stock will not be removed from the seller when the order is processed. This is intended for server
     * shops which can supply resources infinitely, never for player shops.
     *
     * @return true if the resources being offered should come from an infinite supply
     */
    boolean areOfferedResourcesInfinite();

    default List<? extends Component> getDisplayStrings(boolean extended) {
        return Util.make(new ArrayList<>(), list -> {
            list.add(Component.translatable("ftbeconomy.misc.offering").append(": ").withStyle(ChatFormatting.YELLOW));
            list.addAll(offering().getDisplayStrings());
            list.add(Component.translatable("ftbeconomy.misc.asking").append(": ").withStyle(ChatFormatting.YELLOW));
            list.addAll(asking().getDisplayStrings());
            if (extended) {
                list.add(Component.translatable("ftbeconomy.misc.offer_id", getOfferId()).withStyle(ChatFormatting.DARK_GRAY));
            }
        });
    }

    UUID getShopId();
}
