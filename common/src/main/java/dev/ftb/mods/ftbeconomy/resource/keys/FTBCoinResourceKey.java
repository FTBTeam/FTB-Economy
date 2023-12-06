package dev.ftb.mods.ftbeconomy.resource.keys;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceSerializer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class FTBCoinResourceKey extends TradeResourceKey.Simple<FTBCoinResourceKey> {
    public static final ResourceLocation ID = FTBEconomyAPI.rl("ftbcoin");
    private static final Component DESC = Component.literal("FTB¢");

    public static final FTBCoinResourceKey INSTANCE = new FTBCoinResourceKey();
    public static final FTBCoinResourceSerializer SERIALIZER = new FTBCoinResourceSerializer();

    private FTBCoinResourceKey() {
        super(ID, DESC, new FTBCoinResourceSerializer());
    }

    public static class FTBCoinResourceSerializer extends TradeResourceSerializer.Simple<FTBCoinResourceKey> {
        private FTBCoinResourceSerializer() {
            super(ID, () -> INSTANCE);
        }
    }

    @Override
    public Component getDescription(long amount) {
        return Component.literal(Long.toString(amount))
                .append(" ").append(DESC.copy().withStyle(ChatFormatting.GREEN));
    }

    @Override
    public Component getDescription() {
        return DESC;
    }

    @Override
    public int naturalStackSize() {
        return 1000;
    }
}
