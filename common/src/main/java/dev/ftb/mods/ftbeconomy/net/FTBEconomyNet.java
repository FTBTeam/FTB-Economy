package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.simple.MessageType;
import dev.architectury.networking.simple.SimpleNetworkManager;
import dev.ftb.mods.ftbeconomy.FTBEconomy;

public interface FTBEconomyNet {
	SimpleNetworkManager NET = SimpleNetworkManager.create(FTBEconomy.MOD_ID);

	MessageType SYNC_STOCK = NET.registerS2C("sync_stock", SyncResourcesMessage::new);
	MessageType EJECT_STOCK = NET.registerC2S("eject_stock", EjectStockMessage::new);
	MessageType EXTRACT_STOCK = NET.registerC2S("extract_stock", ExtractStockMessage::new);

	static void init() {
	}
}