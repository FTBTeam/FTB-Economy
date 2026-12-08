package dev.ftb.mods.ftbeconomy.util;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraft.resources.ResourceLocation;

public class Textures {
    private static final String ICON_LOCATION = FTBEconomyAPI.MOD_ID + ":icons/";

    public static final ResourceLocation BACKGROUND = guiTexture("background");
    public static final ResourceLocation EXTRACT_BUTTON = guiTexture("extract");
    public static final ResourceLocation EJECT_BUTTON = guiTexture("eject");
    public static final ResourceLocation ARROW_LEFT = guiTexture("arrow_left");
    public static final ResourceLocation ARROW_RIGHT = guiTexture("arrow_right");
    public static final ResourceLocation FLUID_ICON = guiTexture("fluid_drop");
    public static final ResourceLocation INFO = guiTexture("info");
    public static final ResourceLocation ADD = guiTexture("add");
    public static final ResourceLocation REMOVE = guiTexture("remove");
    public static final ResourceLocation BASKET = guiTexture("basket");
    public static final ResourceLocation UP_ARROW = guiTexture("up_arrow");
    public static final ResourceLocation DOWN_ARROW = guiTexture("down_arrow");
    public static final ResourceLocation EDIT = guiTexture("edit");
    public static final ResourceLocation EDIT_GRAY = guiTexture("edit_gray");
    public static final ResourceLocation ITEM_ICON = guiTexture("item_icon");
    public static final ResourceLocation BLANK = guiTexture("blank");
    public static final ResourceLocation ENERGY_BOLT = guiTexture("energy_bolt");
    public static final ResourceLocation ENERGY_BOLT_WHITE = guiTexture("energy_bolt_white");
    public static final ResourceLocation FTBCOIN = guiTexture("ftbcoin");
    public static final ResourceLocation TANK_FRAME = guiTexture("tank_frame");

    private static ResourceLocation guiTexture(String img) {
        return ResourceLocation.parse(ICON_LOCATION + img);
    }
}
