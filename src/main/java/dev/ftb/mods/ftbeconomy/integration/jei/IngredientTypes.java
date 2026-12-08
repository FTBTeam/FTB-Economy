package dev.ftb.mods.ftbeconomy.integration.jei;

import dev.ftb.mods.ftbeconomy.resource.keys.FETradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResource;
import dev.ftb.mods.ftbeconomy.resource.keys.PlayerXPResource;
import mezz.jei.api.ingredients.IIngredientType;

public class IngredientTypes {
    public static final IIngredientType<PlayerXPResource> PLAYER_XP = () -> PlayerXPResource.class;
    public static final IIngredientType<FETradeResource> FE_ENERGY = () -> FETradeResource.class;
    public static final IIngredientType<FTBCoinResource> FTBCOIN = () -> FTBCoinResource.class;
}
