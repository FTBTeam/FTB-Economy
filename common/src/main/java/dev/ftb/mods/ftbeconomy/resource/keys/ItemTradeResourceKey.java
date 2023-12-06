package dev.ftb.mods.ftbeconomy.resource.keys;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceSerializer;
import dev.ftb.mods.ftbeconomy.client.util.GuiUtil;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.Validate;

import java.util.Objects;
import java.util.Optional;

public class ItemTradeResourceKey implements TradeResourceKey<ItemTradeResourceKey> {
    public static final ResourceLocation ID = FTBEconomyAPI.rl("item");
    public static final ItemTradeResourceKey.ItemTradeResourceSerializer SERIALIZER = new ItemTradeResourceSerializer();

    private final ItemStack stack;
    private final int hash;

    public ItemTradeResourceKey(ItemStack stack) {
        Validate.isTrue(!stack.isEmpty());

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

    public ItemStack getStack(int amount) {
        return stack.copyWithCount(Math.min(amount, stack.getMaxStackSize()));
    }

    @Override
    public Component getDescription(long amount) {
        return Component.literal(MiscUtil.friendlyAmount(amount)).append(" x ").append(stack.getDisplayName());
    }

    @Override
    public Component getDescription() {
        return stack.getItem().getDescription();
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
    public String toString() {
        return "ItemTradeResource[" + stack.getItem().arch$registryName() + "]";
    }

    @Override
    public Optional<CompoundTag> extraNBT() {
        return Optional.ofNullable(getSerializer().toNBT(this));
    }

    @Override
    public int naturalStackSize() {
        return stack.getMaxStackSize();
    }

    public static ItemStack getStack(TradeResourceKey<?> key) {
        return key instanceof ItemTradeResourceKey ik ? ik.getStack() : ItemStack.EMPTY;
    }

    public static class ItemTradeResourceSerializer implements TradeResourceSerializer<ItemTradeResourceKey> {
        @Override
        public ResourceLocation getId() {
            return ID;
        }

        @Override
        public ItemTradeResourceKey fromNBT(CompoundTag tag) {
            Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(tag.getString("item")));
            ItemStack stack = new ItemStack(item);
            if (tag.contains("tag", Tag.TAG_COMPOUND)) {
                stack.setTag(tag.getCompound("tag"));
            }
            return new ItemTradeResourceKey(stack);
        }

        @Override
        public CompoundTag toNBT(ItemTradeResourceKey key) {
            return Util.make(MiscUtil.singleLineSNBT(), tag -> {
                ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(key.stack.getItem());
                tag.putString("item", itemId.toString());
                if (key.stack.getTag() != null) {
                    tag.put("tag", key.stack.getTag().copy());
                }
            });
        }
    }
}
