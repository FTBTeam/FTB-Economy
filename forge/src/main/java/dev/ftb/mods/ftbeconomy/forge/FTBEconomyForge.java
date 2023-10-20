package dev.ftb.mods.ftbeconomy.forge;

import dev.architectury.platform.forge.EventBuses;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(FTBEconomy.MOD_ID)
public class FTBEconomyForge {
	public FTBEconomyForge() {
		EventBuses.registerModEventBus(FTBEconomyAPI.MOD_ID, FMLJavaModLoadingContext.get().getModEventBus());

		new FTBEconomy();

		if (FMLEnvironment.dist.isClient()) {
			FTBEconomyForgeClient.init();
		}
	}
}
