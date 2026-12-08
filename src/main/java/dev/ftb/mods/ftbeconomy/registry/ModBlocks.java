package dev.ftb.mods.ftbeconomy.registry;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.registry.block.ReceivingStationBlock;
import dev.ftb.mods.ftbeconomy.registry.block.ShopBlock;
import dev.ftb.mods.ftbeconomy.registry.block.StockManagerBlock;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FTBEconomyAPI.MOD_ID);

    public static final DeferredBlock<Block> STOCK_MANAGER
            = BLOCKS.registerBlock("stock_manager", StockManagerBlock::new, blockProps());

    public static final DeferredBlock<Block> RECEIVING_STATION
            = BLOCKS.registerBlock("receiving_station", ReceivingStationBlock::new, blockProps());

    public static final DeferredBlock<Block> SHOP
            = BLOCKS.registerBlock("shop", ShopBlock::new, blockProps());

    private static BlockBehaviour.Properties blockProps() {
        return BlockBehaviour.Properties.of().mapColor(DyeColor.GRAY).strength(0.3f);
    }
}
