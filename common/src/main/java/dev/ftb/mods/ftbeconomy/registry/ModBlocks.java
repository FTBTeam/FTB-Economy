package dev.ftb.mods.ftbeconomy.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.registry.block.ReceivingStationBlock;
import dev.ftb.mods.ftbeconomy.registry.block.ShopBlock;
import dev.ftb.mods.ftbeconomy.registry.block.StockManagerBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(FTBEconomyAPI.MOD_ID, Registries.BLOCK);

    public static final RegistrySupplier<Block> STOCK_MANAGER = BLOCKS.register("stock_manager", StockManagerBlock::new);
    public static final RegistrySupplier<Block> RECEIVING_STATION = BLOCKS.register("receiving_station", ReceivingStationBlock::new);
    public static final RegistrySupplier<Block> SHOP = BLOCKS.register("shop", ShopBlock::new);
}
