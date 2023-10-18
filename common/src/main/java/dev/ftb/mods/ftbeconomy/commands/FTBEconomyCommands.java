package dev.ftb.mods.ftbeconomy.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class FTBEconomyCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext commandBuildContext, Commands.CommandSelection selection) {
        dispatcher.register(literal(FTBEconomy.MOD_ID)
                .then(literal("playeraccount")
                        .then(makeAccountBalanceCommands())
                )
        );
    }

    private static LiteralArgumentBuilder<CommandSourceStack> makeAccountBalanceCommands() {
        return literal("balance")
                .then(literal("get")
                        .then(argument("player", EntityArgument.player())
                                .executes(ctx -> AccountCommands.showBalance(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))
                        )
                )
                .then(literal("add")
                        .requires(source -> source.hasPermission(2))
                        .then(argument("player", EntityArgument.player())
                                .then(argument("amount", LongArgumentType.longArg(0))
                                        .executes(ctx -> AccountCommands.addFunds(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), LongArgumentType.getLong(ctx, "amount")))
                                )
                        )
                )
                .then(literal("remove")
                        .requires(source -> source.hasPermission(2))
                        .then(argument("player", EntityArgument.player())
                                .then(argument("amount", LongArgumentType.longArg(0))
                                        .executes(ctx -> AccountCommands.removeFunds(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), LongArgumentType.getLong(ctx, "amount")))
                                )
                        )
                )
                .then(literal("set")
                        .requires(source -> source.hasPermission(2))
                        .then(argument("player", EntityArgument.player())
                                .then(argument("amount", LongArgumentType.longArg(0))
                                        .executes(ctx -> AccountCommands.setBalance(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), LongArgumentType.getLong(ctx, "amount")))
                                )
                        )
                );
    }
}
