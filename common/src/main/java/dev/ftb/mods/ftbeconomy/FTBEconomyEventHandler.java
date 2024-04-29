package dev.ftb.mods.ftbeconomy;

import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.TickEvent;
import dev.ftb.mods.ftbeconomy.account.AccountManagerImpl;
import dev.ftb.mods.ftbeconomy.api.event.TradeOfferEvent;
import dev.ftb.mods.ftbeconomy.commands.FTBEconomyCommands;
import dev.ftb.mods.ftbeconomy.impl.FTBEconomyAPIImpl;
import dev.ftb.mods.ftbeconomy.resource.ResourceSyncTracker;
import dev.ftb.mods.ftbeconomy.shop.ShopManagerImpl;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

public class FTBEconomyEventHandler {
    public static void init() {
        LifecycleEvent.SERVER_STARTING.register(FTBEconomyEventHandler::onServerStarting);
        LifecycleEvent.SERVER_STOPPED.register(FTBEconomyEventHandler::onServerStopped);
        LifecycleEvent.SERVER_LEVEL_SAVE.register(FTBEconomyEventHandler::onLevelSave);
        TickEvent.SERVER_POST.register(FTBEconomyEventHandler::onServerTickPost);

        CommandRegistrationEvent.EVENT.register(FTBEconomyCommands::register);

        TradeOfferEvent.TRADE_OFFER_ADDED_POST.register(ShopManagerImpl.INSTANCE::onOfferAdded);
        TradeOfferEvent.TRADE_OFFER_WITHDRAWN.register(ShopManagerImpl.INSTANCE::onOfferWithdrawn);
    }

    private static void onServerStarting(MinecraftServer server) {
        FTBEconomyAPIImpl.INSTANCE.setServer(server);

        AccountManagerImpl.INSTANCE.loadAccounts();
        ShopManagerImpl.INSTANCE.loadShops();
    }

    private static void onServerStopped(MinecraftServer server) {
        FTBEconomyAPIImpl.INSTANCE.setServer(null);
    }

    private static void onLevelSave(ServerLevel serverLevel) {
        AccountManagerImpl.INSTANCE.saveAccounts();
        ShopManagerImpl.INSTANCE.saveShops();
    }

    private static void onServerTickPost(MinecraftServer server) {
        ShopManagerImpl.INSTANCE.tickShops(server);
        ResourceSyncTracker.INSTANCE.syncPending();
    }
}
