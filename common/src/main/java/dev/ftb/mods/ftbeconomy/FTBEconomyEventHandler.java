package dev.ftb.mods.ftbeconomy;

import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.ftb.mods.ftbeconomy.account.AccountManagerImpl;
import dev.ftb.mods.ftbeconomy.commands.FTBEconomyCommands;
import dev.ftb.mods.ftbeconomy.impl.FTBEconomyAPIImpl;
import dev.ftb.mods.ftbeconomy.shop.ShopManagerImpl;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

public class FTBEconomyEventHandler {
    public static void init() {
        LifecycleEvent.SERVER_STARTING.register(FTBEconomyEventHandler::onServerStarting);
        LifecycleEvent.SERVER_STOPPING.register(FTBEconomyEventHandler::onServerStopping);
        LifecycleEvent.SERVER_LEVEL_SAVE.register(FTBEconomyEventHandler::onLevelSave);

        CommandRegistrationEvent.EVENT.register(FTBEconomyCommands::register);
    }

    private static void onServerStarting(MinecraftServer server) {
        FTBEconomyAPIImpl.INSTANCE.setServer(server);

        AccountManagerImpl.INSTANCE.loadAccounts();
        ShopManagerImpl.INSTANCE.loadShops();
    }

    private static void onServerStopping(MinecraftServer server) {
        FTBEconomyAPIImpl.INSTANCE.setServer(null);
    }

    private static void onLevelSave(ServerLevel serverLevel) {
        AccountManagerImpl.INSTANCE.saveAccounts();
        ShopManagerImpl.INSTANCE.saveShops();
    }
}
