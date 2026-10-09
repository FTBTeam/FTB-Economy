package dev.ftb.mods.ftbeconomy.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class AccountCommands {
    static LiteralArgumentBuilder<CommandSourceStack> makeAccountBalanceCommands() {
        return literal("balance")
                .then(literal("get")
                        .then(argument("player", EntityArgument.player())
                                .executes(ctx -> showBalance(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))
                        )
                )
                .then(literal("add")
                        .requires(source -> source.hasPermission(2))
                        .then(argument("player", EntityArgument.player())
                                .then(argument("amount", LongArgumentType.longArg(0))
                                        .executes(ctx -> addFunds(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), LongArgumentType.getLong(ctx, "amount")))
                                )
                        )
                )
                .then(literal("remove")
                        .requires(source -> source.hasPermission(2))
                        .then(argument("player", EntityArgument.player())
                                .then(argument("amount", LongArgumentType.longArg(0))
                                        .executes(ctx -> removeFunds(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), LongArgumentType.getLong(ctx, "amount")))
                                )
                        )
                )
                .then(literal("set")
                        .requires(source -> source.hasPermission(2))
                        .then(argument("player", EntityArgument.player())
                                .then(argument("amount", LongArgumentType.longArg(0))
                                        .executes(ctx -> setBalance(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), LongArgumentType.getLong(ctx, "amount")))
                                )
                        )
                );
    }

    static LiteralArgumentBuilder<CommandSourceStack> makeAddStockCommands() {
        return literal("add_to_stock")
                .then(argument("player", EntityArgument.player())
                        .then(argument("amount", LongArgumentType.longArg(0))
                                .executes(ctx -> transferToFromStock(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), LongArgumentType.getLong(ctx, "amount")))
                        )
                );

    }

    private static int transferToFromStock(CommandSourceStack source, ServerPlayer player, long amount) {
        if (amount > 0L) {
            if (FTBEconomyAPI.api().getAccountManager().getOrCreatePlayerAccount(player).withdrawFunds(amount)
                    && Shop.forPlayer(player).getStock().adjustStock(FTBEconomyAPI.api().ftbCoinResource(), amount))
            {
                source.sendSuccess(() -> Component.literal(String.format("moved %d from player to %s's shop stock", amount, player.getScoreboardName())), false);
                return Command.SINGLE_SUCCESS;
            }
        } else if (amount < 0L) {
            if (Shop.forPlayer(player).getStock().adjustStock(FTBEconomyAPI.api().ftbCoinResource(), -amount)
                    && FTBEconomyAPI.api().getAccountManager().getOrCreatePlayerAccount(player).depositFunds(amount))
            {
                source.sendSuccess(() -> Component.literal(String.format("moved %d to player from %s's shop stock", amount, player.getScoreboardName())), false);
                return Command.SINGLE_SUCCESS;
            }
        }

        source.sendFailure(Component.literal("can't transfer funds between player and shop stock!"));

        return 0;
    }

    public static int showBalance(CommandSourceStack source, ServerPlayer player) {
        long balance = FTBEconomyAPI.api().getBalance(player);

        source.sendSuccess(() -> Component.literal("balance: " + balance), false);

        return 1;
    }

    public static int addFunds(CommandSourceStack source, ServerPlayer player, long amount) {
        PlayerAccount account = FTBEconomyAPI.api().getAccountManager().getOrCreatePlayerAccount(player);

        if (account.depositFunds(amount)) {
            source.sendSuccess(() -> Component.literal("added funds: " + amount), false);
            return 1;
        } else {
            source.sendFailure(Component.literal("could not add funds: " + amount));
            return 0;
        }
    }

    public static int removeFunds(CommandSourceStack source, ServerPlayer player, long amount) {
        PlayerAccount account = FTBEconomyAPI.api().getAccountManager().getOrCreatePlayerAccount(player);

        if (account.withdrawFunds(amount)) {
            source.sendSuccess(() -> Component.literal("removed funds: " + amount), false);
            return 1;
        } else {
            source.sendFailure(Component.literal("could not remove funds: " + amount));
            return 0;
        }
    }

    public static int setBalance(CommandSourceStack source, ServerPlayer player, long amount) {
        PlayerAccount account = FTBEconomyAPI.api().getAccountManager().getOrCreatePlayerAccount(player);

        long toAdd = amount - account.getBalance();
        if (toAdd > 0 && account.depositFunds(toAdd)) {
            source.sendSuccess(() -> Component.literal("added funds: " + toAdd), false);
            return 1;
        } else if (toAdd < 0 && account.withdrawFunds(-toAdd)) {
            source.sendSuccess(() -> Component.literal("removed funds: " + -toAdd), false);
            return 1;
        } else {
            source.sendFailure(Component.literal("could not set funds to: " + amount));
            return 0;
        }
    }
}
