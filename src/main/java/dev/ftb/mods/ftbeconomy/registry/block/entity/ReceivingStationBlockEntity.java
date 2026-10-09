package dev.ftb.mods.ftbeconomy.registry.block.entity;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.net.SyncResourcesMessage;
import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import dev.ftb.mods.ftbeconomy.registry.menu.ReceivingStationMenu;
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
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ReceivingStationBlockEntity extends AbstractEconomyBlockEntity {
    private final StockItemHandler stockItemHandler = new StockItemHandler();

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
        return new ReceivingStationMenu(i, inventory, getBlockPos(), shopIdOrNil());
    }

    @Override
    public void onOpenGuiServerSide(ServerPlayer serverPlayer) {
        getConnectedShop().ifPresent(shop -> {
            SyncResourcesMessage.sync(serverPlayer, shop.getPaymentReceivedStore(), List.of());
            shop.addObservingPlayer(serverPlayer, Shop.StoreType.PAYMENT_RECEIVED);
        });
    }

    public IItemHandler getStockItemHandler() {
        return stockItemHandler;
    }

    protected ItemStack _extractItem(int slot, int amount, boolean simulate) {
        return getConnectedShop().map(shop -> {
            ResourceStore store = shop.getPaymentReceivedStore();
            if (store.usedSlots() > 0) {
                TradeResource key = store.getAllStored().keySet().stream()
                        .filter(k -> k instanceof ItemTradeResource)
                        .findFirst()
                        .orElse(null);
                if (key != null) {
                    int toTake = (int) Math.min(amount, store.getStoredAmount(key));
                    ItemStack stack = ((ItemTradeResource) key).getStack(toTake);
                    if (simulate || store.adjustStock(key, -toTake)) {
                        return stack;
                    }
                }
            }
            return ItemStack.EMPTY;
        }).orElse(ItemStack.EMPTY);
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
