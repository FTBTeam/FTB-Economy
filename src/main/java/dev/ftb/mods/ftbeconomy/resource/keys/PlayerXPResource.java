package dev.ftb.mods.ftbeconomy.resource.keys;

import com.mojang.serialization.MapCodec;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.resource.transfer.PlayerXPTransferHandler;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.ItemIcon;
import dev.ftb.mods.ftblibrary.icon.LazyIcon;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

import java.util.Optional;

public class PlayerXPResource extends TradeResource.Simple {
    public static final ResourceLocation ID = FTBEconomyAPI.id("experience");
    private static final Component DESC = TradeResource.getTypeDescription(ID);

    public static final PlayerXPResource INSTANCE = new PlayerXPResource();
    private static final MapCodec<PlayerXPResource> CODEC = MapCodec.unit(INSTANCE);
    private static final StreamCodec<RegistryFriendlyByteBuf, PlayerXPResource> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private static final Icon ICON = ItemIcon.getItemIcon(Items.EXPERIENCE_BOTTLE);
    public static final Type<PlayerXPResource> TYPE = new Type<>(
            CODEC, STREAM_CODEC,
            new LazyIcon(() -> ItemIcon.getItemIcon(Items.EXPERIENCE_BOTTLE)),
            DESC,
            () -> INSTANCE
    );

    private PlayerXPResource() {
        super(ID);
    }

    @Override
    public Type<? extends TradeResource> type() {
        return TYPE;
    }

    @Override
    public Component getDescription(long amount) {
        return Component.literal(Long.toString(amount)).append(" ").append(DESC);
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

    @Override
    public Icon getIcon() {
        return ICON;
    }
}
