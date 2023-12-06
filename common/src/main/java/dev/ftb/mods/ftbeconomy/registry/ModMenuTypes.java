package dev.ftb.mods.ftbeconomy.registry;

import dev.architectury.registry.menu.MenuRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.registry.menu.ReceivingStationMenu;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import dev.ftb.mods.ftbeconomy.registry.menu.StockManagerMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(FTBEconomyAPI.MOD_ID, Registries.MENU);

    public static final RegistrySupplier<MenuType<StockManagerMenu>> STOCK_MANAGER
            = MENU_TYPES.register("stock_manager", () -> MenuRegistry.ofExtended(StockManagerMenu::new));
    public static final RegistrySupplier<MenuType<ReceivingStationMenu>> RECEIVING_STATION
            = MENU_TYPES.register("receiving_station", () -> MenuRegistry.ofExtended(ReceivingStationMenu::new));
    public static final RegistrySupplier<MenuType<ShopMenu>> SHOP
            = MENU_TYPES.register("shop", () -> MenuRegistry.ofExtended(ShopMenu::new));
}
