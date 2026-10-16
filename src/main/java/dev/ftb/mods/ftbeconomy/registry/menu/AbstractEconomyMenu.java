package dev.ftb.mods.ftbeconomy.registry.menu;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public abstract class AbstractEconomyMenu<T extends AbstractEconomyBlockEntity> extends AbstractContainerMenu {
    @Nullable
    protected T blockEntity;
    protected int playerSlotsStart;
    private final UUID shopId;
    private final boolean isServerShop;
    private Component shopDisplayName = Component.empty();

    public AbstractEconomyMenu(MenuType type, int windowId, Inventory invPlayer, RegistryFriendlyByteBuf extraData) {
        // see AbstractEconomyBlockEntity#writeMenuData() for corresponding network write
        this(type, windowId, invPlayer,
                extraData.readOptional(b -> b.readBlockPos()),
                extraData.readUUID(),
                extraData.readBoolean()
        );

        shopDisplayName = ComponentSerialization.STREAM_CODEC.decode(extraData);

        addSlots(invPlayer);
    }

    protected AbstractEconomyMenu(@Nullable MenuType<?> menuType, int id, Inventory inventory, @SuppressWarnings("OptionalUsedAsFieldOrParameterType") Optional<BlockPos> pos, UUID shopId, boolean isServerShop) {
        super(menuType, id);

        this.shopId = shopId;
        this.isServerShop = isServerShop;

        if (pos.isPresent()) {
            BlockEntity te0 = inventory.player.level().getBlockEntity(pos.get());
            if (te0 instanceof AbstractEconomyBlockEntity) {
                //noinspection unchecked
                blockEntity = (T) te0;  // should be safe: T extends AbstractEconomyBlockEntity, and we're doing an instanceof
            } else {
                blockEntity = null;
            }
        } else {
            blockEntity = null;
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

    protected abstract void addSlots(Inventory inventory);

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
                addSlot(new PositionableSlot.Basic(inventory, col + row * 9 + 9, xOffset + col * 18, yOffset - row * 18, PositionableSlot.Anchor.BOTTOM_LEFT));
            }
        }

        // Add the player's hotbar slots
        for (int hotbar = 0; hotbar < 9; ++hotbar) {
            addSlot(new PositionableSlot.Basic(inventory, hotbar, xOffset + hotbar * 18, yOffset - 58, PositionableSlot.Anchor.BOTTOM_LEFT));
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
        return blockEntity.isGuiUseableByPlayer(player);
    }

    @Nullable
    public T getBlockEntity() {
        return blockEntity;
    }
}
