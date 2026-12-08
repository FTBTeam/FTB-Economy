package dev.ftb.mods.ftbeconomy.integration.jei;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.registry.ModTradeResourceKeyTypes;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class SimpleTradeResourceHelper<V extends TradeResource.Simple> implements IIngredientHelper<V> {
    private final IIngredientType<V> type;

    public SimpleTradeResourceHelper(IIngredientType<V> type) {
        this.type = type;
    }

    @Override
    public IIngredientType<V> getIngredientType() {
        return type;
    }

    @Override
    public String getDisplayName(V ingredient) {
        return ingredient.getDescription().getString();
    }

    @Override
    public String getUniqueId(V ingredient, UidContext context) {
        return ingredient.getClass().toString();
    }

    @Override
    public ResourceLocation getResourceLocation(V ingredient) {
        return Objects.requireNonNull(ModTradeResourceKeyTypes.TRADE_RESOURCE_KEYS.getRegistry().get().getKey(ingredient.type()));
    }

    @Override
    public V copyIngredient(V ingredient) {
        return ingredient;
    }

    @Override
    public String getErrorInfo(@Nullable V ingredient) {
        if (ingredient == null) {
            return "null";
        }

        return ingredient.getClass().toString();
    }
}
