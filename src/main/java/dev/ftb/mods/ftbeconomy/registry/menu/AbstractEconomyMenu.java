package dev.ftb.mods.ftbeconomy.registry.menu;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import dev.ftb.mods.ftbeconomy.shop.AbstractShop;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public abstract class AbstractEconomyMenu<T extends AbstractEconomyBlockEntity> extends AbstractContainerMenu {
    protected T blockEntity;
    protected int playerSlotsStart;
    private final UUID shopId;
    private final boolean isServerShop;
    private Component shopDisplayName = Component.empty();
    private final Source source;

    public AbstractEconomyMenu(MenuType type, int windowId, Inventory invPlayer, RegistryFriendlyByteBuf extraData) {
        // see writeMenuData() for corresponding network write
        this(type, windowId, invPlayer,
                Source.STREAM_CODEC.decode(extraData),
                extraData.readUUID(),
                extraData.readBoolean()
        );

        shopDisplayName = ComponentSerialization.STREAM_CODEC.decode(extraData);

        addSlots(invPlayer);
    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public static void writeMenuData(RegistryFriendlyByteBuf buf, Source source, Optional<Shop> shop) {
        // see AbstractEconomyMenu ctor for corresponding read
        Source.STREAM_CODEC.encode(buf, source);
        buf.writeUUID(shop.map(Shop::getOwnerId).orElse(Util.NIL_UUID));
        buf.writeBoolean(shop.map(Shop::isServerShop).orElse(false));
        ComponentSerialization.STREAM_CODEC.encode(buf, shop.map(Shop::getDisplayName).orElse(AbstractShop.UNKNOWN_NAME));
    }

    protected AbstractEconomyMenu(@Nullable MenuType<?> menuType, int id, Inventory inventory, Source source, UUID shopId, boolean isServerShop) {
        super(menuType, id);

        this.source = source;
        this.shopId = shopId;
        this.isServerShop = isServerShop;

        switch (source.type) {
            case BLOCK -> {
                BlockEntity te0 = inventory.player.level().getBlockEntity(source.pos);
                if (te0 instanceof AbstractEconomyBlockEntity) {
                    //noinspection unchecked
                    blockEntity = (T) te0;  // should be safe: T extends AbstractEconomyBlockEntity, and we're doing an instanceof
                } else {
                    blockEntity = null;
                }
            }
            default -> {}
        }

        addSlots(inventory);
    }

    /**
     * Gets the connected shop if called server-side. Returns {@code Optional.empty()} if called client-side.
     * @return the connected shop
     */
    public Optional<Shop> getConnectedShop() {
        return blockEntity != null ?
                blockEntity.getConnectedShop() :
                FTBEconomyAPI.api().getShopManager().getShop(shopId);
    }

    protected void addSlots(Inventory inventory) {
        addPlayerSlots(inventory, 290, 80);
    }

    public Component getShopDisplayName() {
        return shopDisplayName;
    }

    public UUID getShopId() {
        return shopId;
    }

    public boolean isServerShop() {
        return isServerShop;
    }

    protected void addPlayerSlots(Inventory inventory, int xOffset, int yOffset) {
        playerSlotsStart = slots.size();

        // Add the player's inventory slots
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                addSlot(new PositionableSlot.Basic(inventory, col + row * 9 + 9, xOffset - col * 18, yOffset - row * 18, PositionableSlot.Anchor.BOTTOM_RIGHT));
            }
        }

        // Add the player's hotbar slots
        for (int hotbar = 0; hotbar < 9; ++hotbar) {
            addSlot(new PositionableSlot.Basic(inventory, hotbar, xOffset - hotbar * 18, yOffset - 58, PositionableSlot.Anchor.BOTTOM_RIGHT));
        }
    }

    public void repositionSlots(int guiWidth, int guiHeight) {
        for (int i = 0; i < slots.size(); i++) {
            if (slots.get(i) instanceof PositionableSlot ps) {
                slots.set(i, ps.repositionSlot(guiWidth, guiHeight));
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        Slot srcSlot = slots.get(slot);
        if (srcSlot == null || !srcSlot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack srcStack = srcSlot.getItem().copy();
        ItemStack copyOfSrcStack = srcStack.copy();

        if (slot < playerSlotsStart) {
            if (!moveItemStackToHotbarOrInventory(srcStack, playerSlotsStart))
                return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(srcStack, 0, playerSlotsStart, false))
                return ItemStack.EMPTY;
        }

        srcSlot.set(srcStack);
        srcSlot.onQuickCraft(srcStack, copyOfSrcStack);
        srcSlot.onTake(player, srcStack);

        return copyOfSrcStack;
    }

    boolean moveItemStackToHotbarOrInventory(ItemStack stack, int startIndex) {
        return moveItemStackTo(stack, startIndex + 27, startIndex + 36, false)
                || moveItemStackTo(stack, startIndex, startIndex + 27, false);
    }

    @Override
    public boolean stillValid(Player player) {
        return blockEntity == null || blockEntity.isGuiUseableByPlayer(player);
    }

    @Nullable
    public T getBlockEntity() {
        return blockEntity;
    }

    public Source getSource() {
        return source;
    }

    // indicates how the shop was opened
    public record Source(Type type, BlockPos pos, int entityId, InteractionHand hand) {
        public static final StreamCodec<FriendlyByteBuf, Source> STREAM_CODEC = StreamCodec.composite(
                NeoForgeStreamCodecs.enumCodec(Type.class), Source::type,
                BlockPos.STREAM_CODEC, Source::pos,
                ByteBufCodecs.INT, Source::entityId,
                NeoForgeStreamCodecs.enumCodec(InteractionHand.class), Source::hand,
                Source::new
        );

        public static Source blockEntity(BlockPos blockPos) {
            return new Source(Type.BLOCK, blockPos, 0, InteractionHand.MAIN_HAND);
        }

        public static Source command() {
            return new Source(Type.COMMAND, BlockPos.ZERO, 0, InteractionHand.MAIN_HAND);
        }

        public enum Type {
            BLOCK,
            ENTITY,
            ITEM,
            COMMAND
        }
    }
}
