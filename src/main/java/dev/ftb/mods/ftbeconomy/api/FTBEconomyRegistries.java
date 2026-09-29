package dev.ftb.mods.ftbeconomy.api;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.RegistryBuilder;

public class FTBEconomyRegistries {
    public static final ResourceKey<Registry<TradeResource.Type<?>>> TRADE_RESOURCE_KEY
            = ResourceKey.createRegistryKey(FTBEconomyAPI.id("trade_resource_key"));

    public static final Registry<TradeResource.Type<?>> TRADE_RESOURCE_KEY_REGISTRY
            = new RegistryBuilder<>(TRADE_RESOURCE_KEY).sync(true).create();
}
