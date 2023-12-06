package dev.ftb.mods.ftbeconomy.resource.keys;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceSerializer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class PlayerXPResourceKey extends TradeResourceKey.Simple<PlayerXPResourceKey> {
    public static final ResourceLocation ID = FTBEconomyAPI.rl("playerxp");
    private static final Component DESC = Component.translatable("ftbeconomy.resource_type.playerxp");

    public static final PlayerXPResourceKey INSTANCE = new PlayerXPResourceKey();
    public static final PlayerXPResourceSerializer SERIALIZER = new PlayerXPResourceSerializer();

    private PlayerXPResourceKey() {
        super(ID, DESC, new PlayerXPResourceSerializer());
    }

    public static class PlayerXPResourceSerializer extends TradeResourceSerializer.Simple<PlayerXPResourceKey> {
        private PlayerXPResourceSerializer() {
            super(ID, () -> INSTANCE);
        }
    }

    @Override
    public Component getDescription(long amount) {
        return Component.literal(Long.toString(amount)).withStyle(ChatFormatting.YELLOW)
                .append(" ").append(DESC.copy().withStyle(ChatFormatting.GREEN));
    }

    @Override
    public Component getDescription() {
        return DESC;
    }

    @Override
    public int naturalStackSize() {
        return 10;
    }
}
