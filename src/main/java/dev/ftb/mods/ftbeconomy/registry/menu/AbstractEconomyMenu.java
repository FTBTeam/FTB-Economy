package dev.ftb.mods.ftbeconomy.registry.menu;

import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import net.minecraft.Util;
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

import java.util.Optional;
import java.util.UUID;

public abstract class AbstractEconomyMenu<T extends AbstractEconomyBlockEntity> extends AbstractContainerMenu {
    protected T blockEntity;
    protected int playerSlotsStart;
    private final UUID shopId;// = Util.NIL_UUID;
    private String shopDisplayName = "";
    private boolean serverShop;

    public AbstractEconomyMenu(MenuType type, int windowId, Inventory invPlayer, FriendlyByteBuf extraData) {
        // see AbstractEconomyBlockEntity#saveExtraData() for corresponding write
        this(type, windowId, invPlayer, extraData.readBlockPos(), extraData.readUUID());

        shopDisplayName = extraData.readUtf(Short.MAX_VALUE);
//        shopId = extraData.readUUID();
        serverShop = extraData.readBoolean();

        addSlots(invPlayer);
    }

//    public AbstractEconomyMenu(MenuType type, int windowId, Inventory invPlayer, UUID shopId) {
//        this(type, windowId, invPlayer, (BlockPos) null);
//
//        this.shopId = shopId;
//
//        addSlots(invPlayer);
//    }

    protected AbstractEconomyMenu(@Nullable MenuType<?> menuType, int id, Inventory inventory, BlockPos pos, UUID shopId) {
        super(menuType, id);

        this.shopId = shopId;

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

        addSlots(inventory);
    }

    public Optional<Shop> getConnectedShop() {
        return Optional.ofNullable(blockEntity).flatMap(AbstractEconomyBlockEntity::getConnectedShop);
    }

    protected abstract void addSlots(Inventory inventory);

    public String getShopDisplayName() {
        return shopDisplayName;
    }

    public UUID getShopId() {
        return shopId;
    }

    public boolean isServerShop() {
        return serverShop;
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

    public T getBlockEntity() {
        return blockEntity;
    }

    public BlockPos getBlockEntityPos() {
        return getBlockEntity() == null ? null : getBlockEntity().getBlockPos();
    }
}
