package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceSerializer;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;
import java.util.Optional;

/**
 * We can't use actual ItemTradeResourceKey because ItemStacks won't work in a test environment
 * So this is a fake item resource key which uses a String and a CompoundTag instead
 */
public class FakeItemResourceKey implements TradeResourceKey<FakeItemResourceKey> {
    public static final ResourceLocation ID = FTBEconomyAPI.rl("item");
    public static final DummyItemSerializer SERIALIZER = new DummyItemSerializer();

    private final FakeStack stack;
    private final int hash;

    public FakeItemResourceKey(FakeStack stack) {
        this.stack = stack;

        hash = Objects.hash(ID, stack);
    }

    @Override
    public TradeResourceSerializer<FakeItemResourceKey> getSerializer() {
        return SERIALIZER;
    }

    public FakeStack getStack() {
        return stack;
    }

    @Override
    public Component getDescription(long amount) {
        return Component.literal(Long.toString(amount)).append(" x ").append(getDescription());
    }

    @Override
    public Component getDescription() {
        return Component.literal(stack.name());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FakeItemResourceKey that = (FakeItemResourceKey) o;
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
        return 64;
    }

    public record FakeStack(String name, CompoundTag tag) {
        public CompoundTag save(CompoundTag compoundTag) {
            compoundTag.putString("name", name);
            if (tag != null && !tag.isEmpty()) compoundTag.put("tag", tag);
            return compoundTag;
        }

        public static FakeStack of(String name) {
            return new FakeStack(name, new CompoundTag());
        }

        public static FakeStack fromNBT(CompoundTag tag) {
            return new FakeStack(tag.getString("name"), tag.getCompound("tag"));
        }
    }

    public static class DummyItemSerializer implements TradeResourceSerializer<FakeItemResourceKey> {
        @Override
        public ResourceLocation getId() {
            return ID;
        }

        @Override
        public FakeItemResourceKey fromNBT(CompoundTag tag) {
            return new FakeItemResourceKey(FakeStack.fromNBT(tag.getCompound("item")));
        }

        @Override
        public CompoundTag toNBT(FakeItemResourceKey key) {
            return Util.make(new CompoundTag(), tag -> tag.put("item", key.getStack().save(new CompoundTag())));
        }
    }
}
