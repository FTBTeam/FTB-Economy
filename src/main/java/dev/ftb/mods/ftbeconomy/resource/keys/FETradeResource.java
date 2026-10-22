package dev.ftb.mods.ftbeconomy.resource.keys;

import com.mojang.serialization.MapCodec;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.icon.Icon;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public class FETradeResource extends TradeResource.Simple {
    public static final ResourceLocation ID = FTBEconomyAPI.id("fe");
    private static final Component DESC = TradeResource.getTypeDescription(ID);

    public static final FETradeResource INSTANCE = new FETradeResource();
    public static final MapCodec<FETradeResource> CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, FETradeResource> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final Type<FETradeResource> TYPE = new Type<>(CODEC, STREAM_CODEC,
            Icon.getIcon(Textures.ENERGY_BOLT),
            DESC,
            () -> INSTANCE
    );

    protected FETradeResource() {
        super(ID);
    }

    @Override
    public Type<? extends TradeResource> type() {
        return TYPE;
    }

    @Override
    public int naturalStackSize() {
        return 1000;
    }

    @Override
    public Optional<PlayerTransferHandler> getPlayerTransferHandler() {
        return Optional.empty();
    }
}
