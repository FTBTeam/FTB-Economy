package dev.ftb.mods.ftbeconomy.registry;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyRegistries;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResource;
import dev.ftb.mods.ftbeconomy.resource.keys.FluidTradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.PlayerXPResource;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModTradeResourceKeyTypes {
    public static final DeferredRegister<TradeResource.Type<?>> TRADE_RESOURCE_KEYS
            = DeferredRegister.create(FTBEconomyRegistries.TRADE_RESOURCE_TYPE, FTBEconomy.MOD_ID);

    public static final Supplier<TradeResource.Type<ItemTradeResource>> ITEM
            = TRADE_RESOURCE_KEYS.register("item", () -> ItemTradeResource.TYPE);
    public static final Supplier<TradeResource.Type<FluidTradeResource>> FLUID
            = TRADE_RESOURCE_KEYS.register("fluid", () -> FluidTradeResource.TYPE);
    public static final Supplier<TradeResource.Type<PlayerXPResource>> EXPERIENCE
            = TRADE_RESOURCE_KEYS.register("experience", () -> PlayerXPResource.TYPE);
    public static final Supplier<TradeResource.Type<FTBCoinResource>> FTB_COIN
            = TRADE_RESOURCE_KEYS.register("ftbcoin", () -> FTBCoinResource.TYPE);
}
