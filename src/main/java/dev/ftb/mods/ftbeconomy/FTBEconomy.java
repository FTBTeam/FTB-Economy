package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyClientConfig;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyServerConfig;
import dev.ftb.mods.ftbeconomy.registry.*;
import dev.ftb.mods.ftblibrary.config.manager.ConfigManager;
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
		ConfigManager.getInstance().registerClientConfig(FTBEconomyClientConfig.CONFIG, MOD_ID + ".config.client");
		ConfigManager.getInstance().registerServerConfig(FTBEconomyServerConfig.CONFIG, MOD_ID + ".config.server", true);

		FTBEconomyAPI._init(FTBEconomyAPIImpl.INSTANCE);

		FTBEconomyEventHandler.init(modBus);

		initRegistries(modBus);
	}

	private void initRegistries(IEventBus modBus) {
		ModBlocks.BLOCKS.register(modBus);
		ModBlockEntities.BLOCK_ENTITIES.register(modBus);
		ModItems.ITEMS.register(modBus);
		ModItems.CREATIVE_MODE_TABS.register(modBus);
		ModMenuTypes.MENU_TYPES.register(modBus);
		ModSounds.SOUNDS.register(modBus);
		ModTradeResourceKeyTypes.TRADE_RESOURCE_KEYS.register(modBus);
	}
}
