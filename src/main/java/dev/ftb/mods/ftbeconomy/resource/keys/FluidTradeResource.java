package dev.ftb.mods.ftbeconomy.resource.keys;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.client.util.EconomyClientUtil;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.ItemIcon;
import dev.ftb.mods.ftblibrary.icon.LazyIcon;
import dev.ftb.mods.ftblibrary.util.ModUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import org.apache.commons.lang3.Validate;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public class FluidTradeResource implements TradeResource {
    public static final ResourceLocation ID = FTBEconomyAPI.id("fluid");
    private static final Component DESC = TradeResource.getTypeDescription(ID);

    public static final MapCodec<FluidTradeResource> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            FluidStack.CODEC.fieldOf("fluidstack").forGetter(FluidTradeResource::getFluidStack)
    ).apply(builder, FluidTradeResource::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidTradeResource> STREAM_CODEC = StreamCodec.composite(
            FluidStack.STREAM_CODEC, FluidTradeResource::getFluidStack,
            FluidTradeResource::new
    );
    public static final Type<FluidTradeResource> TYPE = new Type<>(
            CODEC, STREAM_CODEC,
            new LazyIcon(() -> ItemIcon.getItemIcon(Items.WATER_BUCKET)),
            DESC,
            () -> new FluidTradeResource(Fluids.WATER)
    );

    private final FluidStack stack;
    private final int hash;
    private final Lazy<Icon> icon = Lazy.of(this::makeIcon);

    public FluidTradeResource(FluidStack stack) {
        Validate.isTrue(!stack.isEmpty());

        this.stack = stack;

        hash = Objects.hash(ID, stack.getFluid(), stack.getComponents().hashCode());
    }

    public FluidTradeResource(Fluid fluid) {
        this(new FluidStack(fluid, FluidType.BUCKET_VOLUME));
    }

    public FluidStack getFluidStack() {
        return stack.copy();
    }

    public FluidStack getFluidStack(int amount) {
        return stack.copyWithAmount(amount);
    }

    @Override
    public Type<? extends TradeResource> type() {
        return TYPE;
    }

    @Override
    public Component getDescription(long amount) {
        return Component.literal(MiscUtil.friendlyAmount(amount)).append(" mB ").append(stack.getHoverName());
    }

    @Override
    public Component getDescription() {
        return stack.getHoverName();
    }

    @Override
    public String getModName() {
        return ModUtils.getModName(stack.getFluid()).orElse("");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FluidTradeResource that = (FluidTradeResource) o;
        return hash == that.hash;
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public String toString() {
        return "FluidTradeResource[" + BuiltInRegistries.FLUID.getKey(stack.getFluid()) + "]";
    }

    @Override
    public int naturalStackSize() {
        return 1000;
    }

    @Override
    public Icon getIcon() {
        return icon.get();
    }

    private Icon makeIcon() {
        return Icon.getIcon(EconomyClientUtil.getStillTexture(getFluidStack()))
                .withTint(Color4I.rgb(EconomyClientUtil.getFluidColor(getFluidStack())))
                .combineWith(Icon.getIcon(Textures.TANK_FRAME));
    }

    @Override
    public Optional<PlayerTransferHandler> getPlayerTransferHandler() {
        return Optional.empty();
    }
}
