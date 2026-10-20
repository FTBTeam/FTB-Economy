package dev.ftb.mods.ftbeconomy.resource.keys;

import com.mojang.serialization.MapCodec;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.resource.transfer.PlayerCoinTransferHandler;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public class FTBCoinResource extends TradeResource.Simple {
    public static final ResourceLocation ID = FTBEconomyAPI.id("ftbcoin");
    private static final Component DESC = TradeResource.getTypeDescription(ID);

    public static final FTBCoinResource INSTANCE = new FTBCoinResource();
    public static final MapCodec<FTBCoinResource> CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, FTBCoinResource> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final Type<FTBCoinResource> TYPE = new Type<>(CODEC, STREAM_CODEC,
            Icons.MONEY,
            DESC,
            () -> INSTANCE
    );

    private FTBCoinResource() {
        super(ID);
    }

    @Override
    public Type<? extends TradeResource> type() {
        return TYPE;
    }

    @Override
    public Component getDescription(long amount) {
        return Component.literal(String.format("%,d", amount)).append(" ").append(DESC);
    }

    @Override
    public String getModName() {
        return FTBEconomyAPI.MOD_NAME;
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

    @Override
    public Icon getIcon() {
        return Icons.MONEY;
    }
}
