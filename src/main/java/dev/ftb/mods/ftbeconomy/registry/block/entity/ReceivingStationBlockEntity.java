package dev.ftb.mods.ftbeconomy.registry.block.entity;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResources;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.net.SyncResourcesMessage;
import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu.Source;
import dev.ftb.mods.ftbeconomy.registry.menu.ReceivingStationMenu;
import dev.ftb.mods.ftbeconomy.resource.keys.FluidTradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public class ReceivingStationBlockEntity extends AbstractEconomyBlockEntity {
    private final StockItemHandler stockItemHandler = new StockItemHandler();
    private final StockFluidHandler stockFluidHandler = new StockFluidHandler();
    private final StockEnergyHandler stockEnergyHandler = new StockEnergyHandler();

    public ReceivingStationBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.RECEIVING_STATION.get(), blockPos, blockState);
    }

    @Override
    public void containerChanged(Container container) {
        setChanged();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.ftbeconomy.receiving_station");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return getConnectedShop().map(shop -> new ReceivingStationMenu(i, inventory, Source.blockEntity(getBlockPos()), shop)).orElse(null);
    }

    @Override
    public void onOpenGuiServerSide(ServerPlayer serverPlayer) {
        getConnectedShop().ifPresent(shop -> {
            SyncResourcesMessage.sync(serverPlayer, shop.getPaymentReceivedStore());
            shop.addObservingPlayer(serverPlayer, Shop.StoreType.PAYMENT_RECEIVED);
        });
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

    protected ItemStack _extractItem(int amount, boolean simulate) {
        return getConnectedShop().map(shop -> {
            ResourceStore store = shop.getPaymentReceivedStore();
            if (store.usedSlots() > 0) {
                var key = findTradeResource(store, ItemTradeResource.class, t -> true);
                if (key != null) {
                    int toTake = (int) Math.min(amount, store.getStoredAmount(key));
                    ItemStack stack = key.getStack(toTake);
                    if (simulate || store.adjustStock(key, -stack.getCount())) {
                        return stack;
                    }
                }
            }
            return ItemStack.EMPTY;
        }).orElse(ItemStack.EMPTY);
    }

    protected FluidStack _extractFluid(Fluid fluid, int amount, boolean simulate) {
        return getConnectedShop().map(shop -> {
            ResourceStore store = shop.getPaymentReceivedStore();
            if (store.usedSlots() > 0) {
                var key = findTradeResource(store, FluidTradeResource.class, t -> fluid == Fluids.EMPTY || t.getFluidStack().is(fluid));
                if (key != null) {
                    int toTake = (int) Math.min(amount, store.getStoredAmount(key));
                    FluidStack stack = key.getFluidStack(toTake);
                    if (simulate || store.adjustStock(key, -toTake)) {
                        return stack;
                    }
                }
            }
            return FluidStack.EMPTY;
        }).orElse(FluidStack.EMPTY);
    }

    private int _extractEnergy(int toExtract, boolean simulate) {
        return getConnectedShop().map(shop -> {
            ResourceStore store = shop.getPaymentReceivedStore();
            if (store.usedSlots() > 0) {
                var key = TradeResources.forgeEnergy();
                int toTake = (int) Math.min(toExtract, store.getStoredAmount(key));
                if (simulate || store.adjustStock(key, -toTake)) {
                    return toTake;
                }
            }
            return 0;
        }).orElse(0);
    }

    static <T extends TradeResource> T findTradeResource(ResourceStore store, Class<T> cls, Predicate<T> predicate) {
        return store.getAllStored().keySet().stream()
                .filter(k -> cls.isAssignableFrom(k.getClass()))
                .findFirst()
                .map(cls::cast)
                .filter(predicate)
                .orElse(null);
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
            return _extractItem(amount, simulate);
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
            return 0;  // no inserting
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return _extractFluid(resource.getFluid(), resource.getAmount(), action.simulate());
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return _extractFluid(Fluids.EMPTY, maxDrain, action.simulate());
        }
    }

    private class StockEnergyHandler implements IEnergyStorage {
        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            return 0;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            // TODO make FE/t configurable
            return ReceivingStationBlockEntity.this._extractEnergy(toExtract, simulate);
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
            return true;
        }

        @Override
        public boolean canReceive() {
            return false;
        }
    }

}
