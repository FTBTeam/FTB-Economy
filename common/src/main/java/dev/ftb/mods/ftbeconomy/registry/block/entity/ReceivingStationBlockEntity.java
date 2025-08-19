package dev.ftb.mods.ftbeconomy.registry.block.entity;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.net.SyncResourcesMessage;
import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import dev.ftb.mods.ftbeconomy.registry.menu.ReceivingStationMenu;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResourceKey;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class ReceivingStationBlockEntity extends AbstractEconomyBlockEntity {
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
        return new ReceivingStationMenu(i, inventory, getBlockPos());
    }

    @Override
    public void onOpenGuiServerSide(ServerPlayer serverPlayer) {
        getConnectedShop().ifPresent(shop -> {
            new SyncResourcesMessage(shop.getPaymentReceivedStore(), List.of()).sendTo(serverPlayer);
            shop.addObservingPlayer(serverPlayer, Shop.StoreType.PAYMENT_RECEIVED);
        });
    }

    protected ItemStack _extractItem(int slot, int amount, boolean simulate) {
        return getConnectedShop().map(shop -> {
            ResourceStore store = shop.getPaymentReceivedStore();
            if (store.usedSlots() > 0) {
                TradeResourceKey<?> key = store.getAllStored().keySet().stream()
                        .filter(k -> k instanceof ItemTradeResourceKey)
                        .findFirst()
                        .orElse(null);
                if (key != null) {
                    int toTake = (int) Math.min(amount, store.getStoredAmount(key));
                    ItemStack stack = ((ItemTradeResourceKey) key).getStack(toTake);
                    if (simulate || store.adjustStock(key, -toTake)) {
                        return stack;
                    }
                }
            }
            return ItemStack.EMPTY;
        }).orElse(ItemStack.EMPTY);
    }
}
