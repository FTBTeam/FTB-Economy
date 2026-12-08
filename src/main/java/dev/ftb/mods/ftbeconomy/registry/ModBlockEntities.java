package dev.ftb.mods.ftbeconomy.registry;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ReceivingStationBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ShopBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.block.entity.StockManagerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES
            = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FTBEconomyAPI.MOD_ID);

    public static final Supplier<BlockEntityType<StockManagerBlockEntity>> STOCK_MANAGER
            = register("stock_manager", StockManagerBlockEntity::new, ModBlocks.STOCK_MANAGER);
    public static final Supplier<BlockEntityType<ReceivingStationBlockEntity>> RECEIVING_STATION
            = register("receiving_station", ReceivingStationBlockEntity::new, ModBlocks.RECEIVING_STATION);
    public static final Supplier<BlockEntityType<ShopBlockEntity>> SHOP
            = register("shop", ShopBlockEntity::new, ModBlocks.SHOP);

    public static <T extends BlockEntity> Supplier<BlockEntityType<T>> register(String id, BlockEntityType.BlockEntitySupplier<T> factory, Collection<Supplier<Block>> blocks) {
        return BLOCK_ENTITIES.register(id, () -> BlockEntityType.Builder.of(factory, blocks.stream().map(Supplier::get).toArray(Block[]::new)).build(null));
    }

    public static <T extends BlockEntity> Supplier<BlockEntityType<T>> register(String id, BlockEntityType.BlockEntitySupplier<T> factory, Supplier<Block> block) {
        return BLOCK_ENTITIES.register(id, () -> BlockEntityType.Builder.of(factory, block.get()).build(null));
    }
}
