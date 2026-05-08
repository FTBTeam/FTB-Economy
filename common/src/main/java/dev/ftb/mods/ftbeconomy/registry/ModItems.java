package dev.ftb.mods.ftbeconomy.registry;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrarManager;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(FTBEconomyAPI.MOD_ID, Registries.ITEM);

    public static final RegistrySupplier<CreativeModeTab> CREATIVE_TAB = RegistrarManager.get(FTBEconomyAPI.MOD_ID)
            .get(Registries.CREATIVE_MODE_TAB)
            .register(ResourceLocation.fromNamespaceAndPath(FTBEconomyAPI.MOD_ID, "default"), ModItems::buildDefaultTab);

    private static RegistrySupplier<Item> blockItem(String id, Supplier<Block> b) {
        return ITEMS.register(id, () -> new BlockItem(b.get(), defaultProps()));
    }

    private static RegistrySupplier<Item> blockItemFor(String id, Supplier<BlockItem> bi) {
        return ITEMS.register(id, bi);
    }

    public static final RegistrySupplier<Item> STOCK_MANAGER = blockItem("stock_manager", ModBlocks.STOCK_MANAGER);
    public static final RegistrySupplier<Item> RECEIVING_STATION = blockItem("receiving_station", ModBlocks.RECEIVING_STATION);
    public static final RegistrySupplier<Item> SHOP = blockItem("shop", ModBlocks.SHOP);

    public static final List<RegistrySupplier<Item>> BASE_ITEMS = List.of(
            STOCK_MANAGER,
            RECEIVING_STATION,
            SHOP
    );

    public static Item.Properties defaultProps() {
        return new Item.Properties();
    }

    private static CreativeModeTab buildDefaultTab() {
        return CreativeTabRegistry.create(builder -> builder.title(Component.translatable(FTBEconomyAPI.MOD_ID))
                .icon(() -> new ItemStack(ModBlocks.STOCK_MANAGER.get()))
                .displayItems((params, output) -> {
                    // base items, always present
                    output.acceptAll(BASE_ITEMS.stream().map(item -> new ItemStack(item.get())).toList());
                })
        );
    }
}
