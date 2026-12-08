package dev.ftb.mods.ftbeconomy.integration.jei;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.ServerShopTradeOfferCache;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.resource.keys.FluidTradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResource;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;

import java.util.List;
import java.util.Optional;

import static dev.ftb.mods.ftbeconomy.integration.jei.FTBEconomyJEIPlugin.runtime;

public enum TradeOfferPlugin implements ISimpleRecipeManagerPlugin<TradeOffer> {
    INSTANCE;

    @Override
    public boolean isHandledInput(ITypedIngredient<?> input) {
        return !getRecipesForInput(input).isEmpty();
    }

    @Override
    public boolean isHandledOutput(ITypedIngredient<?> output) {
        return !getRecipesForOutput(output).isEmpty();
    }

    @Override
    public List<TradeOffer> getRecipesForInput(ITypedIngredient<?> input) {
        return getResourceForIngredient(input)
                .map(ServerShopTradeOfferCache.INSTANCE::getOffersAskingFor)
                .orElseGet(List::of);
    }

    @Override
    public List<TradeOffer> getRecipesForOutput(ITypedIngredient<?> output) {
        return getResourceForIngredient(output)
                .map(ServerShopTradeOfferCache.INSTANCE::getOffersProviding)
                .orElseGet(List::of);
    }

    @Override
    public List<TradeOffer> getAllRecipes() {
        return List.copyOf(SyncedResources.getAllServerShopOffers());
    }

    private Optional<TradeResource> getResourceForIngredient(ITypedIngredient<?> typed) {
        if (typed.getType() == VanillaTypes.ITEM_STACK) {
            return Optional.of(new ItemTradeResource(typed.getItemStack().orElseThrow()));
        } else if (typed.getType() == NeoForgeTypes.FLUID_STACK) {
            var cast = typed.cast(NeoForgeTypes.FLUID_STACK);
            return cast == null ? Optional.empty() : Optional.of(new FluidTradeResource(cast.getIngredient()));
        } else if (runtime != null) {
            var ingr = List.copyOf(runtime.getIngredientManager().getAllIngredients(typed.getType()));
            if (ingr.size() == 1 && ingr.getFirst() instanceof TradeResource.Simple simple) {
                return Optional.of(simple);
            }
        }
        return Optional.empty();
    }
}
