package dev.ftb.mods.ftbeconomy.registry.block.entity;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResources;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.net.SyncResourcesMessage;
import dev.ftb.mods.ftbeconomy.net.SyncRestockRulesMessage;
import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu.Source;
import dev.ftb.mods.ftbeconomy.registry.menu.StockManagerMenu;
import dev.ftb.mods.ftbeconomy.resource.keys.FluidTradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResource;
import dev.ftb.mods.ftbeconomy.shop.ServerShopImpl;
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
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StockManagerBlockEntity extends AbstractEconomyBlockEntity {
    public final SimpleContainer insertingItemContainer;
    public final SimpleContainer insertingFluidContainer;
    public final SimpleContainer insertingEnergyContainer;

    private final StockItemHandler stockItemHandler = new StockItemHandler();
    private final StockFluidHandler stockFluidHandler = new StockFluidHandler();
    private final StockEnergyHandler stockEnergyHandler = new StockEnergyHandler();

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

    public IFluidHandler getStockFluidHandler() {
        return stockFluidHandler;
    }

    public IEnergyStorage getStockEnergyHandler() {
        return stockEnergyHandler;
    }

    protected ItemStack insertItem(ItemStack stack, boolean simulate) {
        return getConnectedShop().map(shop -> {
            ItemTradeResource resource = new ItemTradeResource(stack);
            ResourceStore stock = shop.getStock();

            int toStore = (int) Math.min(stack.getCount(), stock.maxSlotSize() - stock.getStoredAmount(resource));

            return simulate || stock.adjustStock(resource, toStore) ?
                    toStore == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - toStore) :
                    stack;
        }).orElse(stack);
    }

    protected int insertFluid(FluidStack stack, boolean simulate) {
        return getConnectedShop().map(shop -> {
            FluidTradeResource resource = new FluidTradeResource(stack);
            ResourceStore stock = shop.getStock();

            int toInsert = (int) Math.min(stack.getAmount(), stock.maxSlotSize() - stock.getStoredAmount(resource));

            return simulate || stock.adjustStock(resource, toInsert) ? toInsert : 0;
        }).orElse(0);
    }


    private int insertEnergy(int toReceive, boolean simulate) {
        return getConnectedShop().map(shop -> {
            ResourceStore stock = shop.getStock();

            TradeResource energy = TradeResources.forgeEnergy();
            int toInsert = (int) Math.min(toReceive, stock.maxSlotSize() - stock.getStoredAmount(energy));

            return simulate || stock.adjustStock(energy, toInsert) ? toInsert : 0;
        }).orElse(0);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.ftbeconomy.stock_manager");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return getConnectedShop().map(shop -> new StockManagerMenu(i, inventory, Source.blockEntity(getBlockPos()), shop)).orElse(null);
    }

    @Override
    public void serverTick() {
        getConnectedShop().ifPresent(shop -> {
            ItemStack stack0 = insertingItemContainer.getItem(0);
            if (!stack0.isEmpty()) {
                ItemTradeResource key = new ItemTradeResource(stack0);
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
                    FluidTradeResource key = new FluidTradeResource(result.fluidStack());
                    if (shop.getStock().adjustStock(key, result.fluidStack().getAmount())) {
                        insertingFluidContainer.setItem(0, result.updatedItemStack());
                        setChanged();
                    }
                }
            }

            ItemStack stack2 = insertingEnergyContainer.getItem(0);
            if (!stack2.isEmpty()) {
                var result = ExtractionUtil.extractEnergy(stack2.copy(), 1000);
                if (result.extracted() > 0 && shop.getStock().adjustStock(TradeResources.forgeEnergy(), result.extracted())) {
                    insertingEnergyContainer.setItem(0, result.updatedItemStack());
                    setChanged();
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
            SyncResourcesMessage.sync(serverPlayer, shop.getStock());
            if (shop instanceof ServerShopImpl serverShop && FTBEconomyAPI.playerHasShopAdminRights(serverPlayer)) {
                PacketDistributor.sendToPlayer(serverPlayer, new SyncRestockRulesMessage(serverShop.getRestockRules()));
            }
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
            return StockManagerBlockEntity.this.insertItem(stack, simulate);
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
        }
    }

    private class StockFluidHandler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return true;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return insertFluid(resource, action.simulate());
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }

    private class StockEnergyHandler implements IEnergyStorage {
        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            // TODO make FE/t configurable
            return insertEnergy(Math.min(toReceive, TradeResources.forgeEnergy().naturalStackSize()), simulate);
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            return 0;
        }

        @Override
        public int getMaxEnergyStored() {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            return true;
        }
    }
}
