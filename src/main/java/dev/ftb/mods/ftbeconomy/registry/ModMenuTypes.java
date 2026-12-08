package dev.ftb.mods.ftbeconomy.registry;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.registry.menu.ReceivingStationMenu;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import dev.ftb.mods.ftbeconomy.registry.menu.StockManagerMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, FTBEconomy.MOD_ID);

    public static final Supplier<MenuType<StockManagerMenu>> STOCK_MANAGER
            = registerMenu("stock_manager", StockManagerMenu::new);
    public static final Supplier<MenuType<ReceivingStationMenu>> RECEIVING_STATION
            = registerMenu("receiving_station", ReceivingStationMenu::new);
    public static final Supplier<MenuType<ShopMenu>> SHOP
            = registerMenu("shop", ShopMenu::new);

    private static <C extends AbstractContainerMenu, T extends MenuType<C>> Supplier<T> registerMenu(String name, IContainerFactory<? extends C> f) {
        //noinspection unchecked
        return MENU_TYPES.register(name, () -> (T) IMenuTypeExtension.create(f));
    }
}
