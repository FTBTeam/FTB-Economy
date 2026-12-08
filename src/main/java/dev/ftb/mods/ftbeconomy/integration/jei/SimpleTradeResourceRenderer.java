package dev.ftb.mods.ftbeconomy.integration.jei;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SimpleTradeResourceRenderer<V extends TradeResource.Simple> implements IIngredientRenderer<V> {
    @Override
    public void render(GuiGraphics guiGraphics, V ingredient) {
        ingredient.type().icon().draw(guiGraphics, 0, 0, 16, 16);
    }

    @Override
    public List<Component> getTooltip(V ingredient, TooltipFlag tooltipFlag) {
        return List.of(ingredient.getDescription());
    }

    @Override
    public List<Component> getTooltip(V ingredient, Item.TooltipContext tooltipContext, @Nullable Player player, TooltipFlag tooltipFlag) {
        return List.of(ingredient.getDescription());
    }
}
