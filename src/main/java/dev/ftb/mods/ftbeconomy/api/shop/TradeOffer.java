package dev.ftb.mods.ftbeconomy.api.shop;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftblibrary.integration.stages.StageHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a trade offer which has been (or will be) added to a shop.
 * <p>
 * New trade offers can be created with {@link TradeOffer#create(Shop, TradeResourceBundle, TradeResourceBundle)} for
 * simple offers, or using {@link FTBEconomyAPI.API#makeTradeOffer(Builder)} for more control over optional fields.
 */
public interface TradeOffer {
    /**
     * Get the shop this offer belongs to. All offers belong to exactly one shop.
     *
     * @return the shop
     */
    Shop getShop();

    /**
     * Get the unique ID for this offer.
     *
     * @return the offer ID
     */
    long getOfferId();

    /**
     * Get the resource being offered.
     *
     * @return the offering resource bundle
     */
    TradeResourceBundle offering();

    /**
     * Get the resources being asked for in return.
     *
     * @return the asked-for resource bundle
     */
    TradeResourceBundle asking();

    /**
     * If true, stock will not be removed from the seller when the order is processed. This is intended for server
     * shops which can supply resources infinitely, not for player shops.
     *
     * @return true if the resources being offered should come from an infinite supply
     */
    boolean isInfiniteOffer();

    /**
     * Get the game stage restriction for this trade offer, if any.
     *
     * @return the game stage that players must have to see or use this offer, or the empty string if there is no game stage restriction
     */
    String getGameStage();

    /**
     * Check that the given player has the right game stage to see & use this offer. The active game stage
     * implementation set up by FTB Library and/or FTB XMod Compat is used to check game stages if necessary.
     *
     * @param player the player to check
     * @return true if the offer is not restricted by game stage
     */
    default boolean isGameStageOK(Player player) {
        return getGameStage().isEmpty()
                || (player.isCreative() && player.hasPermissions(Commands.LEVEL_GAMEMASTERS))
                || StageHelper.getInstance().getProvider().has(player, getGameStage());
    }

    /**
     * Convenience method to get some displayable information about this trade offer.
     *
     * @param extended if true, extra debug information will be included
     * @return a list of text components
     */
    default List<? extends Component> getDisplayStrings(boolean extended) {
        return Util.make(new ArrayList<>(), list -> {
            list.add(Component.translatable("ftbeconomy.misc.offering").append(": ").withStyle(ChatFormatting.YELLOW));
            list.addAll(offering().getDisplayStrings());
            list.add(Component.translatable("ftbeconomy.misc.asking").append(": ").withStyle(ChatFormatting.YELLOW));
            list.addAll(asking().getDisplayStrings());
            if (extended) {
                list.add(Component.translatable("ftbeconomy.misc.offer_id", getOfferId()).withStyle(ChatFormatting.DARK_GRAY));
            }
        });
    }

    /**
     * Get the shop ID for this trade offer.
     *
     * @return the shop ID
     */
    UUID getShopId();

    /**
     * Convenience method to create a simple trade offer with no special features. This can then be added to the shop it
     * was created for with {@link Shop#addOffer(TradeOffer)}.
     *
     * @param shop the shop that the offer belongs to
     * @param offering the resources being offered
     * @param asking the resources required in return
     * @return a new trade offer
     */
    static TradeOffer create(Shop shop, TradeResourceBundle offering, TradeResourceBundle asking) {
        return builder(shop, offering, asking).build();
    }

    /**
     * Create a trade offer builder to provide more control over non-default features of the trade offer, such
     * as infinite resources or game stage restrictions.
     *
     * @param shop the shop that the offer belongs to
     * @param offering the resources being offered
     * @param asking the resources required in return
     * @return a new trade offer builder
     */
    static Builder builder(Shop shop, TradeResourceBundle offering, TradeResourceBundle asking) {
        return new Builder(shop, offering, asking);
    }

    class Builder {
        public final Shop shop;
        public final TradeResourceBundle offering;
        public final TradeResourceBundle asking;
        public boolean infiniteOffer = false;
        public String gameStage = "";

        public Builder(Shop shop, TradeResourceBundle offering, TradeResourceBundle asking) {
            this.shop = shop;
            this.offering = offering;
            this.asking = asking;
        }

        public Builder infinite(boolean infiniteOffer) {
            this.infiniteOffer = infiniteOffer;
            return this;
        }

        public Builder gameStage(String gameStage) {
            this.gameStage = gameStage;
            return this;
        }

        public TradeOffer build() {
            return FTBEconomyAPI.api().makeTradeOffer(this);
        }
    }
}
