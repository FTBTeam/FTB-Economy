package dev.ftb.mods.ftbeconomy.resource.keys;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.PlayerTransferHandler;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.resource.transfer.PlayerItemTransferHandler;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.ItemIcon;
import dev.ftb.mods.ftblibrary.util.ModUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.Lazy;
import org.apache.commons.lang3.Validate;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public class ItemTradeResource implements TradeResource {
    public static final ResourceLocation ID = FTBEconomyAPI.id("item");
    private static final Component DESC = TradeResource.getTypeDescription(ID);

    public static final MapCodec<ItemTradeResource> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
        ItemStack.SINGLE_ITEM_CODEC.fieldOf("stack").forGetter(ItemTradeResource::getStack)
    ).apply(builder, ItemTradeResource::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemTradeResource> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, ItemTradeResource::getStack,
            ItemTradeResource::new
    );
    public static final Type<ItemTradeResource> TYPE = new Type<>(
            CODEC, STREAM_CODEC,
            Icon.getIcon(Textures.ITEM_ICON),
            DESC,
            () -> new ItemTradeResource(Items.STONE)
    );

    private final ItemStack stack;  // TODO make this a ItemResource in 26.x
    private final int hash;
    private final Lazy<Icon> icon = Lazy.of(this::makeIcon);

    public ItemTradeResource(ItemStack stack) {
        Validate.isTrue(!stack.isEmpty());

        this.stack = stack.copyWithCount(1);

        hash = Objects.hash(ID, ItemStack.hashItemAndComponents(stack));
    }

    public ItemTradeResource(Item item) {
        this(new ItemStack(item));
    }

    public ItemStack getStack() {
        return stack.copy();
    }

    public ItemStack getStack(int amount) {
        return stack.copyWithCount(Math.min(amount, stack.getMaxStackSize()));
    }

    @Override
    public Type<? extends TradeResource> type() {
        return TYPE;
    }

    @Override
    public Component getDescription(long amount) {
        return Component.literal(MiscUtil.friendlyAmount(amount)).append(" ").append(stack.getItem().getDescription());
    }

    @Override
    public String getModName() {
        return ModList.get().isLoaded("modnametooltip") ? "" : ModUtils.getModName(stack.getItem()).orElse("");
    }

    @Override
    public Component getDescription() {
        return stack.getItem().getDescription();
    }

    @Override
    public void addTooltip(long amount, Consumer<Component> consumer, Player player) {
        List<Component> lines = stack.getTooltipLines(Item.TooltipContext.of(player.level().registryAccess()), player, TooltipFlag.NORMAL);
        if (!lines.isEmpty()) {
            lines.set(0, getDescription(amount));
        }
        lines.forEach(consumer);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ItemTradeResource that = (ItemTradeResource) o;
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

    @Override
    public Icon getIcon() {
        return icon.get();
    }

    private Icon makeIcon() {
        return ItemIcon.getItemIcon(stack);
    }
}
