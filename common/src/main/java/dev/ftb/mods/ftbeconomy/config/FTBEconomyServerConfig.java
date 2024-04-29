package dev.ftb.mods.ftbeconomy.config;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;

import java.util.UUID;

public class FTBEconomyServerConfig {
    public static long getMaxStorable(TradeResourceKey<?> key) {
        // TODO stub
        return Long.MAX_VALUE;
    }

    public static int getMaxTradeOffers(UUID ownerId) {
        // TODO stub
        return 10;
    }

    public static long getBasketTimeout() {
        // TODO stub
//        return 1000L * 10;  // 10 secs (for testing)
        return 1000L * 300;  // 5 mins
    }
}
