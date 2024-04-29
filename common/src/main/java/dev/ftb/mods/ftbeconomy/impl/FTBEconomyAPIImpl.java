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
    public ResourceSource shopStockSource(Shop shop) {
        return new StorageSourceSink(shop.getStock());
    }

    @Override
    public ResourceSource shopPaymentReceivedSource(Shop shop) {
        return new StorageSourceSink(shop.getPaymentReceivedStore());
    }

    @Override
    public ResourceSource shopPlayerPendingSource(Shop shop) {
        return new StorageSourceSink(shop.getPlayerPendingStore());
    }

    @Override
    public ResourceSource shopReservedSource(Shop shop, UUID reservedForId) {
        return new StorageSourceSink(shop.getReservedStore(reservedForId));
    }

    @Override
    public ResourceSink shopStockSink(Shop shop) {
        return new StorageSourceSink(shop.getStock());
    }

    @Override
    public ResourceSink shopPaymentReceivedSink(Shop shop) {
        return new StorageSourceSink(shop.getPaymentReceivedStore());
    }

    @Override
    public ResourceSink shopPlayerPendingSink(Shop shop) {
        return new StorageSourceSink(shop.getPlayerPendingStore());
    }

    @Override
    public ResourceSink shopReservedSink(Shop shop, UUID reservedForId) {
        return new StorageSourceSink(shop.getReservedStore(reservedForId));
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
