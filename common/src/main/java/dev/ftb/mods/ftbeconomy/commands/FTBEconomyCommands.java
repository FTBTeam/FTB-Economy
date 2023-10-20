package dev.ftb.mods.ftbeconomy.commands;

import com.mojang.brigadier.CommandDispatcher;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import static net.minecraft.commands.Commands.literal;

public class FTBEconomyCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext commandBuildContext, Commands.CommandSelection selection) {
        dispatcher.register(literal(FTBEconomy.MOD_ID)
                .then(literal("playeraccount")
                        .then(AccountCommands.makeAccountBalanceCommands())
                )
                .then(literal("shop")
                        .then(ShopCommands.makeShowCommands())
                        .then(ShopCommands.makeTradeCommands())
                )
        );
    }

    static void headerLine(CommandSourceStack source, MutableComponent line) {
        source.sendSuccess(() -> line.withStyle(ChatFormatting.UNDERLINE, ChatFormatting.YELLOW), false);
    }
}
