package dev.ftb.mods.ftbeconomy.forge.datagen;

import dev.architectury.registry.registries.Registrar;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraftforge.client.model.generators.*;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {
    private static final Direction[] HORIZONTALS = new Direction[] {
            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
    };

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, FTBEconomyAPI.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        registerOrientableBlock(ModBlocks.STOCK_MANAGER.get(), ModBlocks.BLOCKS.getRegistrar());
        registerOrientableBlock(ModBlocks.RECEIVING_STATION.get(), ModBlocks.BLOCKS.getRegistrar());
        registerOrientableBlock(ModBlocks.SHOP.get(), ModBlocks.BLOCKS.getRegistrar());
    }

    private void registerOrientableBlock(Block block, Registrar<Block> registrar) {
        String name = registrar.getId(block).getPath();

        ModelFile model = models().withExistingParent(name, "block/orientable")
                .texture("front", modid("block/%s_front", name))
                .texture("side", modid("block/%s_side", name))
                .texture("top", modid("block/%s_top", name));

        VariantBlockStateBuilder.PartialBlockstate builder = getVariantBuilder(block).partialState();
        for (Direction d : HORIZONTALS) {
            builder.with(HorizontalDirectionalBlock.FACING, d)
                    .setModels(new ConfiguredModel(model, 0, getYRotation(d), false));
        }

        simpleBlockItem(block, model);
    }

    private int getYRotation(Direction dir) {
        return switch (dir) {
            case NORTH -> 0;
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> throw new IllegalArgumentException("invalid dir");
        };
    }

    private String dirToFace(Direction dir) {
        return switch (dir) {
            case NORTH -> "#front";
            case UP, DOWN -> "#top";
            default -> "#side";
        };
    }

    static String modid(String s, Object... args) {
        return FTBEconomyAPI.MOD_ID + ":" + String.format(s, args);
    }
}
