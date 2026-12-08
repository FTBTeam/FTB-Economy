package dev.ftb.mods.ftbeconomy.datagen;

import dev.ftb.mods.ftbeconomy.registry.ModBlocks;
import dev.ftb.mods.ftbeconomy.registry.block.ShopBlock;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class ModLootTableProvider extends LootTableProvider {
    public ModLootTableProvider(DataGenerator dataGeneratorIn, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(dataGeneratorIn.getPackOutput(), Set.of(), List.of(
                new LootTableProvider.SubProviderEntry(BlockLoot::new, LootContextParamSets.BLOCK)
        ), lookupProvider);
    }

    private static class BlockLoot extends BlockLootSubProvider {
        protected BlockLoot(HolderLookup.Provider lookupProvider) {
            super(Set.of(), FeatureFlags.DEFAULT_FLAGS, lookupProvider);
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return List.of(
                    ModBlocks.STOCK_MANAGER.get(),
                    ModBlocks.RECEIVING_STATION.get(),
                    ModBlocks.SHOP.get()
            );
        }

        @Override
        protected void generate() {
            ModBlocks.BLOCKS.getEntries().forEach(blockSupplier -> {
                Block block = blockSupplier.get();

                if (block instanceof EntityBlock) {
                    var itemBuilder = LootItem.lootTableItem(block);
                    if (block instanceof ShopBlock) {
                        itemBuilder.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(ShopBlock.HALF, DoubleBlockHalf.LOWER)));
                    }
                    LootPool.Builder builder = LootPool.lootPool()
                            .when(ExplosionCondition.survivesExplosion())
                            .setRolls(ConstantValue.exactly(1))
                            .add(itemBuilder);
                    add(block, LootTable.lootTable().withPool(builder));
                }
            });
        }
    }
}
