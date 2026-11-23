package dev.ftb.mods.ftbeconomy.integration.jei;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.gui.widget.TradeOfferWidget;
import dev.ftb.mods.ftbeconomy.registry.ModBlocks;
import dev.ftb.mods.ftbeconomy.resource.keys.FluidTradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResource;
import dev.ftb.mods.ftbeconomy.util.MiscUtil;
import dev.ftb.mods.ftbeconomy.util.Textures;
import dev.ftb.mods.ftblibrary.icon.Icon;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

import static dev.ftb.mods.ftbeconomy.integration.jei.FTBEconomyJEIPlugin.guiHelper;
import static dev.ftb.mods.ftbeconomy.integration.jei.FTBEconomyJEIPlugin.runtime;

public class TradeOfferCategory implements IRecipeCategory<TradeOffer> {
    private static final ResourceLocation BG_TEXTURE = FTBEconomyAPI.id("textures/jei/jei_trade.png");
    private static final int INPUT_SLOTS = 9;
    private static final int OUTPUT_SLOTS = 9;

    private static final int[][] SLOT_POS = new int[][] {
            { 1, 1 }, {0, 1}, {2, 1},
            { 1, 0 }, {0, 0}, {2, 0},
            { 1, 2 }, {0, 2}, {2, 2}
    };

    private final IDrawable background;
    private final IDrawable shopIcon;

    public TradeOfferCategory() {
        background = guiHelper().drawableBuilder(BG_TEXTURE, 0, 0, 144, 68).build();
        shopIcon = guiHelper().createDrawableItemLike(ModBlocks.SHOP.asItem());
    }

    @Override
    public RecipeType<TradeOffer> getRecipeType() {
        return RecipeTypes.TRADE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("ftbeconomy");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return shopIcon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, TradeOffer recipe, IFocusGroup focuses) {
        List<Shipment> input = recipe.asking().shipments();
        List<Shipment> output = recipe.offering().shipments();

        addSlots(builder, input, INPUT_SLOTS, 1, 15);
        addSlots(builder, output, OUTPUT_SLOTS, 91, 15);
    }

    @Override
    public int getWidth() {
        return background.getWidth();
    }

    @Override
    public int getHeight() {
        return background.getHeight();
    }

    @Override
    public void draw(TradeOffer recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics);

        Icon.getIcon(Textures.BASKET).draw(guiGraphics, 0, 0, 12, 12);
        guiGraphics.drawString(Minecraft.getInstance().font, SyncedResources.getServerShopName(recipe.getShopId()), 15, 2, 0xFF404040, false);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, TradeOffer recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (mouseX <= 12 && mouseY <= 12) {
            TradeOfferWidget.addToTooltip(SyncedResources.getServerShopName(recipe.getShopId()), recipe, 0, tooltip::add);
        }
        IRecipeCategory.super.getTooltip(tooltip, recipe, recipeSlotsView, mouseX, mouseY);
    }

    private void addSlots(IRecipeLayoutBuilder builder, List<Shipment> shipments, int max, int baseX, int baseY) {
        for (int i = 0; i < max && i < shipments.size(); i++) {
            Shipment shipment = shipments.get(i);
            int col = SLOT_POS[i][0];
            int row = SLOT_POS[i][1];
            IRecipeSlotBuilder slotBuilder = builder.addInputSlot(baseX + col * 18, baseY + row * 18);

            if (shipment.resource() instanceof ItemTradeResource itr) {
                slotBuilder.addItemStack(itr.getStack((int) shipment.amount()));
            } else if (shipment.resource() instanceof FluidTradeResource ftr) {
                MutableComponent amt = Component.literal(MiscUtil.friendlyAmount(shipment.amount()));
                var overlay = new ShipmentAmountDrawable(amt, 16, 16, 0xFFFFFFFF);
                slotBuilder.addFluidStack(ftr.getFluidStack().getFluid(), shipment.amount()).setOverlay(overlay, 0, 0);
            } else {
                // TODO handle case where lookup fails
                typed(shipment.resource()).ifPresent(typedIngredient -> {
                    MutableComponent amt = Component.literal(MiscUtil.friendlyAmount(shipment.amount()));
                    var overlay = new ShipmentAmountDrawable(amt, 16, 16, 0xFFFFFFFF);
                    slotBuilder.addTypedIngredient(typedIngredient).setOverlay(overlay, 0, 0);
                });
            }
        }
    }

    private <R extends TradeResource> Optional<ITypedIngredient<R>> typed(R resource) {
        return runtime == null ?
                Optional.empty() :
                runtime.getIngredientManager().createTypedIngredient(resource, true);
    }

}
