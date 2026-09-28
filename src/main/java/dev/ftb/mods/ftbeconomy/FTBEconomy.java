package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.impl.FTBEconomyAPIImpl;
import dev.ftb.mods.ftbeconomy.registry.*;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(FTBEconomy.MOD_ID)
public class FTBEconomy {
	public static final String MOD_ID = "ftbeconomy";
	public static final Logger LOGGER = LogManager.getLogger();

	public static final LevelResource ECONOMY_DIR = new LevelResource(FTBEconomyAPI.MOD_ID);

	public FTBEconomy(IEventBus modBus) {
		FTBEconomyAPI._init(FTBEconomyAPIImpl.INSTANCE);

		FTBEconomyEventHandler.init(modBus);

//		registerTradeResourceTypes();

		initRegistries(modBus);

//        Registrar<TradeResourceKey> x = RegistrarManager.get(MOD_ID).builder(FTBEconomyAPI.id("trade_resource_key"), new TradeResourceKey[0])
//				.syncToClients()
//				.build();
	}

	private void initRegistries(IEventBus modBus) {
		ModBlocks.BLOCKS.register(modBus);
		ModBlockEntities.BLOCK_ENTITIES.register(modBus);
		ModItems.ITEMS.register(modBus);
		ModMenuTypes.MENU_TYPES.register(modBus);
		ModTradeResourceKeyTypes.TRADE_RESOURCE_KEYS.register(modBus);
	}

//	private void registerTradeResourceTypes() {
//		TradeResourceTypeRegistry reg = FTBEconomyAPI.api().getTradeResourceTypeRegistry();
//
//		registerBuiltinTypes(reg);
//
//		ResourceTypeRegistrationEvent.REGISTER.invoker().registerTradeResourceTypes(reg);
//	}
//
//	private static void registerBuiltinTypes(TradeResourceTypeRegistry reg) {
//		reg.registerTradeResourceKey(ItemTradeResourceKey.ID, ItemTradeResourceKey.SERIALIZER, PlayerItemTransferHandler.INSTANCE);
//		// TODO decide if we want a player transfer handler here
//		reg.registerTradeResourceKey(FluidTradeResourceKey.ID, FluidTradeResourceKey.SERIALIZER, null);
//		reg.registerTradeResourceKey(FTBCoinResourceKey.ID, FTBCoinResourceKey.SERIALIZER, PlayerCoinTransferHandler.INSTANCE);
//		reg.registerTradeResourceKey(PlayerXPResourceKey.ID, PlayerXPResourceKey.TYPE, PlayerXPTransferHandler.INSTANCE);
//	}
}
