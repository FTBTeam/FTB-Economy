package dev.ftb.mods.ftbeconomy.registry.menu;

import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.ModMenuTypes;
import dev.ftb.mods.ftbeconomy.registry.block.entity.StockManagerBlockEntity;
import dev.ftb.mods.ftbeconomy.shop.AbstractShop;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

public class StockManagerMenu extends AbstractEconomyMenu<StockManagerBlockEntity> {
    public StockManagerMenu(int id, Inventory inventory, BlockPos pos) {
        super(ModMenuTypes.STOCK_MANAGER.get(), id, inventory, pos);

        addPlayerSlots(inventory, 8, 84);
    }

    public StockManagerMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);

        if (player instanceof ServerPlayer sp) {
            blockEntity.getConnectedShop().ifPresent(shop -> {
                if (shop instanceof AbstractShop as) {
                    as.removeObservingPlayer(sp, Shop.StoreType.STOCK);
                }
            });
        }
    }

    public Optional<Shop> getShop() {
        return blockEntity != null ? blockEntity.getConnectedShop() : Optional.empty();
    }
}
