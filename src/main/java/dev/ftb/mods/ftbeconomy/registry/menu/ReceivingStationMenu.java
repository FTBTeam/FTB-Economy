package dev.ftb.mods.ftbeconomy.registry.menu;

import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.ModMenuTypes;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ReceivingStationBlockEntity;
import dev.ftb.mods.ftbeconomy.shop.AbstractShop;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;
import java.util.UUID;

public class ReceivingStationMenu extends AbstractEconomyMenu<ReceivingStationBlockEntity> {
    public ReceivingStationMenu(int id, Inventory inventory, BlockPos pos, Shop shop) {
        super(ModMenuTypes.RECEIVING_STATION.get(), id, inventory, Optional.ofNullable(pos), shop.getOwnerId(), shop.isServerShop());
    }

    public ReceivingStationMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        super(ModMenuTypes.RECEIVING_STATION.get(), id, inventory, buf);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);

        if (player instanceof ServerPlayer sp) {
            getConnectedShop().ifPresent(shop -> {
                if (shop instanceof AbstractShop as) {
                    as.removeObservingPlayer(sp, Shop.StoreType.PAYMENT_RECEIVED);
                }
            });
        }
    }

    @Override
    protected void addSlots(Inventory inventory) {
        addPlayerSlots(inventory, 8, 80);
    }
}
