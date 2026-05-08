package dev.ftb.mods.ftbeconomy.registry.block.neoforge;

import dev.ftb.mods.ftbeconomy.registry.block.entity.neoforge.NeoForgeStockManagerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

@SuppressWarnings("unused")
public class StockManagerBlockImpl {
    public static BlockEntityType.BlockEntitySupplier<NeoForgeStockManagerBlockEntity> blockEntityProvider() {
        return NeoForgeStockManagerBlockEntity::new;
    }
}
