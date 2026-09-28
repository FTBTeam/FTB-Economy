package dev.ftb.mods.ftbeconomy.resource.keys;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;
import org.apache.commons.lang3.Validate;

import java.util.Objects;
import java.util.Optional;

public class FluidTradeResourceKey implements TradeResourceKey {
    public static final ResourceLocation ID = FTBEconomyAPI.id("fluid");
    public static final MapCodec<FluidTradeResourceKey> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
        FluidStack.CODEC.fieldOf("fluidstack").forGetter(FluidTradeResourceKey::getFluidStack)
    ).apply(builder, FluidTradeResourceKey::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidTradeResourceKey> STREAM_CODEC = StreamCodec.composite(
            FluidStack.STREAM_CODEC, FluidTradeResourceKey::getFluidStack,
            FluidTradeResourceKey::new
    );
    public static final Type<FluidTradeResourceKey> TYPE = new Type<>(ID, CODEC, STREAM_CODEC);

    private final FluidStack stack;
    private final int hash;

    public FluidTradeResourceKey(FluidStack stack) {
        Validate.isTrue(!stack.isEmpty());

        this.stack = stack;

        hash = Objects.hash(ID, stack.getFluid(), stack.getComponents().hashCode());
    }

    public FluidStack getFluidStack() {
        return stack;
    }

    public static FluidStack getFluidStackForKey(TradeResourceKey key) {
        return key instanceof FluidTradeResourceKey fk ? fk.getFluidStack() : FluidStack.EMPTY;
    }

    @Override
    public Type<? extends TradeResourceKey> type() {
        return TYPE;
    }

    @Override
    public Component getDescription(long amount) {
        return Component.literal(MiscUtil.friendlyAmount(amount)).append("mB ").append(stack.getHoverName());
    }

    @Override
    public Component getDescription() {
        return stack.getHoverName();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FluidTradeResourceKey that = (FluidTradeResourceKey) o;
        return hash == that.hash;
    }

    @Override
    public int hashCode() {
        return hash;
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
