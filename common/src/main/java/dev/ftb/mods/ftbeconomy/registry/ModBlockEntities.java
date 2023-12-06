package dev.ftb.mods.ftbeconomy.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.registry.block.ReceivingStationBlock;
import dev.ftb.mods.ftbeconomy.registry.block.StockManagerBlock;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ReceivingStationBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ShopBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.block.entity.StockManagerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Collection;
import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES
            = DeferredRegister.create(FTBEconomyAPI.MOD_ID, Registries.BLOCK_ENTITY_TYPE);

    public static <T extends BlockEntity> RegistrySupplier<BlockEntityType<T>> register(String id, BlockEntityType.BlockEntitySupplier<T> factory, Collection<RegistrySupplier<Block>> blocks) {
        return BLOCK_ENTITIES.register(id, () -> BlockEntityType.Builder.of(factory, blocks.stream().map(Supplier::get).toArray(Block[]::new)).build(null));
    }

    public static <T extends BlockEntity> RegistrySupplier<BlockEntityType<T>> register(String id, BlockEntityType.BlockEntitySupplier<T> factory, Supplier<Block> block) {
        return BLOCK_ENTITIES.register(id, () -> BlockEntityType.Builder.of(factory, block.get()).build(null));
    }

    public static final RegistrySupplier<BlockEntityType<StockManagerBlockEntity>> STOCK_MANAGER
            = register("stock_manager", StockManagerBlock.blockEntityProvider(), ModBlocks.STOCK_MANAGER);
    public static final RegistrySupplier<BlockEntityType<ReceivingStationBlockEntity>> RECEIVING_STATION
            = register("receiving_station", ReceivingStationBlock.blockEntityProvider(), ModBlocks.RECEIVING_STATION);
    public static final RegistrySupplier<BlockEntityType<ShopBlockEntity>> SHOP
            = register("shop", ShopBlockEntity::new, ModBlocks.SHOP);
}
