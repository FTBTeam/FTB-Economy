package dev.ftb.mods.ftbeconomy.config;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftblibrary.snbt.config.IntValue;
import dev.ftb.mods.ftblibrary.snbt.config.LongValue;
import dev.ftb.mods.ftblibrary.snbt.config.SNBTConfig;

public interface FTBEconomyServerConfig {
    String KEY = FTBEconomyAPI.MOD_ID + "-server";

    SNBTConfig CONFIG = SNBTConfig.create(KEY)
            .comment("Server-specific configuration for FTB Economy",
                    "Modpack defaults should be defined in <instance>/config/" + KEY + ".snbt",
                    "  (may be overwritten on modpack update)",
                    "Server admins may locally override this by copying into <instance>/world/serverconfig/" + KEY + ".snbt",
                    "  (will NOT be overwritten on modpack update)"
            );

    SNBTConfig SHOP = CONFIG.addGroup("shop");

    IntValue MAX_TRADE_OFFERS_PLAYER = SHOP.addInt("max_trade_offers_player", 20)
            .comment("Maximum number of trades a players can add to their own shop",
                    "A value of 0 prevents any player trades from being added (if you do this, it's also",
                    "recommended to remove the recipe for Shop blocks so players can't create useless shops)");

    IntValue MAX_TRADE_OFFERS_SERVER = SHOP.addInt("max_trade_offers_server", 0)
            .comment("Maximum number of trades that can be added to a server shop",
                    "0 indicates no limit");

    LongValue MAX_STORABLE_RESOURCES = SHOP.addLong("max_storable_resources", Long.MAX_VALUE, 1, Long.MAX_VALUE)
            .comment("Default maximum storage level for any particular trade resource",
                    "0 indicates that the resource may not be stored at all");

    IntValue SHOPPING_BASKET_TIMEOUT = SHOP.addInt("shopping_basket_timeout", 60)
            .comment("Inactivity timeout in seconds before a player's shopping basket is reset.",
                    "Since adding resources to the basket pulls them from the shop's general stock,",
                    "you should avoid allowing players to hold orders in their basket for too long");

    static long getMaxStorable(TradeResource key) {
        // TODO per-resource levels?
        return MAX_STORABLE_RESOURCES.get();
    }

    static int getMaxTradeOffers(Shop shop) {
        return getMaxTradeOffers(shop.isServerShop());
    }

    static int getMaxTradeOffers(boolean isServerShop) {
        if (isServerShop) {
            var max = MAX_TRADE_OFFERS_SERVER.get();
            return max == 0 ? Integer.MAX_VALUE : max;
        } else {
            // TODO FTB Ranks support for player shops
            return MAX_TRADE_OFFERS_PLAYER.get();
        }
    }

    static long getBasketTimeoutMs() {
        return SHOPPING_BASKET_TIMEOUT.get() * 1000L;
    }
}
