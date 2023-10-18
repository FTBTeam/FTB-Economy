package dev.ftb.mods.ftbeconomy.resource.keys;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceSerializer;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;
import java.util.Optional;

public class ItemTradeResourceKey implements TradeResourceKey<ItemTradeResourceKey> {
    public static final ResourceLocation ID = FTBEconomyAPI.rl("item");
    public static final ItemTradeResourceKey.ItemTradeResourceSerializer SERIALIZER = new ItemTradeResourceSerializer();

    private final ItemStack stack;
    private final int hash;

    public ItemTradeResourceKey(ItemStack stack) {
        this.stack = stack;

        hash = Objects.hash(ID, stack.getItem(), stack.hasTag() ? Objects.requireNonNull(stack.getTag()).hashCode() : 0);
    }

    @Override
    public TradeResourceSerializer<ItemTradeResourceKey> getSerializer() {
        return SERIALIZER;
    }

    public ItemStack getStack() {
        return stack;
    }

    @Override
    public Component getDescription(long amount) {
        // TODO a better formatting method for the amount?
        return Component.literal(Long.toString(amount)).append(" x ").append(stack.getDisplayName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ItemTradeResourceKey that = (ItemTradeResourceKey) o;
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

    public static class ItemTradeResourceSerializer implements TradeResourceSerializer<ItemTradeResourceKey> {
        @Override
        public ResourceLocation getId() {
            return ID;
        }

        @Override
        public ItemTradeResourceKey fromNBT(CompoundTag tag) {
            return new ItemTradeResourceKey(ItemStack.of(tag.getCompound("item")));
        }

        @Override
        public CompoundTag toNBT(ItemTradeResourceKey key) {
            return Util.make(new CompoundTag(), tag -> tag.put("item", key.getStack().save(new CompoundTag())));
        }
    }
}
