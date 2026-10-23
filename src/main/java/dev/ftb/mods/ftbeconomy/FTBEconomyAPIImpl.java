package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.account.AccountManagerImpl;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.account.AccountManager;
import dev.ftb.mods.ftbeconomy.api.resource.*;
import dev.ftb.mods.ftbeconomy.api.shop.*;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;
import dev.ftb.mods.ftbeconomy.resource.StorageSourceSink;
import dev.ftb.mods.ftbeconomy.resource.TradeResourceBundleImpl;
import dev.ftb.mods.ftbeconomy.resource.keys.*;
import dev.ftb.mods.ftbeconomy.shop.ShopManagerImpl;
import dev.ftb.mods.ftbeconomy.shop.TradeOfferImpl;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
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
    public SourcesAndSinks sourcesAndSinks() {
        return this;
    }

    @Override
    public PlayerShop getOrCreatePlayerShop(UUID playerId, String playerName) {
        return ShopManagerImpl.INSTANCE.getOrCreatePlayerShop(playerId, playerName);
    }

    @Override
    public PlayerShop getPlayerShop(UUID playerId) {
        return ShopManagerImpl.INSTANCE.getPlayerShop(playerId).orElseThrow();
    }

    @Override
    public TradeResourceBundle makeBundle(Collection<Shipment> shipments) {
        return TradeResourceBundleImpl.create(shipments);
    }

    @NotNull
    @Override
    public PurchasingAgent getPurchasingAgent(UUID playerId) {
        return ShopManagerImpl.INSTANCE.getOrCreatePurchasingAgent(playerId);
    }

    @Override
    public TradeResource makeItemResource(ItemStack stack) {
        return new ItemTradeResource(stack);
    }

    @Override
    public TradeResource makeFluidResource(FluidStack stack) {
        return new FluidTradeResource(stack);
    }

    @Override
    public TradeResource ftbCoinResource() {
        return FTBCoinResource.INSTANCE;
    }

    @Override
    public TradeResource playerXPResource() {
        return PlayerXPResource.INSTANCE;
    }

    @Override
    public TradeResource forgeEnergy() {
        return FETradeResource.INSTANCE;
    }

    @Override
    public ResourceStore createAdhocStore() {
        return new ResourceStoreImpl(Shop.StoreType.ADHOC);
    }

    @Override
    public ResourceStore createAdhocStore(Collection<Shipment> shipments) {
        return new ResourceStoreImpl(Shop.StoreType.ADHOC, shipments);
    }

    @Override
    public TradeOffer makeTradeOffer(TradeOffer.Builder builder) {
        return TradeOfferImpl.createForShop(builder.shop, builder.offering, builder.asking, builder.infiniteOffer, builder.gameStage);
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
