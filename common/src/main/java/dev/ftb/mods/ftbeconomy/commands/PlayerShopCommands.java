package dev.ftb.mods.ftbeconomy.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResourceKey;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import static dev.ftb.mods.ftbeconomy.commands.FTBEconomyCommands.displayOfferDetails;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class PlayerShopCommands {
    static LiteralArgumentBuilder<CommandSourceStack> makeShowCommands() {
        return literal("show")
                .then(argument("player", EntityArgument.player())
                        .then(literal("stock")
                                .executes(ctx -> showResourceStore(ctx.getSource(), Shop::getStock))
                        )
                        .then(literal("player_pending")
                                .executes(ctx -> showResourceStore(ctx.getSource(), Shop::getPlayerPendingStore))
                        )
                        .then(literal("payment_received")
                                .executes(ctx -> showResourceStore(ctx.getSource(), Shop::getPaymentReceivedStore))
                        )
                        .then(literal("reserved_for")
                                .then(argument("for", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer forPlayer = EntityArgument.getPlayer(ctx, "for");
                                            return showResourceStore(ctx.getSource(), shop -> shop.getReservedStore(forPlayer.getUUID()));
                                        })
                                )
                        )
                );
    }

    static LiteralArgumentBuilder<CommandSourceStack> makeTradeCommands() {
        return literal("offers")
                .then(literal("add")
                        .then(literal("test")
                                .executes(ctx -> addTestOffer(ctx.getSource()))
                        )
                )
                .then(literal("list")
                        .then(argument("player", EntityArgument.player())
                                .executes(ctx -> listOffers(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))
                        )
                )
                .then(literal("show")
                        .then(argument("player", EntityArgument.player())
                                .then(argument("id", UuidArgument.uuid())
                                        .executes(ctx -> showOffer(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), UuidArgument.getUuid(ctx, "id")))
                                )
                        )
                );
    }

    private static int showResourceStore(CommandSourceStack source, Function<Shop, ResourceStore> storeGetter) throws CommandSyntaxException {
        Shop shop = FTBEconomyAPI.api().getOrCreatePlayerShop(source.getPlayerOrException());
        return FTBEconomyCommands.displayStoreContents(source, storeGetter.apply(shop));
    }

    private static int listOffers(CommandSourceStack source, ServerPlayer player) {
        Shop shop = FTBEconomyAPI.api().getOrCreatePlayerShop(player);
        return FTBEconomyCommands.displayOffers(source, shop,
                offer -> "/ftbeconomy player-shop offers show " + player.getGameProfile().getName() + " " + offer.getOfferId()
        );
    }

    private static int showOffer(CommandSourceStack source, ServerPlayer player, UUID offerId) {
        Shop shop = FTBEconomyAPI.api().getOrCreatePlayerShop(player);
        return displayOfferDetails(source, shop, offerId);
    }

    private static int addTestOffer(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();

        ItemTradeResourceKey main = new ItemTradeResourceKey(player.getMainHandItem());
        ItemTradeResourceKey off = new ItemTradeResourceKey(player.getOffhandItem());

        TradeResourceBundle offering = FTBEconomyAPI.api().makeBundle(List.of(
                new Shipment<>(main, player.getMainHandItem().getCount())
        ));
        TradeResourceBundle asking = FTBEconomyAPI.api().makeBundle(List.of(
                new Shipment<>(off, player.getOffhandItem().getCount())
        ));

        FTBEconomyAPI.api().getOrCreatePlayerShop(player).addOffer(offering, asking).ifPresentOrElse(offer ->
                        source.sendSuccess(() -> Component.translatable("ftbeconomy.commands.added_trade_offer", offer.getOfferId()), false),
                () -> source.sendFailure(Component.translatable("ftbeconomy.commands.could_not_add_trade_offer"))
        );

        return 1;
    }
}
