package dev.ftb.mods.ftbeconomy.impl;

import dev.ftb.mods.ftbeconomy.account.AccountManagerImpl;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.account.AccountManager;
import dev.ftb.mods.ftbeconomy.api.resource.*;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.resource.StorageSourceSink;
import dev.ftb.mods.ftbeconomy.resource.TradeResourceBundleImpl;
import dev.ftb.mods.ftbeconomy.shop.ShopManagerImpl;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.UUID;

public enum FTBEconomyAPIImpl implements FTBEconomyAPI.API, SourcesAndSinks {
    INSTANCE;

    @Override
    public AccountManager getAccountManager() {
        return AccountManagerImpl.INSTANCE;
    }

    @Override
    public TradeResourceTypeRegistry getTradeResourceTypeRegistry() {
        return TradeResourceTypeRegistryImpl.INSTANCE;
    }

    @Override
    public SourcesAndSinks sourcesAndSinks() {
        return this;
    }

    @NotNull
    @Override
    public Shop getOrCreatePlayerShop(UUID playerId) {
        return ShopManagerImpl.INSTANCE.getOrCreatePlayerShop(playerId);
    }

    @Override
    public TradeResourceBundle makeBundle(Collection<Shipment<?>> shipments) {
        return new TradeResourceBundleImpl(shipments);
    }

    @NotNull
    @Override
    public PurchasingAgent getPurchasingAgent(UUID playerId) {
        return ShopManagerImpl.INSTANCE.getOrCreatePurchasingAgent(playerId);
    }

    /*---------------------------------
     * Sources and sinks
     */

    @Override
    public ResourceSource shopStockSource(UUID playerId) {
        return new StorageSourceSink(shop(playerId).getStock());
    }

    @Override
    public ResourceSource shopPaymentReceivedSource(UUID playerId) {
        return new StorageSourceSink(shop(playerId).getPaymentReceivedStore());
    }

    @Override
    public ResourceSource shopPlayerPendingSource(UUID playerId) {
        return new StorageSourceSink(shop(playerId).getPlayerPendingStore());
    }

    @Override
    public ResourceSink shopStockSink(UUID playerId) {
        return new StorageSourceSink(shop(playerId).getStock());
    }

    @Override
    public ResourceSink shopPaymentReceivedSink(UUID playerId) {
        return new StorageSourceSink(shop(playerId).getPaymentReceivedStore());
    }

    @Override
    public ResourceSink shopPlayerPendingSink(UUID playerId) {
        return new StorageSourceSink(shop(playerId).getPlayerPendingStore());
    }

    @NotNull
    private static Shop shop(UUID playerId) {
        return FTBEconomyAPI.api().getOrCreatePlayerShop(playerId);
    }
}
