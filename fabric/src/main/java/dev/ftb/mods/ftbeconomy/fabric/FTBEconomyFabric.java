package dev.ftb.mods.ftbeconomy.fabric;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import net.fabricmc.api.ModInitializer;

public class FTBEconomyFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		new FTBEconomy();
	}
}
