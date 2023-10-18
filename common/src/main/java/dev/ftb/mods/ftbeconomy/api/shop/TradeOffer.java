package dev.ftb.mods.ftbeconomy.api.shop;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;

import java.util.UUID;

public interface TradeOffer {
    UUID getOfferId();

    TradeResourceBundle offering();

    TradeResourceBundle asking();
}
