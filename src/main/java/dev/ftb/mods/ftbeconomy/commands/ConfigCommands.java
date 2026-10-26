package dev.ftb.mods.ftbeconomy.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.architectury.networking.NetworkManager;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyClientConfig;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyServerConfig;
import dev.ftb.mods.ftblibrary.net.EditConfigChoicePacket;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class ConfigCommands {
    static LiteralArgumentBuilder<CommandSourceStack> makeConfig() {
        return Commands.literal("config")
                .requires(CommandSourceStack::isPlayer)
                .then(
                        Commands.literal("server")
                                .requires(sourceStack -> sourceStack.isPlayer() && sourceStack.hasPermission(2))
                                .executes(context -> {
                                    NetworkManager.sendToPlayer(context.getSource().getPlayerOrException(), EditConfigChoicePacket.server(FTBEconomyServerConfig.KEY));
                                    return 1;
                                })
                )
                .then(
                        Commands.literal("client")
                                .requires(CommandSourceStack::isPlayer)
                                .executes(context -> {
                                    NetworkManager.sendToPlayer(context.getSource().getPlayerOrException(), EditConfigChoicePacket.client(FTBEconomyClientConfig.KEY));
                                    return 1;
                                })
                )
                .executes(context -> {
                    NetworkManager.sendToPlayer(context.getSource().getPlayerOrException(), EditConfigChoicePacket.choose(FTBEconomyClientConfig.KEY, FTBEconomyServerConfig.KEY, Component.translatable("ftbeconomy")));
                    return 1;
                });
    }
}
