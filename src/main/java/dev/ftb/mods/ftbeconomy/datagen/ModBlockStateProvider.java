package dev.ftb.mods.ftbeconomy.datagen;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.VariantBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class ModBlockStateProvider extends BlockStateProvider {
    private static final Direction[] HORIZONTALS = new Direction[] {
            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
    };

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, FTBEconomyAPI.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        registerOrientableBlock(ModBlocks.STOCK_MANAGER);
        registerOrientableBlock(ModBlocks.RECEIVING_STATION);
        registerOrientableBlock(ModBlocks.SHOP);
    }

    private void registerOrientableBlock(DeferredBlock<Block> block) {
        String name = block.getId().getPath();

        ModelFile model = models().withExistingParent(name, "block/orientable")
                .texture("front", modid("block/%s_front", name))
                .texture("side", modid("block/%s_side", name))
                .texture("top", modid("block/%s_top", name));

        VariantBlockStateBuilder.PartialBlockstate builder = getVariantBuilder(block.get()).partialState();
        for (Direction d : HORIZONTALS) {
            builder.with(HorizontalDirectionalBlock.FACING, d)
                    .setModels(new ConfiguredModel(model, 0, getYRotation(d), false));
        }

        simpleBlockItem(block.get(), model);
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
