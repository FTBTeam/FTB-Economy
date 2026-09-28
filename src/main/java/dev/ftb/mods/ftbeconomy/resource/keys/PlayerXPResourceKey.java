package dev.ftb.mods.ftbeconomy.resource.keys;

import com.mojang.serialization.MapCodec;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.resource.transfer.PlayerXPTransferHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public class PlayerXPResourceKey extends TradeResourceKey.Simple {
    public static final ResourceLocation ID = FTBEconomyAPI.id("playerxp");
    private static final Component DESC = Component.translatable("ftbeconomy.resource_type.playerxp");

    public static final PlayerXPResourceKey INSTANCE
            = new PlayerXPResourceKey();
    public static final MapCodec<PlayerXPResourceKey> CODEC
            = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerXPResourceKey> STREAM_CODEC
            = StreamCodec.unit(INSTANCE);
    public static final Type<PlayerXPResourceKey> TYPE
            = new Type<>(ID, CODEC, STREAM_CODEC);

    private PlayerXPResourceKey() {
        super(DESC);
    }

    @Override
    public Type<? extends TradeResourceKey> type() {
        return TYPE;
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

    @Override
    public Optional<PlayerTransferHandler> getPlayerTransferHandler() {
        return Optional.of(PlayerXPTransferHandler.INSTANCE);
    }
}
