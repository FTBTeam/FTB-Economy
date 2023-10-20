package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.*;
import dev.ftb.mods.ftbeconomy.impl.FTBEconomyAPIImpl;
import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import dev.ftb.mods.ftbeconomy.registry.ModBlocks;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResourceKey;
import dev.ftb.mods.ftbeconomy.net.FTBEconomyNet;
import dev.ftb.mods.ftbeconomy.resource.transfer.PlayerItemTransferHandler;
import net.minecraft.world.level.storage.LevelResource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FTBEconomy {
	public static FTBEconomy instance;

	public static final String MOD_ID = "ftbeconomy";
	public static final Logger LOGGER = LogManager.getLogger();

	public static final LevelResource ECONOMY_DIR = new LevelResource(FTBEconomyAPI.MOD_ID);

	public FTBEconomy() {
		instance = this;

		FTBEconomyAPI._init(FTBEconomyAPIImpl.INSTANCE);

		FTBEconomyEventHandler.init();
		FTBEconomyNet.init();

		registerTradeResourceKeys();

		initRegistries();
	}

	private void initRegistries() {
		ModBlocks.BLOCKS.register();
		ModBlockEntities.BLOCK_ENTITIES.register();
	}

	private void registerTradeResourceKeys() {
		TradeResourceTypeRegistry reg = FTBEconomyAPI.api().getTradeResourceTypeRegistry();

		reg.registerTradeResourceKey(ItemTradeResourceKey.ID, ItemTradeResourceKey.SERIALIZER, PlayerItemTransferHandler.INSTANCE);
		reg.registerTradeResourceKey(FTBCoinResourceKey.ID, new FTBCoinResourceKey.FTBCoinResourceSerializer());
	}
}
