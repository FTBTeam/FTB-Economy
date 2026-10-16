package dev.ftb.mods.ftbeconomy.registry.menu;

import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.registry.ModMenuTypes;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ShopBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

import java.util.Optional;
import java.util.UUID;

public class ShopMenu extends AbstractEconomyMenu<ShopBlockEntity> {
    public ShopMenu(int id, Inventory inventory, BlockPos pos, Shop shop) {
        super(ModMenuTypes.SHOP.get(), id, inventory, Optional.ofNullable(pos), shop.getOwnerId(), shop.isServerShop());
    }

    public ShopMenu(int windowId, Inventory invPlayer, RegistryFriendlyByteBuf extraData) {
        super(ModMenuTypes.SHOP.get(), windowId, invPlayer, extraData);
    }

    @Override
    protected void addSlots(Inventory inventory) {
        // no slots to add
    }
}
