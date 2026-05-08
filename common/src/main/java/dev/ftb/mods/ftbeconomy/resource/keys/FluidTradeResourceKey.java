package dev.ftb.mods.ftbeconomy.resource.keys;

import dev.architectury.fluid.FluidStack;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceSerializer;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import org.apache.commons.lang3.Validate;

import java.util.Objects;
import java.util.Optional;

public class FluidTradeResourceKey implements TradeResourceKey<FluidTradeResourceKey> {
    public static final ResourceLocation ID = FTBEconomyAPI.rl("fluid");
    public static final FluidTradeResourceSerializer SERIALIZER = new FluidTradeResourceSerializer();

    private final FluidStack stack;
    private final int hash;

    public FluidTradeResourceKey(FluidStack stack) {
        Validate.isTrue(!stack.isEmpty());

        this.stack = stack;

        hash = Objects.hash(ID, stack.getFluid(), stack.getComponents().hashCode());
    }

    @Override
    public TradeResourceSerializer<FluidTradeResourceKey> getSerializer() {
        return SERIALIZER;
    }

    public FluidStack getFluidStack() {
        return stack;
    }

    public static FluidStack getFluidStack(TradeResourceKey<?> key) {
        return key instanceof FluidTradeResourceKey fk ? fk.getFluidStack() : FluidStack.empty();
    }

    @Override
    public Component getDescription(long amount) {
        return Component.literal(MiscUtil.friendlyAmount(amount)).append("mB ").append(stack.getName());
    }

    @Override
    public Component getDescription() {
        return stack.getName();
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
    public Optional<CompoundTag> extraNBT() {
        return Optional.ofNullable(getSerializer().toNBT(this));
    }

    @Override
    public int naturalStackSize() {
        return 1000;
    }

    public static class FluidTradeResourceSerializer implements TradeResourceSerializer<FluidTradeResourceKey> {
        @Override
        public ResourceLocation getId() {
            return ID;
        }

        @Override
        public FluidTradeResourceKey fromNBT(CompoundTag tag) {
            FluidStack stack = FluidStack.CODEC.parse()
            Fluid fluid = BuiltInRegistries.FLUID.get(ResourceLocation.parse(tag.getString("fluid")));
            FluidStack stack = FluidStack.create(fluid, 1000L);
            if (tag.contains("tag", Tag.TAG_COMPOUND)) {
                stack.setTag(tag.getCompound("tag"));
            }
            return new FluidTradeResourceKey(stack);
        }

        @Override
        public CompoundTag toNBT(FluidTradeResourceKey key) {
            return Util.make(MiscUtil.singleLineSNBT(), tag -> {
                ResourceLocation itemId = BuiltInRegistries.FLUID.getKey(key.stack.getFluid());
                tag.putString("fluid", itemId.toString());
                if (key.stack.getTag() != null) {
                    tag.put("tag", key.stack.getTag().copy());
                }
            });
        }
    }
}
