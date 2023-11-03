package dev.ftb.mods.ftbeconomy.registry.block.entity;

import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import dev.ftb.mods.ftbeconomy.registry.menu.StockManagerMenu;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResourceKey;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public abstract class StockManagerBlockEntity extends AbstractEconomyBlockEntity {
    public StockManagerBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.STOCK_MANAGER.get(), blockPos, blockState);
    }

    protected ItemStack _insertItem(int slot, ItemStack stack, boolean simulate) {
        return getConnectedShop().map(shop -> {
            ItemTradeResourceKey key = new ItemTradeResourceKey(stack);
            ResourceStore stock = shop.getStock();

            int toStore = (int) Math.min(stack.getCount(), stock.maxSlotSize() - stock.getStoredAmount(key));

            if (simulate || stock.adjustStock(key, toStore)) {
                return toStore == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - toStore);
            } else {
                return stack;
            }
        }).orElse(stack);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.ftbeconomy.stock_manager");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return new StockManagerMenu(i, inventory, getBlockPos());
    }
}
