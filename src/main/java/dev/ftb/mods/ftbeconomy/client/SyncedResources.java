package dev.ftb.mods.ftbeconomy.client;

import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.RestockRule;
import dev.ftb.mods.ftbeconomy.api.shop.Shop.StoreType;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.net.SyncTradeOffersMessage;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.network.chat.Component;

import java.util.*;

/**
 * Tracks resource stores/offers/basket contents which have been sync'd from the server to this client.
 */
public class SyncedResources {
    private static final Map<StoreType, ResourceStore> stores = new EnumMap<>(StoreType.class);
    private static final Long2ObjectMap<TradeOffer> currentShopOffers = new Long2ObjectOpenHashMap<>();
    private static final Long2ObjectMap<TradeOffer> allServerShopOffers = new Long2ObjectOpenHashMap<>();
    private static final Map<TradeOffer, PurchasingAgent.BasketEntry> basket = new Object2ObjectOpenHashMap<>();
    private static final Map<TradeResource, RestockRule> restockRules = new HashMap<>();
    private static final Map<UUID, Component> serverShopNames = new HashMap<>();
    private static long playerBalance;

    public static ResourceStore getStore(StoreType storeType) {
        return stores.computeIfAbsent(storeType, k -> new ResourceStoreImpl(storeType));
    }

    /**
     * @return offers for the shop which was most recently opened on the client
     */
    public static Collection<TradeOffer> getCurrentShopOffers() {
        return currentShopOffers.values();
    }

    /**
     * @return all offers in all server shops; needed for JEI recipe display
     */
    public static Collection<TradeOffer> getAllServerShopOffers() {
        return allServerShopOffers.values();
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
        currentShopOffers.clear();
        allServerShopOffers.clear();
        basket.clear();
    }

    public static void updateOffers(Collection<? extends TradeOffer> newOffers, SyncTradeOffersMessage.SyncOp op, boolean serverShop) {
        Long2ObjectMap<TradeOffer> target = serverShop ? allServerShopOffers : currentShopOffers;
        switch (op) {
            case REPLACE_ALL -> {
                target.clear();
                newOffers.forEach(offer -> target.put(offer.getOfferId(), offer));
            }
            case UPDATE -> newOffers.forEach(offer -> target.put(offer.getOfferId(), offer));
            case REMOVE -> newOffers.forEach(offer -> target.remove(offer.getOfferId()));
        }
        if (serverShop) {
            ServerShopTradeOfferCache.INSTANCE.clear();
        }
    }

    public static void syncServerShopTrades(UUID serverShopId) {
        currentShopOffers.clear();
        for (TradeOffer offer : allServerShopOffers.values()) {
            if (offer.getShopId().equals(serverShopId)) {
                currentShopOffers.put(offer.getOfferId(), offer);
            }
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

    public static Component getServerShopName(UUID shopId) {
        return serverShopNames.getOrDefault(shopId, Component.literal("<unknown shop>"));
    }

    public static void updateServerNames(Map<UUID, Component> recs, SyncTradeOffersMessage.SyncOp op) {
        switch (op) {
            case REPLACE_ALL -> {
                serverShopNames.clear();
                serverShopNames.putAll(recs);
            }
            case UPDATE -> serverShopNames.putAll(recs);
            case REMOVE -> recs.keySet().forEach(serverShopNames::remove);
        }
    }
}
