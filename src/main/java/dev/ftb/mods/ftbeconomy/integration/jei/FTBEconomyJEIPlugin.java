package dev.ftb.mods.ftbeconomy.integration.jei;

import com.mojang.serialization.Codec;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.registry.ModBlocks;
import dev.ftb.mods.ftbeconomy.resource.keys.FETradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResource;
import dev.ftb.mods.ftbeconomy.resource.keys.PlayerXPResource;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@JeiPlugin
public class FTBEconomyJEIPlugin implements IModPlugin {
    private static final ResourceLocation ID = FTBEconomyAPI.id("default");

    private static IJeiHelpers jeiHelpers;

    public static @Nullable IJeiRuntime runtime;

    @Override
    public void onRuntimeAvailable(IJeiRuntime r) {
        runtime = r;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        jeiHelpers = registration.getJeiHelpers();

        registration.addRecipeCategories(new TradeOfferCategory());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(ModBlocks.SHOP.asItem(), RecipeTypes.TRADE);
    }

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        registerSimpleResourceIngredientType(registration, FTBCoinResource.INSTANCE, IngredientTypes.FTBCOIN);
        registerSimpleResourceIngredientType(registration, PlayerXPResource.INSTANCE, IngredientTypes.PLAYER_XP);
        registerSimpleResourceIngredientType(registration, FETradeResource.INSTANCE, IngredientTypes.FE_ENERGY);
    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        registration.addTypedRecipeManagerPlugin(RecipeTypes.TRADE, TradeOfferPlugin.INSTANCE);
    }

    private <V extends TradeResource.Simple> void registerSimpleResourceIngredientType(IModIngredientRegistration reg, V resource, IIngredientType<V> type) {
        reg.register(type,
                List.of(resource),
                new SimpleTradeResourceHelper<>(type),
                new SimpleTradeResourceRenderer<>(),
                Codec.unit(resource)
        );
    }

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    static IGuiHelper guiHelper() {
        return FTBEconomyJEIPlugin.jeiHelpers.getGuiHelper();
    }
}
