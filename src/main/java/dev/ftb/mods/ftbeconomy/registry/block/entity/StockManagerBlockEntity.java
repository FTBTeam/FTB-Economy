package dev.ftb.mods.ftbeconomy.registry.block.entity;

import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.net.SyncResourcesMessage;
import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import dev.ftb.mods.ftbeconomy.registry.menu.StockManagerMenu;
import dev.ftb.mods.ftbeconomy.resource.keys.FluidTradeResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResourceKey;
import dev.ftb.mods.ftbeconomy.util.ExtractionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StockManagerBlockEntity extends AbstractEconomyBlockEntity {
    public final SimpleContainer insertingItemContainer;
    public final SimpleContainer insertingFluidContainer;
    public final SimpleContainer insertingEnergyContainer;

    private final StockItemHandler stockItemHandler = new StockItemHandler();

    public StockManagerBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.STOCK_MANAGER.get(), blockPos, blockState);

        insertingItemContainer = new SimpleContainer(1);
        insertingFluidContainer = new SimpleContainer(1);
        insertingEnergyContainer = new SimpleContainer(1);

        insertingItemContainer.addListener(this);
        insertingFluidContainer.addListener(this);
        insertingEnergyContainer.addListener(this);
    }

    @Override
    public void containerChanged(Container container) {
        if (level != null && !level.isClientSide) {
            setChanged();
        }
    }

    public IItemHandler getStockItemHandler() {
        return stockItemHandler;
    }

    protected ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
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

    @Override
    public void serverTick() {
        getConnectedShop().ifPresent(shop -> {
            ItemStack stack0 = insertingItemContainer.getItem(0);
            if (!stack0.isEmpty()) {
                ItemTradeResourceKey key = new ItemTradeResourceKey(stack0);
                if (shop.getStock().adjustStock(key, stack0.getCount())) {
                    insertingItemContainer.setItem(0, ItemStack.EMPTY);
                    setChanged();
                }
            }
            
            ItemStack stack1 = insertingFluidContainer.getItem(0);
            if (!stack1.isEmpty()) {
                ExtractionUtil.FluidExtraction result = ExtractionUtil.extractFluid(stack1, 1000);
                //noinspection UnreachableCode
                if (!result.fluidStack().isEmpty()) {
                    FluidTradeResourceKey key = new FluidTradeResourceKey(result.fluidStack());
                    if (shop.getStock().adjustStock(key, result.fluidStack().getAmount())) {
                        insertingFluidContainer.setItem(0, result.updatedItemStack());
                        setChanged();
                    }
                }
            }
        });
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);

        writeStack(provider, tag, "insert_item", insertingItemContainer.getItem(0));
        writeStack(provider, tag, "insert_fluid", insertingFluidContainer.getItem(0));
        writeStack(provider, tag, "insert_energy", insertingEnergyContainer.getItem(0));
    }

    @Override
    public void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.loadAdditional(compoundTag, provider);

        insertingItemContainer.setItem(0, readStack(provider, compoundTag, "insert_item"));
        insertingFluidContainer.setItem(0, readStack(provider, compoundTag, "insert_fluid"));
        insertingEnergyContainer.setItem(0, readStack(provider, compoundTag, "insert_energy"));
    }

    @Override
    public void onOpenGuiServerSide(ServerPlayer serverPlayer) {
        getConnectedShop().ifPresent(shop -> {
            SyncResourcesMessage.sync(serverPlayer, shop.getStock(), List.of());
            shop.addObservingPlayer(serverPlayer, Shop.StoreType.STOCK);
        });
    }

    private static void writeStack(HolderLookup.Provider provider, CompoundTag tag, String key, ItemStack stack) {
        if (!stack.isEmpty()) {
            tag.put(key, stack.save(provider));
        }
    }

    @NotNull
    private static ItemStack readStack(HolderLookup.Provider provider, CompoundTag compoundTag, String key) {
        return compoundTag.contains(key) ?
                ItemStack.parseOptional(provider, compoundTag.getCompound(key)) :
                ItemStack.EMPTY;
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
            return StockManagerBlockEntity.this.insertItem(slot, stack, simulate);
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
