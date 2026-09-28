package dev.ftb.mods.ftbeconomy.shop;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import net.minecraft.Util;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

/**
 * Dummy shop created for sync'd trade offers on the client. <em>Only</em> used to get the displayable name of
 * the shop's owner, via {@link #getDisplayName()}.
 */
public class DummyClientShop implements Shop {
    private final String name;

    public DummyClientShop(String name) {
        this.name = name;
    }

    @Override
    public UUID getOwnerId() {
        return Util.NIL_UUID;
    }

    @Override
    public String getDisplayName() {
        return name;
    }

    @Override
    public boolean isServerShop() {
        return false;
    }

    @Override
    public Collection<? extends TradeOffer> allOffers() {
        return List.of();
    }

    @Override
    public Optional<? extends TradeOffer> getOfferById(long offerId) {
        return Optional.empty();
    }

    @Override
    public Set<TradeOffer> getTradesOffering(TradeResourceKey resource) {
        return Set.of();
    }

    @Override
    public Collection<TradeOffer> getTradesAsking(TradeResourceKey resource) {
        return Set.of();
    }

    @Override
    public boolean withdrawOffer(TradeOffer offer, boolean ejectUnusedStock) {
        return false;
    }

    @Override
    public Optional<TradeOffer> addOffer(TradeResourceBundle offering, TradeResourceBundle asking) {
        return Optional.empty();
    }

    @Override
    public ResourceStore getStock() {
        return null;
    }

    @Override
    public ResourceStore getPaymentReceivedStore() {
        return null;
    }

    @Override
    public ResourceStore getPlayerPendingStore() {
        return null;
    }

    @Override
    public ResourceStore getReservedStore(UUID playerId) {
        return null;
    }

    @Override
    public Map<UUID, ResourceStore> getReservedStore() {
        return Map.of();
    }

    @Override
    public boolean ejectUnusedStock() {
        return false;
    }

    @Override
    public void addObservingPlayer(ServerPlayer player, StoreType type) {
    }

    @Override
    public void removeObservingPlayer(ServerPlayer player, StoreType type) {
    }
}
