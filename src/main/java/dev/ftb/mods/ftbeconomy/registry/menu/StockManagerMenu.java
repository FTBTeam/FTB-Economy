package dev.ftb.mods.ftbeconomy.registry.menu;

import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.ModMenuTypes;
import dev.ftb.mods.ftbeconomy.registry.block.entity.StockManagerBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.PositionableSlot.Anchor;
import dev.ftb.mods.ftbeconomy.shop.AbstractShop;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class StockManagerMenu extends AbstractEconomyMenu<StockManagerBlockEntity> {
    public StockManagerMenu(int id, Inventory inventory, Source source, Shop shop) {
        super(ModMenuTypes.STOCK_MANAGER.get(), id, inventory, source, shop.getOwnerId(), shop.isServerShop());
    }

    public StockManagerMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        super(ModMenuTypes.STOCK_MANAGER.get(), id, inventory, buf);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);

        if (player instanceof ServerPlayer sp) {
            getConnectedShop().ifPresent(shop -> {
                if (shop instanceof AbstractShop as) {
                    as.removeObservingPlayer(sp, Shop.StoreType.STOCK);
                }
            });
        }
    }

    public Optional<Shop> getShop() {
        return blockEntity != null ? blockEntity.getConnectedShop() : Optional.empty();
    }

    @Override
    protected void addSlots(Inventory inventory) {
        addSlot(new PositionableSlot.Basic(blockEntity.insertingItemContainer, 0, 108, 80, Anchor.BOTTOM_RIGHT));
        addSlot(new FluidContainerSlot(blockEntity.insertingFluidContainer, 0, 72, 80, Anchor.BOTTOM_RIGHT));
        addSlot(new EnergyContainerSlot(blockEntity.insertingEnergyContainer, 0, 36, 80, Anchor.BOTTOM_RIGHT));

        // important this is called *after* the above slots are added (player slots should come last)
        super.addSlots(inventory);
    }

    private static class FluidContainerSlot extends PositionableSlot.Basic {
        public FluidContainerSlot(Container container, int slot, int xOff, int yOff, Anchor anchor) {
            super(container, slot, xOff, yOff, anchor);
        }

        @Override
        public boolean mayPlace(ItemStack itemStack) {
            return MiscUtil.isFluidContainerItem(itemStack);
        }
    }

    private static class EnergyContainerSlot extends PositionableSlot.Basic {
        public EnergyContainerSlot(Container container, int slot, int xOff, int yOff, Anchor anchor) {
            super(container, slot, xOff, yOff, anchor);
        }

        @Override
        public boolean mayPlace(ItemStack itemStack) {
            return MiscUtil.isEnergyContainerItem(itemStack);
        }
    }
}
