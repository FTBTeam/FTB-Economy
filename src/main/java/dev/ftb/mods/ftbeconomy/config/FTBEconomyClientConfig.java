package dev.ftb.mods.ftbeconomy.config;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.snbt.config.BooleanValue;
import dev.ftb.mods.ftblibrary.snbt.config.ColorValue;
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

    ColorValue CURRENCY_PANEL_BORDER = GENERAL.addColor("currency_panel_border", Color4I.rgb(0xFFB08000));
    ColorValue CURRENCY_PANEL_BG = GENERAL.addColor("currency_panel_bg", Color4I.rgb(0xFF806000));
    ColorValue CURRENCY_PANEL_TEXT = GENERAL.addColor("currency_panel_text", Color4I.rgb(0xFFFFFFFF));
}
