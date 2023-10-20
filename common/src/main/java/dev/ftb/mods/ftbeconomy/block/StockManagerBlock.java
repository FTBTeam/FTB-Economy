package dev.ftb.mods.ftbeconomy.block;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.ftb.mods.ftbeconomy.block.entity.StockManagerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.jetbrains.annotations.Nullable;

import static net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;

public class StockManagerBlock extends BaseEntityBlock {
    public StockManagerBlock() {
        super(Properties.of().mapColor(DyeColor.GRAY).strength(0.3f));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);

        builder.add(FACING);
    }

    @ExpectPlatform
    public static BlockEntityType.BlockEntitySupplier<StockManagerBlockEntity> blockEntityProvider() {
        throw new AssertionError();
    }
}
