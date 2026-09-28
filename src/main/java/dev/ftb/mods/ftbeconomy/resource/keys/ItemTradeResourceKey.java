package dev.ftb.mods.ftbeconomy.resource.keys;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.resource.transfer.PlayerItemTransferHandler;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.Validate;

import java.util.Objects;
import java.util.Optional;

public class ItemTradeResourceKey implements TradeResourceKey {
    public static final ResourceLocation ID = FTBEconomyAPI.id("item");
    public static final MapCodec<ItemTradeResourceKey> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
        ItemStack.CODEC.fieldOf("stack").forGetter(ItemTradeResourceKey::getStack)
    ).apply(builder, ItemTradeResourceKey::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemTradeResourceKey> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, ItemTradeResourceKey::getStack,
            ItemTradeResourceKey::new
    );
    public static final Type<ItemTradeResourceKey> TYPE = new Type<>(ID, CODEC, STREAM_CODEC);

    private final ItemStack stack;
    private final int hash;

    public ItemTradeResourceKey(ItemStack stack) {
        Validate.isTrue(!stack.isEmpty());

        this.stack = stack;

        hash = Objects.hash(ID, ItemStack.hashItemAndComponents(stack));
    }

    public ItemTradeResourceKey(Item item) {
        this(new ItemStack(item));
    }

    public ItemStack getStack() {
        return stack;
    }

    public ItemStack getStack(int amount) {
        return stack.copyWithCount(Math.min(amount, stack.getMaxStackSize()));
    }

    @Override
    public Type<? extends TradeResourceKey> type() {
        return TYPE;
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
        return "ItemTradeResource[" + BuiltInRegistries.ITEM.getKey(stack.getItem()) + "]";
    }

    @Override
    public int naturalStackSize() {
        return stack.getMaxStackSize();
    }

    @Override
    public Optional<PlayerTransferHandler> getPlayerTransferHandler() {
        return Optional.of(PlayerItemTransferHandler.INSTANCE);
    }

    public static ItemStack getStackForKey(TradeResourceKey key) {
        return key instanceof ItemTradeResourceKey ik ? ik.getStack() : ItemStack.EMPTY;
    }
}
