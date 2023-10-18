package dev.ftb.mods.ftbeconomy.resource.keys;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceSerializer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class FTBCoinResourceKey extends TradeResourceKey.Simple<FTBCoinResourceKey> {
    public static final ResourceLocation ID = FTBEconomyAPI.rl("ftbcoin");
    private static final Component DESC = Component.literal("FTBC");

    public static final FTBCoinResourceKey INSTANCE = new FTBCoinResourceKey();

    private FTBCoinResourceKey() {
        super(ID, DESC, new FTBCoinResourceSerializer());
    }

    public static class FTBCoinResourceSerializer extends TradeResourceSerializer.Simple<FTBCoinResourceKey> {
        public FTBCoinResourceSerializer() {
            super(ID, FTBCoinResourceKey::new);
        }
    }
}
