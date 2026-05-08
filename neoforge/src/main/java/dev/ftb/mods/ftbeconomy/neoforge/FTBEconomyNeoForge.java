package dev.ftb.mods.ftbeconomy.neoforge;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import dev.ftb.mods.ftbeconomy.registry.block.entity.neoforge.NeoForgeReceivingStationBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.block.entity.neoforge.NeoForgeStockManagerBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@Mod(FTBEconomy.MOD_ID)
public class FTBEconomyNeoForge {
	public FTBEconomyNeoForge(IEventBus modBus) {
		new FTBEconomy();

		if (FMLEnvironment.dist.isClient()) {
			FTBEconomyNeoForgeClient.init();
		}

		modBus.addListener(this::initCapabilities);
	}

	private void initCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.RECEIVING_STATION.get(),
				(be, side) -> ((NeoForgeReceivingStationBlockEntity) be).getStockItemHandler());

		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.STOCK_MANAGER.get(),
				(be, side) -> ((NeoForgeStockManagerBlockEntity) be).getStockItemHandler());
	}
}
