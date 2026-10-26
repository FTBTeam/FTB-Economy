package dev.ftb.mods.ftbeconomy.config;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftblibrary.snbt.config.BooleanValue;
import dev.ftb.mods.ftblibrary.snbt.config.SNBTConfig;

public interface FTBEconomyClientConfig {
    String KEY = FTBEconomyAPI.MOD_ID + "-client";

    SNBTConfig CONFIG = SNBTConfig.create(KEY)
            .comment("Client-specific configuration for FTB Economy",
                    "Modpack defaults should be defined in <instance>/config/" + KEY + ".snbt",
                    "  (may be overwritten on modpack update)",
                    "Players may locally override this by copying into <instance>/local/" + KEY + ".snbt",
                    "  (will NOT be overwritten on modpack update)"
            );

    SNBTConfig GENERAL = CONFIG.addGroup("general");

    BooleanValue ADD_MOD_NAME_TOOLTIPS = GENERAL.addBoolean("add_mod_name_tooltips", false)
            .comment("If true, add mod names to widget tooltips where appropriate.",
                    "If the 'modnametooltip' mod is loaded, this setting is always treated as false",
                    "for widgets displaying items.");
}
