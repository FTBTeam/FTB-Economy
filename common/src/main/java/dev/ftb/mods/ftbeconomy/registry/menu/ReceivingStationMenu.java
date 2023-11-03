package dev.ftb.mods.ftbeconomy.registry.menu;

import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.ModMenuTypes;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ReceivingStationBlockEntity;
import dev.ftb.mods.ftbeconomy.shop.AbstractShop;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

public class ReceivingStationMenu extends AbstractEconomyMenu<ReceivingStationBlockEntity> {
    public ReceivingStationMenu(int id, Inventory inventory, BlockPos pos) {
        super(ModMenuTypes.RECEIVING_STATION.get(), id, inventory, pos);

        addPlayerSlots(inventory, 8, 84);
    }

    public ReceivingStationMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);

        if (player instanceof ServerPlayer sp) {
            blockEntity.getConnectedShop().ifPresent(shop -> {
                if (shop instanceof AbstractShop as) {
                    as.removeObservingPlayer(sp, Shop.StoreType.PAYMENT_RECEIVED);
                }
            });
        }
    }

    public Optional<Shop> getShop() {
        return blockEntity != null ? blockEntity.getConnectedShop() : Optional.empty();
    }
}
