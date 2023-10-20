package dev.ftb.mods.ftbeconomy.block.entity;

import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class StockManagerBlockEntity extends BlockEntity {
    public StockManagerBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.STOCK_MANAGER.get(), blockPos, blockState);
    }

}
