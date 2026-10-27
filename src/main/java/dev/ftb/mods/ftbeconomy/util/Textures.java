package dev.ftb.mods.ftbeconomy.util;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraft.resources.ResourceLocation;

public class Textures {
    private static final String ICON_LOCATION = FTBEconomyAPI.MOD_ID + ":";
    private static final String GUI_LOCATION = ICON_LOCATION + "textures/gui/";

    public static final ResourceLocation BACKGROUND = guiTexture("background.png");
    public static final ResourceLocation EXTRACT_BUTTON = guiTexture("extract.png");
    public static final ResourceLocation EJECT_BUTTON = guiTexture("eject.png");
    public static final ResourceLocation ARROW_LEFT = guiTexture("arrow_left.png");
    public static final ResourceLocation ARROW_RIGHT = guiTexture("arrow_right.png");
    public static final ResourceLocation FLUID_ICON = guiTexture("fluid_drop.png");
    public static final ResourceLocation INFO = guiTexture("info.png");
    public static final ResourceLocation ADD = guiTexture("add.png");
    public static final ResourceLocation REMOVE = guiTexture("remove.png");
    public static final ResourceLocation BASKET = guiTexture("basket.png");
    public static final ResourceLocation BASKET1 = guiTexture("basket1.png");
    public static final ResourceLocation UP_ARROW = guiTexture("up_arrow.png");
    public static final ResourceLocation DOWN_ARROW = guiTexture("down_arrow.png");
    public static final ResourceLocation EDIT = guiTexture("edit.png");
    public static final ResourceLocation EDIT_GRAY = guiTexture("edit_gray.png");
    public static final ResourceLocation ITEM_ICON = guiTexture("item_icon.png");
    public static final ResourceLocation BLANK = guiTexture("blank.png");
    public static final ResourceLocation ENERGY_BOLT = guiTexture("energy_bolt.png");
    public static final ResourceLocation ENERGY_BOLT_WHITE = guiTexture("energy_bolt_white.png");
    public static final ResourceLocation FTBCOIN = guiTexture("ftbcoin.png");
    public static final ResourceLocation TANK_FRAME = guiTexture("tank_frame.png");

    private static ResourceLocation guiTexture(String img) {
        return ResourceLocation.parse(GUI_LOCATION + img);
    }
}
