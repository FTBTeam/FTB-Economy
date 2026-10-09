package dev.ftb.mods.ftbeconomy.resource.keys;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.client.util.EconomyClientUtil;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icon;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.fluids.FluidStack;
import org.apache.commons.lang3.Validate;

import java.util.Objects;
import java.util.Optional;

public class FluidTradeResource implements TradeResource {
    public static final ResourceLocation ID = FTBEconomyAPI.id("fluid");
    public static final MapCodec<FluidTradeResource> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
        FluidStack.CODEC.fieldOf("fluidstack").forGetter(FluidTradeResource::getFluidStack)
    ).apply(builder, FluidTradeResource::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidTradeResource> STREAM_CODEC = StreamCodec.composite(
            FluidStack.STREAM_CODEC, FluidTradeResource::getFluidStack,
            FluidTradeResource::new
    );
    public static final Type<FluidTradeResource> TYPE = new Type<>(CODEC, STREAM_CODEC);

    private final FluidStack stack;
    private final int hash;
    private final Lazy<Icon> icon = Lazy.of(this::makeIcon);

    public FluidTradeResource(FluidStack stack) {
        Validate.isTrue(!stack.isEmpty());

        this.stack = stack;

        hash = Objects.hash(ID, stack.getFluid(), stack.getComponents().hashCode());
    }

    public FluidStack getFluidStack() {
        return stack.copy();
    }

    @Override
    public Type<? extends TradeResource> type() {
        return TYPE;
    }

    @Override
    public Component getDescription(long amount) {
        return Component.literal(MiscUtil.friendlyAmount(amount)).append("mB ").append(stack.getHoverName()).withStyle(ChatFormatting.GREEN);
    }

    @Override
    public Component getDescription() {
        return stack.getHoverName();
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
                .withTint(Color4I.rgb(EconomyClientUtil.getFluidColor(getFluidStack())));
    }

    @Override
    public Optional<PlayerTransferHandler> getPlayerTransferHandler() {
        return Optional.empty();
    }
}
