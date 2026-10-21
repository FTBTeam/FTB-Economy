package dev.ftb.mods.ftbeconomy.client;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop.StoreType;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.net.SyncTradeOffersMessage;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;
import dev.ftb.mods.ftbeconomy.api.shop.RestockRule;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import java.util.*;

/**
 * Tracks resource stores/offers/basket contents which have been sync'd from the server to this client.
 */
public class SyncedResources {
    private static final Map<StoreType, ResourceStore> stores = new EnumMap<>(StoreType.class);
    private static final Long2ObjectMap<TradeOffer> offers = new Long2ObjectOpenHashMap<>();
    private static final Map<TradeOffer, PurchasingAgent.BasketEntry> basket = new Object2ObjectOpenHashMap<>();
    private static final Map<TradeResource, RestockRule> restockRules = new HashMap<>();
    private static long playerBalance;

    public static ResourceStore getStore(StoreType storeType) {
        return stores.computeIfAbsent(storeType, k -> new ResourceStoreImpl(storeType));
    }

    public static Long2ObjectMap<TradeOffer> getOffers() {
        return offers;
    }

    public static Map<TradeOffer, PurchasingAgent.BasketEntry> getBasket() {
        return basket;
    }

    public static long getPlayerBalance() {
        return playerBalance;
    }

    public static Collection<RestockRule> getRestockRules() {
        return restockRules.values();
    }

    public static void clear() {
        stores.clear();
        offers.clear();
        basket.clear();
    }

    public static void updateOffers(Collection<? extends TradeOffer> newOffers, SyncTradeOffersMessage.SyncOp op) {
        switch (op) {
            case REPLACE_ALL -> {
                offers.clear();
                newOffers.forEach(o -> offers.put(o.getOfferId(), o));
            }
            case UPDATE -> newOffers.forEach(o -> offers.put(o.getOfferId(), o));
            case REMOVE -> newOffers.forEach(o -> offers.remove(o.getOfferId()));
        }
    }

    public static void updateBasket(Map<? extends TradeOffer, PurchasingAgent.BasketEntry> shoppingBasket) {
        basket.clear();
        basket.putAll(shoppingBasket);
    }

    public static void updatePlayerBalance(long playerBalance) {
        SyncedResources.playerBalance = playerBalance;
    }

    public static void syncRules(Collection<RestockRule> rules) {
        restockRules.clear();
        rules.forEach(rule -> restockRules.put(rule.resource(), rule));
    }
}
