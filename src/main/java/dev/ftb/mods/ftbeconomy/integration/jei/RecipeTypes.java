package dev.ftb.mods.ftbeconomy.integration.jei;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import mezz.jei.api.recipe.RecipeType;

public interface RecipeTypes {
    RecipeType<TradeOffer> TRADE = RecipeType.create(FTBEconomyAPI.MOD_ID, "trade", TradeOffer.class);
}
