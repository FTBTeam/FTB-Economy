package dev.ftb.mods.ftbeconomy.commands;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.*;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.function.Function;

import static net.minecraft.commands.Commands.literal;

public class FTBEconomyCommands {
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(literal(FTBEconomy.MOD_ID)
                .then(AccountCommands.makeGiveMoneyCommand())
                .then(AccountCommands.makeOwnBalanceCommand())
        );

        event.getDispatcher().register(literal(FTBEconomy.MOD_ID + "admin")
                .requires(cs -> cs.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(literal("player-account")
                        .then(AccountCommands.makeAccountBalanceCommands())
                        .then(AccountCommands.makeAddStockCommands())
                )
                .then(literal("player-shop")
                        .then(PlayerShopCommands.makeShowCommands())
                        .then(PlayerShopCommands.makeTradeCommands())
                )
                .then(literal("server-shop")
                        .then(ServerShopCommands.makeCreateCommand(event.getBuildContext()))
                        .then(ServerShopCommands.makeDeleteCommand())
                        .then(ServerShopCommands.makeDisplayNameCommand(event.getBuildContext()))
                        .then(ServerShopCommands.makeListCommand())
                        .then(ServerShopCommands.makeShowCommand())
                        .then(ServerShopCommands.makeTradeCommand())
                        .then(ServerShopCommands.makeOpenCommand())
                )
                .then(ConfigCommands.makeConfig())
        );
    }

    static void headerLine(CommandSourceStack source, MutableComponent line) {
        source.sendSuccess(() -> line.withStyle(ChatFormatting.UNDERLINE, ChatFormatting.YELLOW), false);
    }

    static int displayStoreContents(CommandSourceStack source, ResourceStore store) {
        headerLine(source, Component.literal("Resource types: " + store.getAllStored().size()));

        store.getAllStored().forEach((resource, amount) -> {
            source.sendSuccess(() -> resource.getDescription(amount), false);
        });

        return 1;
    }

    static int displayOffers(CommandSourceStack source, Shop shop, Function<TradeOffer, String> showCommandCreator) {
        headerLine(source, Component.literal(shop.allOffers().size() + " offer(s)"));
        shop.allOffers().forEach(offer -> {
            source.sendSuccess(() -> Component.literal("• ")
                    .append(Component.literal(Long.toString(offer.getOfferId())))
                    .withStyle(Style.EMPTY.withColor(0x00FF00)
                            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, showCommandCreator.apply(offer)))
                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, offerDetails(offer)))
                    ), false);
        });

        return 0;
    }

    static Component offerDetails(TradeOffer offer) {
        MutableComponent res = Component.empty();
        offer.getDisplayStrings(true).forEach(c -> res.append(c).append("\n"));
        return res;
    }

    static int displayOfferDetails(CommandSourceStack source, Shop shop, long offerId) {
        shop.getOfferById(offerId).ifPresentOrElse(
                offer -> offer.getDisplayStrings(true).forEach(c -> source.sendSuccess(() -> c, false)),
                () -> source.sendFailure(Component.literal("No such offer: " + offerId))
        );

        return 1;
    }
}
