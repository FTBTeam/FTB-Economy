package dev.ftb.mods.ftbeconomy.registry;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyRegistries;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.FluidTradeResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.PlayerXPResourceKey;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModTradeResourceKeyTypes {
    public static final DeferredRegister<TradeResourceKey.Type<?>> TRADE_RESOURCE_KEYS
            = DeferredRegister.create(FTBEconomyRegistries.TRADE_RESOURCE_KEY, FTBEconomy.MOD_ID);

    public static final Supplier<TradeResourceKey.Type<ItemTradeResourceKey>> ITEM
            = TRADE_RESOURCE_KEYS.register("item", () -> ItemTradeResourceKey.TYPE);
    public static final Supplier<TradeResourceKey.Type<FluidTradeResourceKey>> FLUID
            = TRADE_RESOURCE_KEYS.register("fluid", () -> FluidTradeResourceKey.TYPE);
    public static final Supplier<TradeResourceKey.Type<PlayerXPResourceKey>> EXPERIENCE
            = TRADE_RESOURCE_KEYS.register("experience", () -> PlayerXPResourceKey.TYPE);
    public static final Supplier<TradeResourceKey.Type<FTBCoinResourceKey>> FTB_COIN
            = TRADE_RESOURCE_KEYS.register("ftbcoin", () -> FTBCoinResourceKey.TYPE);
}
