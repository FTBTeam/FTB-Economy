package dev.ftb.mods.ftbeconomy.commands;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class AccountCommands {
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
