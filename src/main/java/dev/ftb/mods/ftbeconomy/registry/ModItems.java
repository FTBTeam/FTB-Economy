package dev.ftb.mods.ftbeconomy.registry;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister.Items ITEMS
            = DeferredRegister.createItems(FTBEconomyAPI.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS
            = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FTBEconomy.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_TAB
            = CREATIVE_MODE_TABS.register("default", () -> CreativeModeTab.builder()
            .title(Component.translatable("ftbeconomy.itemGroup.tab"))
            .icon(() -> new ItemStack(ModBlocks.STOCK_MANAGER.get()))
            .displayItems((parameters, output) -> {
                for (DeferredHolder<Item, ? extends Item> entry : ModItems.ITEMS.getEntries()) {
                    output.accept(new ItemStack(entry.get()));
                }
            }).build());

    private static DeferredItem<BlockItem> blockItem(String id, Supplier<Block> b) {
        return ITEMS.register(id, () -> new BlockItem(b.get(), defaultProps()));
    }

    private static DeferredItem<BlockItem> blockItemFor(String id, Supplier<BlockItem> bi) {
        return ITEMS.register(id, bi);
    }

    public static final DeferredItem<BlockItem> STOCK_MANAGER = blockItem("stock_manager", ModBlocks.STOCK_MANAGER);
    public static final DeferredItem<BlockItem> RECEIVING_STATION = blockItem("receiving_station", ModBlocks.RECEIVING_STATION);
    public static final DeferredItem<BlockItem> SHOP = blockItem("shop", ModBlocks.SHOP);

    public static Item.Properties defaultProps() {
        return new Item.Properties();
    }
}
