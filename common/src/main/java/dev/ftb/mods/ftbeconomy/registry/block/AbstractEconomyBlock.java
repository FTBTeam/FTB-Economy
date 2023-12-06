package dev.ftb.mods.ftbeconomy.registry.block;

import dev.architectury.registry.menu.MenuRegistry;
import dev.ftb.mods.ftbeconomy.registry.block.entity.AbstractEconomyBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractEconomyBlock extends Block implements EntityBlock {
    public AbstractEconomyBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> blockEntityType) {
        return (level1, blockPos, state, be) -> {
            if (be instanceof AbstractEconomyBlockEntity abe) {
                if (level1.isClientSide()) {
                    abe.clientTick();
                } else {
                    abe.serverTick();
                }
            }
        };
    }

    @Override
    public InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(blockPos) instanceof AbstractEconomyBlockEntity be) {
            be.onOpenGuiServerSide(serverPlayer);
            MenuRegistry.openExtendedMenu(serverPlayer, be);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
