package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.simple.MessageType;
import dev.architectury.networking.simple.SimpleNetworkManager;
import dev.ftb.mods.ftbeconomy.FTBEconomy;

/**
 * @author LatvianModder
 */
public interface FTBEconomyNet {
	SimpleNetworkManager NET = SimpleNetworkManager.create(FTBEconomy.MOD_ID);

	static void init() {
	}
}