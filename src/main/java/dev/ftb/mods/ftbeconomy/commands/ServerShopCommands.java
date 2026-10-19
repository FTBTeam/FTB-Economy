package dev.ftb.mods.ftbeconomy.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.*;
import dev.ftb.mods.ftbeconomy.registry.block.entity.ShopBlockEntity;
import dev.ftb.mods.ftbeconomy.registry.menu.AbstractEconomyMenu;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResource;
import dev.ftb.mods.ftbeconomy.shop.ShopManagerImpl;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class ServerShopCommands {
    private static final DynamicCommandExceptionType UNKNOWN_SHOP = new DynamicCommandExceptionType(
            (type) -> Component.translatable("ftbeconomy.commands.unknown_server_shop", type));

    static LiteralArgumentBuilder<CommandSourceStack> makeCreateCommand(CommandBuildContext buildContext) {
        return literal("create")
                .then(argument("name", StringArgumentType.word())
                        .then(argument("display_name", ComponentArgument.textComponent(buildContext))
                                .executes(ctx -> createServerShop(
                                        ctx.getSource(),
                                        StringArgumentType.getString(ctx, "name"),
                                        ComponentArgument.getComponent(ctx, "display_name")
                                ))
                        )
                );
    }

    public static LiteralArgumentBuilder<CommandSourceStack> makeDeleteCommand() {
        return literal("delete")
                .then(literal("name")
                        .then(argument("name", StringArgumentType.word())
                                .suggests((ctx, builder) -> suggestServerShops(false, builder))
                                .executes(ctx -> deleteServerShop(ctx.getSource(), StringArgumentType.getString(ctx, "name")))
                        )
                )
                .then(literal("id")
                        .then(argument("id", UuidArgument.uuid())
                                .suggests((ctx, builder) -> suggestServerShops(true, builder))
                                .executes(ctx -> deleteServerShop(ctx.getSource(), UuidArgument.getUuid(ctx, "id")))
                        )
                );
    }

    static LiteralArgumentBuilder<CommandSourceStack> makeListCommand() {
        return literal("list")
                .executes(ctx -> listServerShops(ctx.getSource()));
    }

    static LiteralArgumentBuilder<CommandSourceStack> makeDisplayNameCommand(CommandBuildContext buildContext) {
        return literal("display_name")
                .then(argument("name", StringArgumentType.word())
                        .then(argument("new_display", ComponentArgument.textComponent(buildContext))
                                .suggests((ctx, builder) -> suggestServerShops(false, builder))
                                .executes(ctx -> setServerShopDisplayName(
                                        ctx.getSource(),
                                        StringArgumentType.getString(ctx, "name"),
                                        ComponentArgument.getComponent(ctx, "new_display"))
                                )
                        )
                );
    }

    static LiteralArgumentBuilder<CommandSourceStack> makeShowCommand() {
        return literal("show")
                .then(argument("shop_name", StringArgumentType.word())
                        .suggests((ctx, builder) -> suggestServerShops(false, builder))
                        .then(literal("stock")
                                .executes(ctx -> showResourceStore(ctx.getSource(), getShopName(ctx), Shop::getStock))
                        )
                        .then(literal("player_pending")
                                .executes(ctx -> showResourceStore(ctx.getSource(), getShopName(ctx), Shop::getPlayerPendingStore))
                        )
                        .then(literal("payment_received")
                                .executes(ctx -> showResourceStore(ctx.getSource(), getShopName(ctx), Shop::getPaymentReceivedStore))
                        )
                        .then(literal("reserved_for")
                                .then(argument("for", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer forPlayer = EntityArgument.getPlayer(ctx, "for");
                                            return showResourceStore(ctx.getSource(), getShopName(ctx), shop -> shop.getReservedStore(forPlayer.getUUID()));
                                        })
                                )
                        )
                );
    }

    static LiteralArgumentBuilder<CommandSourceStack> makeTradeCommand() {
        return literal("offers")
                .then(argument("shop_name", StringArgumentType.word())
                        .suggests((ctx, builder) -> suggestServerShops(false, builder))
                        .then(literal("add")
                                .then(literal("test")
                                        .executes(ctx -> addTestOffer(ctx.getSource(), getShopName(ctx)))
                                )
                        )
                        .then(literal("list")
                                .executes(ctx -> listOffers(ctx.getSource(), getShopName(ctx)))
                        )
                        .then(literal("show")
                                .then(argument("id", LongArgumentType.longArg())
                                        .executes(ctx -> showOffer(ctx.getSource(), getShopName(ctx), LongArgumentType.getLong(ctx, "id")))
                                )
                        )
                );
    }

    static LiteralArgumentBuilder<CommandSourceStack> makeOpenCommand() {
        return literal("open")
                .then(argument("shop_name", StringArgumentType.word())
                        .suggests((ctx, builder) -> suggestServerShops(false, builder))
                        .executes(ctx -> openServerShop(ctx.getSource(), getShopName(ctx)))
                );
    }

    private static int openServerShop(CommandSourceStack source, String shopName) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        return FTBEconomyAPI.api().getShopManager().getServerShopByName(shopName).map(shop -> {
            ShopBlockEntity.syncToClient(player, shop);
            player.openMenu(new ShopMenuProvider(shop));
            return Command.SINGLE_SUCCESS;
        }).orElseGet(() -> {
            source.sendFailure(Component.literal("unknown shop: " + shopName).withStyle(ChatFormatting.RED));
            return 0;
        });
    }

    private static int listServerShops(CommandSourceStack source) {
        FTBEconomyAPI.api().getShopManager().allServerShops().forEach(shop -> {
            MutableComponent txt = shop.getDisplayName().copy()
                    .withStyle(Style.EMPTY.withHoverEvent(new HoverEvent(
                            HoverEvent.Action.SHOW_TEXT, Component.literal(shop.getOwnerId().toString())
                    )));
            source.sendSuccess(() -> Component.literal("• ").append(txt), false);
        });
        return 1;
    }

    private static int createServerShop(CommandSourceStack source, String shortName, Component displayName) {
        ServerShop serverShop = FTBEconomyAPI.api().getShopManager().createServerShop(shortName, displayName);

        try {
            source.sendSuccess(() -> Component.literal("Server shop created: id = " + serverShop.getOwnerId()), false);
            return Command.SINGLE_SUCCESS;
        } catch (IllegalArgumentException e) {
            source.sendFailure(Component.literal("Can't create server shop: " + e.getMessage()));
            FTBEconomyAPI.api().getShopManager().deleteServerShop(serverShop);
            return 0;
        }
    }

    private static int deleteServerShop(CommandSourceStack source, String name) {
        ShopManager shopManager = FTBEconomyAPI.api().getShopManager();
        shopManager.getServerShopByName(name).ifPresentOrElse(shop -> {
                    shopManager.deleteServerShop(shop);
                    source.sendSuccess(() -> Component.literal("Server shop deleted: id = " + shop.getOwnerId()), false);
                },
                () -> source.sendFailure(Component.literal("Unknown server shop: " + name)));
        return Command.SINGLE_SUCCESS;
    }

    private static int deleteServerShop(CommandSourceStack source, UUID id) {
        ShopManager shopManager = FTBEconomyAPI.api().getShopManager();
        shopManager.getServerShop(id).ifPresentOrElse(shop -> {
                    shopManager.deleteServerShop(shop);
                    source.sendSuccess(() -> Component.literal("Server shop deleted: id = " + shop.getOwnerId()), false);
                },
                () -> source.sendFailure(Component.literal("Unknown server shop: " + id)));
        return 1;
    }

    private static int setServerShopDisplayName(CommandSourceStack source, String name, Component newDisplayName) {
        ShopManager shopManager = FTBEconomyAPI.api().getShopManager();
        shopManager.getServerShopByName(name).ifPresentOrElse(shop -> {
                    shop.setDisplayName(newDisplayName);
                    source.sendSuccess(() -> Component.literal("Server shop display name updated: id = " + shop.getOwnerId()), false);
                },
                () -> source.sendFailure(Component.literal("Unknown server shop: " + name)));
        return Command.SINGLE_SUCCESS;
    }

    private static int showResourceStore(CommandSourceStack source, String shopName, Function<Shop, ResourceStore> storeGetter) throws CommandSyntaxException {
        ServerShop shop = FTBEconomyAPI.api().getShopManager().getServerShopByName(shopName)
                .orElseThrow(() -> UNKNOWN_SHOP.create(shopName));
        FTBEconomyCommands.displayStoreContents(source, storeGetter.apply(shop));

        return 1;
    }

    private static int listOffers(CommandSourceStack source, String shopName) throws CommandSyntaxException {
        ServerShop shop = FTBEconomyAPI.api().getShopManager().getServerShopByName(shopName)
                .orElseThrow(() -> UNKNOWN_SHOP.create(shopName));
        FTBEconomyCommands.displayOffers(source, shop,
                offer -> "/ftbeconomy server-shop offers \"" + shopName + "\" show " + offer.getOfferId()
        );

        return 1;
    }

    private static int showOffer(CommandSourceStack source, String shopName, long offerId) throws CommandSyntaxException {
        ServerShop shop = FTBEconomyAPI.api().getShopManager().getServerShopByName(shopName)
                .orElseThrow(() -> UNKNOWN_SHOP.create(shopName));
        shop.getOfferById(offerId).ifPresentOrElse(
                offer -> offer.getDisplayStrings(true).forEach(c -> source.sendSuccess(() -> c, false)),
                () -> source.sendFailure(Component.literal("No such offer: " + offerId))
        );

        return 1;
    }

    private static int addTestOffer(CommandSourceStack source, String shopName) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();

        ItemTradeResource main = new ItemTradeResource(player.getMainHandItem());
        TradeResourceBundle offering = TradeResourceBundle.of(
                new Shipment(main, player.getMainHandItem().getCount())
        );

        ItemTradeResource off = new ItemTradeResource(player.getOffhandItem());
        TradeResourceBundle asking = TradeResourceBundle.of(
                new Shipment(off, player.getOffhandItem().getCount())
        );

        ServerShop shop = FTBEconomyAPI.api().getShopManager().getServerShopByName(shopName)
                .orElseThrow(() -> UNKNOWN_SHOP.create(shopName));

        shop.addOffer(TradeOffer.create(shop, offering, asking)).ifPresentOrElse(
                offer -> source.sendSuccess(() -> Component.translatable("ftbeconomy.commands.added_trade_offer", offer.getOfferId()), false),
                () -> source.sendFailure(Component.translatable("ftbeconomy.commands.could_not_add_trade_offer"))
        );

        return 1;
    }

    private static CompletableFuture<Suggestions> suggestServerShops(boolean byId, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(ShopManagerImpl.INSTANCE.allServerShopNames(byId), builder);
    }

    private static String getShopName(CommandContext<CommandSourceStack> ctx) {
        return StringArgumentType.getString(ctx, "shop_name");
    }

    private record ShopMenuProvider(ServerShop shop) implements MenuProvider {
        @Override
        public Component getDisplayName() {
            return Component.translatable("ftbeconomy.misc.server_shop");
        }

        @Override
        public AbstractContainerMenu createMenu(int windowId, Inventory inv, Player player) {
            return new ShopMenu(windowId, inv, AbstractEconomyMenu.Source.command(), shop);
        }

        @Override
        public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
            ShopMenu.writeMenuData(buffer, AbstractEconomyMenu.Source.command(), Optional.of(shop));
        }
    }
}
