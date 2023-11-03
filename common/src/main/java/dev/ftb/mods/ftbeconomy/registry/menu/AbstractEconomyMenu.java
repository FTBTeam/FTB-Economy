package dev.ftb.mods.ftbeconomy.registry.menu;

import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractEconomyMenu<T extends AbstractEconomyBlockEntity> extends AbstractContainerMenu {
    protected T blockEntity;
    protected int playerSlotsStart;

    public AbstractEconomyMenu(MenuType type, int windowId, Inventory invPlayer, FriendlyByteBuf extraData) {
        this(type, windowId, invPlayer, getTilePos(extraData));
    }

    public AbstractEconomyMenu(MenuType type, int windowId, Inventory invPlayer) {
        this(type, windowId, invPlayer, (BlockPos) null);
    }

    protected AbstractEconomyMenu(@Nullable MenuType<?> menuType, int id, Inventory inventory, BlockPos pos) {
        super(menuType, id);

        if (pos != null) {
            BlockEntity te0 = inventory.player.level().getBlockEntity(pos);
            if (te0 instanceof AbstractEconomyBlockEntity) {
                //noinspection unchecked
                blockEntity = (T) te0;  // should be safe: T extends AbstractEconomyBlockEntity, and we're doing an instanceof
            } else {
                blockEntity = null;
            }
        } else {
            blockEntity = null;
        }
    }

    protected void addPlayerSlots(Inventory inventory, int xOffset, int yOffset) {
        playerSlotsStart = slots.size();

        // Add the player's inventory slots
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                addSlot(new Slot(inventory, col + row * 9 + 9, xOffset + col * 18, yOffset + row * 18));
            }
        }

        // Add the player's hotbar slots
        for (int hotbar = 0; hotbar < 9; ++hotbar) {
            addSlot(new Slot(inventory, hotbar, xOffset + hotbar * 18, yOffset + 58));
        }
    }

    public void repositionPlayerSlots(int imageHeight) {
        // replace the slots connected to player inventory with new ones moved to the bottom of the
        // (dynamically resizeable) screen window

        int yOff = imageHeight - 80 - slots.get(playerSlotsStart).y;

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                int i = playerSlotsStart + row * 9 + col;
                Slot current = slots.get(i);
                Slot newSlot = new Slot(current.container, col + row * 9 + 9, current.x, current.y + yOff);
                newSlot.index = current.index;
                slots.set(i, newSlot);
            }
        }
        for (int hotbar = 0; hotbar < 9; ++hotbar) {
            int i = playerSlotsStart + 27 + hotbar;
            Slot current = slots.get(i);
            Slot newSlot = new Slot(current.container, hotbar, current.x, current.y + yOff);
            newSlot.index = current.index;
            slots.set(i, newSlot);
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

    static BlockPos getTilePos(FriendlyByteBuf buf) {
        return buf.readBlockPos();
    }
}
