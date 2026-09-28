package dev.ftb.mods.ftbeconomy.registry.menu;

import dev.ftb.mods.ftbeconomy.registry.ModMenuTypes;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ShopBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

public class ShopMenu extends AbstractEconomyMenu<ShopBlockEntity> {
    public ShopMenu(int id, Inventory inventory, BlockPos pos) {
        super(ModMenuTypes.SHOP.get(), id, inventory, pos);
    }

    public ShopMenu(int windowId, Inventory invPlayer, FriendlyByteBuf extraData) {
        super(ModMenuTypes.SHOP.get(), windowId, invPlayer, extraData);
    }

    @Override
    protected void addSlots(Inventory inventory) {
        // no slots to add
    }
}
