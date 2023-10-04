package dev.ftb.mods.ftbeconomy.forge;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;

@Mod(FTBEconomy.MOD_ID)
public class FTBEconomyForge {

	public FTBEconomyForge() {
		new FTBEconomy();

		DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> FTBEconomyForgeClient::init);
	}

	private static class FTBEconomyForgeClient {
		static void init() {
			// ...
		}
	}
}
