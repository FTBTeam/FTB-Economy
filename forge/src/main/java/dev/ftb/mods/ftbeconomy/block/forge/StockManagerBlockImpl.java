package dev.ftb.mods.ftbeconomy.block.forge;

import dev.ftb.mods.ftbeconomy.block.entity.forge.ForgeStockManagerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

@SuppressWarnings("unused")
public class StockManagerBlockImpl {
    public static BlockEntityType.BlockEntitySupplier<ForgeStockManagerBlockEntity> blockEntityProvider() {
        return ForgeStockManagerBlockEntity::new;
    }
}
