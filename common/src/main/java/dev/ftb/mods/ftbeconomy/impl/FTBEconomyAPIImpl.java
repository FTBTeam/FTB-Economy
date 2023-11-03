package dev.ftb.mods.ftbeconomy.impl;

import dev.ftb.mods.ftbeconomy.account.AccountManagerImpl;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.account.AccountManager;
import dev.ftb.mods.ftbeconomy.api.resource.*;
import dev.ftb.mods.ftbeconomy.api.shop.PlayerShop;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.ShopManager;
import dev.ftb.mods.ftbeconomy.resource.StorageSourceSink;
import dev.ftb.mods.ftbeconomy.resource.TradeResourceBundleImpl;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.PlayerXPResourceKey;
import dev.ftb.mods.ftbeconomy.shop.ShopManagerImpl;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public enum FTBEconomyAPIImpl implements FTBEconomyAPI.API, SourcesAndSinks {
    INSTANCE;

    private MinecraftServer server;

    @Override
    public AccountManager getAccountManager() {
        return AccountManagerImpl.INSTANCE;
    }

    @Override
    public ShopManager getShopManager() {
        return ShopManagerImpl.INSTANCE;
    }

    @Override
    public TradeResourceTypeRegistry getTradeResourceTypeRegistry() {
        return TradeResourceTypeRegistryImpl.INSTANCE;
    }

    @Override
    public SourcesAndSinks sourcesAndSinks() {
        return this;
    }

    @Override
    public PlayerShop getOrCreatePlayerShop(UUID playerId) {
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

    @Override
    public TradeResourceKey<?> makeItemResourceKey(ItemStack stack) {
        return new ItemTradeResourceKey(stack);
    }

    @Override
    public TradeResourceKey<?> ftbCoinResourceKey() {
        return FTBCoinResourceKey.INSTANCE;
    }

    @Override
    public TradeResourceKey<?> playerXPResourceKey() {
        return PlayerXPResourceKey.INSTANCE;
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
    public ResourceSource shopReservedSource(UUID playerId, UUID reservedForId) {
        return new StorageSourceSink(shop(playerId).getReservedStore(reservedForId));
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

    @Override
    public ResourceSink shopReservedSink(UUID playerId, UUID reservedForId) {
        return new StorageSourceSink(shop(playerId).getReservedStore(reservedForId));
    }

    @NotNull
    private static Shop shop(UUID playerId) {
        return FTBEconomyAPI.api().getOrCreatePlayerShop(playerId);
    }

    /*---------------------------------
     * Non-API stuff
     */

    public Optional<MinecraftServer> getServer() {
        return Optional.ofNullable(server);
    }

    public void setServer(MinecraftServer server) {
        if (server != null && this.server != null) {
            throw new IllegalStateException("server already initialised!");
        }
        this.server = server;
    }
}
