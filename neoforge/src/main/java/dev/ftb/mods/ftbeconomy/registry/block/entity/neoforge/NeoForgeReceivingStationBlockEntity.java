package dev.ftb.mods.ftbeconomy.registry.block.entity.neoforge;

import dev.ftb.mods.ftbeconomy.registry.block.entity.ReceivingStationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

public class NeoForgeReceivingStationBlockEntity extends ReceivingStationBlockEntity {
    private final StockItemHandler stockItemHandler = new StockItemHandler();

    public NeoForgeReceivingStationBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(blockPos, blockState);
    }

//    @NotNull
//    @Override
//    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
//        if (cap == ForgeCapabilities.ITEM_HANDLER) {
//            return itemCap.cast();
//        }
//        return super.getCapability(cap, side);
//    }
//
//    @Override
//    public void invalidateCaps() {
//        super.invalidateCaps();
//
//        itemCap.invalidate();
//    }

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
            return stack; // no inserting
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return _extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int i) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return true;
        }
    }
}
