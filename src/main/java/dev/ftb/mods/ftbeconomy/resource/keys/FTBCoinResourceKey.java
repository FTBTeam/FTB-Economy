package dev.ftb.mods.ftbeconomy.resource.keys;

import com.mojang.serialization.MapCodec;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.resource.transfer.PlayerCoinTransferHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public class FTBCoinResourceKey extends TradeResourceKey.Simple {
    public static final ResourceLocation ID = FTBEconomyAPI.id("ftbcoin");
    private static final Component DESC = Component.literal("FTB¢");

    public static final FTBCoinResourceKey INSTANCE = new FTBCoinResourceKey();
    public static final MapCodec<FTBCoinResourceKey> CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, FTBCoinResourceKey> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final Type<FTBCoinResourceKey> TYPE = new Type<>(ID, CODEC, STREAM_CODEC);

    private FTBCoinResourceKey() {
        super(DESC);
    }

    @Override
    public Type<? extends TradeResourceKey> type() {
        return TYPE;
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

    @Override
    public Optional<PlayerTransferHandler> getPlayerTransferHandler() {
        return Optional.of(PlayerCoinTransferHandler.INSTANCE);
    }
}
