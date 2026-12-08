package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.account.AccountManagerImpl;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyRegistries;
import dev.ftb.mods.ftbeconomy.api.shop.ShopManager;
import dev.ftb.mods.ftbeconomy.commands.FTBEconomyCommands;
import dev.ftb.mods.ftbeconomy.net.FTBEconomyNet;
import dev.ftb.mods.ftbeconomy.net.SyncPlayerBalanceMessage;
import dev.ftb.mods.ftbeconomy.net.SyncServerShopNamesMessage;
import dev.ftb.mods.ftbeconomy.net.SyncTradeOffersMessage;
import dev.ftb.mods.ftbeconomy.registry.ModBlockEntities;
import dev.ftb.mods.ftbeconomy.resource.ResourceSyncTracker;
import dev.ftb.mods.ftbeconomy.shop.ShopManagerImpl;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.NewRegistryEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FTBEconomyEventHandler {
    public static void init(IEventBus modBus) {
        IEventBus bus = NeoForge.EVENT_BUS;

        modBus.addListener(FTBEconomyNet::register);
        modBus.addListener(FTBEconomyEventHandler::newRegistries);
        modBus.addListener(FTBEconomyEventHandler::initCapabilities);

        bus.addListener(FTBEconomyEventHandler::onServerStarting);
        bus.addListener(FTBEconomyEventHandler::onServerStopped);
        bus.addListener(FTBEconomyEventHandler::onLevelSave);
        bus.addListener(FTBEconomyEventHandler::onServerTickPost);
        bus.addListener(FTBEconomyEventHandler::onPlayerLogin);
        bus.addListener(FTBEconomyCommands::register);
        
        bus.addListener(ShopManagerImpl.INSTANCE::onOfferAdded);
        bus.addListener(ShopManagerImpl.INSTANCE::onOfferUpdated);
        bus.addListener(ShopManagerImpl.INSTANCE::onOfferWithdrawn);
    }

    private static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            FTBEconomyAPI.api().getOrCreatePlayerShop(sp.getUUID(), sp.getScoreboardName());

            PacketDistributor.sendToPlayer(sp, new SyncPlayerBalanceMessage(FTBEconomyAPI.api().getBalance(sp)));
            PacketDistributor.sendToPlayer(sp, new SyncTradeOffersMessage(ShopManagerImpl.INSTANCE.allServerOffers(), SyncTradeOffersMessage.SyncOp.REPLACE_ALL, true));

            Map<UUID, Component> names = new HashMap<>();
            FTBEconomyAPI.api().getShopManager().allServerShops().forEach(shop -> names.put(shop.getOwnerId(), shop.getDisplayName().plainCopy()));
            PacketDistributor.sendToPlayer(sp, new SyncServerShopNamesMessage(names, SyncTradeOffersMessage.SyncOp.REPLACE_ALL));
        }
    }

    private static void newRegistries(NewRegistryEvent event) {
        event.register(FTBEconomyRegistries.TRADE_RESOURCE_TYPE_REGISTRY);
    }

    private static void onServerStarting(ServerStartingEvent event) {
        FTBEconomyAPIImpl.INSTANCE.setServer(event.getServer());

        AccountManagerImpl.INSTANCE.loadAccounts();
        ShopManagerImpl.INSTANCE.loadShops(event.getServer());
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        FTBEconomyAPIImpl.INSTANCE.setServer(null);
    }

    private static void onLevelSave(LevelEvent.Save event) {
        AccountManagerImpl.INSTANCE.saveAccounts();
        ShopManagerImpl.INSTANCE.saveShops(event.getLevel().registryAccess());
    }

    private static void onServerTickPost(ServerTickEvent.Post event) {
        ShopManagerImpl.INSTANCE.tickShops(event.getServer());
        ResourceSyncTracker.INSTANCE.syncPending();
    }

    private static void initCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.RECEIVING_STATION.get(),
                (be, side) -> be.getStockItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.RECEIVING_STATION.get(),
                (be, side) -> be.getStockFluidHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.RECEIVING_STATION.get(),
                (be, side) -> be.getStockEnergyHandler());

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.STOCK_MANAGER.get(),
                (be, side) -> be.getStockItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.STOCK_MANAGER.get(),
                (be, side) -> be.getStockFluidHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.STOCK_MANAGER.get(),
                (be, side) -> be.getStockEnergyHandler());
    }

}
