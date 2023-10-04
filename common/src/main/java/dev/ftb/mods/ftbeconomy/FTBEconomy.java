package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.net.FTBEconomyNet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FTBEconomy {
	public static FTBEconomy instance;

	public static final String MOD_ID = "ftbeconomy";
	public static final Logger LOGGER = LogManager.getLogger();

	public FTBEconomy() {
		instance = this;
		FTBEconomyNet.init();
	}
}
