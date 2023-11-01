package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.event.ResourceTypeRegistrationEvent;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceTypeRegistry;
import dev.ftb.mods.ftbeconomy.impl.FTBEconomyAPIImpl;
import dev.ftb.mods.ftbeconomy.net.FTBEconomyNet;
import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import dev.ftb.mods.ftbeconomy.registry.ModBlocks;
import dev.ftb.mods.ftbeconomy.registry.ModItems;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.PlayerXPResourceKey;
import dev.ftb.mods.ftbeconomy.resource.transfer.PlayerCoinTransferHandler;
import dev.ftb.mods.ftbeconomy.resource.transfer.PlayerItemTransferHandler;
import dev.ftb.mods.ftbeconomy.resource.transfer.PlayerXPTransferHandler;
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

		registerTradeResourceTypes();

		initRegistries();
	}

	private void initRegistries() {
		ModBlocks.BLOCKS.register();
		ModBlockEntities.BLOCK_ENTITIES.register();
		ModItems.ITEMS.register();
	}

	private void registerTradeResourceTypes() {
		TradeResourceTypeRegistry reg = FTBEconomyAPI.api().getTradeResourceTypeRegistry();

		registerBuiltinTypes(reg);

		ResourceTypeRegistrationEvent.REGISTER.invoker().registerTradeResourceTypes(reg);
	}

	private static void registerBuiltinTypes(TradeResourceTypeRegistry reg) {
		reg.registerTradeResourceKey(ItemTradeResourceKey.ID, ItemTradeResourceKey.SERIALIZER, PlayerItemTransferHandler.INSTANCE);
		reg.registerTradeResourceKey(FTBCoinResourceKey.ID, FTBCoinResourceKey.SERIALIZER, PlayerCoinTransferHandler.INSTANCE);
		reg.registerTradeResourceKey(PlayerXPResourceKey.ID, PlayerXPResourceKey.SERIALIZER, PlayerXPTransferHandler.INSTANCE);
	}
}
