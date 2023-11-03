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
}
