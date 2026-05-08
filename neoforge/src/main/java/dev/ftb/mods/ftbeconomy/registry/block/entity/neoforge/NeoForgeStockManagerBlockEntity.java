package dev.ftb.mods.ftbeconomy.registry.block.entity.neoforge;

import dev.ftb.mods.ftbeconomy.registry.block.entity.StockManagerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

public class NeoForgeStockManagerBlockEntity extends StockManagerBlockEntity {
    private final StockItemHandler stockItemHandler = new StockItemHandler();

    public NeoForgeStockManagerBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(blockPos, blockState);
    }

    public IItemHandler getStockItemHandler() {
        return stockItemHandler;
    }

    private class StockItemHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return _insertItem(slot, stack, simulate);
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;  // no extracting
        }

        @Override
        public int getSlotLimit(int i) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return true;
//            return getConnectedShop().map(shop -> !shop.getTradesOffering(new ItemTradeResourceKey(stack)).isEmpty()).orElse(false);
        }
    }
}
