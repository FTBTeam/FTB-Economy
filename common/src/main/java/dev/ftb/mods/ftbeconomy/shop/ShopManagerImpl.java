package dev.ftb.mods.ftbeconomy.shop;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.shop.*;
import dev.ftb.mods.ftbeconomy.impl.FTBEconomyAPIImpl;
import dev.ftb.mods.ftbeconomy.util.FileLoader;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.Util;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

public enum ShopManagerImpl implements ShopManager {
    INSTANCE;

    private final Map<UUID, PlayerShopImpl> playerShops = new Object2ObjectOpenHashMap<>();
    private final Map<UUID, ServerShopImpl> serverShops = new Object2ObjectOpenHashMap<>();
    private final Map<UUID, PurchasingAgentImpl> agents = new Object2ObjectOpenHashMap<>();
    private final Map<String, ServerShopImpl> byName = new Object2ObjectOpenHashMap<>();
    private final Map<Long,TradeOffer> globalOfferMap = new Long2ObjectOpenHashMap<>();

    @Override
    public Optional<PlayerShop> getPlayerShop(UUID playerId) {
        return Optional.ofNullable(playerShops.get(playerId));
    }

    @Override
    public Optional<ServerShop> getServerShop(UUID shopId) {
        return Optional.ofNullable(serverShops.get(shopId));
    }

    @Override
    public Optional<ServerShop> getServerShopByName(String shopName) {
        return Optional.ofNullable(byName.get(shopName));
    }

    @Override
    @NotNull
    public PlayerShop getOrCreatePlayerShop(UUID playerId) {
        return getOrCreateShop(playerId, playerShops, PlayerShopImpl::new);
    }

    @Override
    @NotNull
    public ServerShop getOrCreateServerShop(UUID shopId) {
        return getOrCreateShop(shopId, serverShops, ServerShopImpl::new);
    }

    @Override
    public boolean deleteServerShop(ServerShop serverShop) {
        UUID id = serverShop.getOwnerId();
        if (serverShops.containsKey(id)) {
            serverShops.get(id).onDeleted();
            serverShops.remove(id);
            byName.remove(serverShop.getDisplayName());
            return true;
        }
        return false;
    }

    @Override
    public Collection<PlayerShop> allPlayerShops() {
        return Collections.unmodifiableCollection(playerShops.values());
    }

    @Override
    public Collection<ServerShop> allServerShops() {
        return Collections.unmodifiableCollection(serverShops.values());
    }

    @Override
    public Optional<TradeOffer> getOfferById(long offerId) {
        return Optional.ofNullable(globalOfferMap.get(offerId));
    }

    private <T extends AbstractShop> T getOrCreateShop(UUID shopId, Map<UUID,T> map, Function<UUID,T> factory) {
        T shop = map.get(shopId);
        if (shop == null) {
            T newShop = factory.apply(shopId);
            map.put(shopId, newShop);
            newShop.needSave();
            return newShop;
        } else {
            return shop;
        }
    }

    public PurchasingAgent getOrCreatePurchasingAgent(UUID playerId) {
        return agents.computeIfAbsent(playerId, k -> new PurchasingAgentImpl(playerId));
    }

    Path getPath() {
        //noinspection resource
        return FTBEconomyAPIImpl.INSTANCE.getServer().orElseThrow()
                .getWorldPath(FTBEconomy.ECONOMY_DIR).resolve("shops");
    }

    public void loadShops() {
        // order is important here: load player & server shops first, then build global offers, then load basket data

        playerShops.clear();
        Path playerDir = getPath().resolve(PlayerShopImpl.PLAYER_PATH);
        FileLoader.loadSNBTFiles(playerDir, playerShops, PlayerShopImpl::fromNBT);

        serverShops.clear();
        byName.clear();
        Path serverDir = getPath().resolve(ServerShopImpl.SERVER_PATH);
        FileLoader.loadSNBTFiles(serverDir, serverShops, ServerShopImpl::fromNBT);
        serverShops.values().forEach(shop -> byName.put(shop.getDisplayName(), shop));

        globalOfferMap.clear();
        playerShops.values().forEach(shop -> shop.allOffers()
                .forEach(offer -> globalOfferMap.put(offer.getOfferId(), offer)));
        serverShops.values().forEach(shop -> shop.allOffers()
                .forEach(offer -> globalOfferMap.put(offer.getOfferId(), offer)));

        agents.clear();
        Path agentsDir = getPath().resolve(PurchasingAgentImpl.AGENT_PATH);
        FileLoader.loadSNBTFiles(agentsDir, agents, PurchasingAgentImpl::fromNBT);
    }

    public void saveShops() {
        playerShops.values().forEach(AbstractShop::saveIfNeeded);
        serverShops.values().forEach(AbstractShop::saveIfNeeded);
        agents.values().forEach(PurchasingAgentImpl::saveIfNeeded);
    }

    public void updateServerShopName(ServerShopImpl shop, String newName) {
        if (byName.containsKey(newName)) {
            throw new IllegalArgumentException("Name " + newName + " already in use!");
        }
        byName.put(newName, shop);
    }

    public void onOfferAdded(TradeOffer tradeOffer) {
        globalOfferMap.put(tradeOffer.getOfferId(), tradeOffer);
    }

    public void onOfferWithdrawn(TradeOffer offer) {
        agents.values().forEach(agent -> agent.removeFromBasket(offer));
        globalOfferMap.remove(offer.getOfferId());
    }

    public void tickShops(MinecraftServer server) {
        // TODO sort out timings for each housekeeping task here
//        if (server.getTickCount() % 1200 == 0) {
        if (server.getTickCount() % 20 == 0) {
            // check for server shop restock once each minute
            serverShops.values().forEach(ServerShopImpl::runRestockRules);
            // check for shopping basket expiry
            checkForBasketExpiry();
            // try to deliver any pending resources to players
            deliverPendingResources(server);
        }
    }

    private void deliverPendingResources(MinecraftServer server) {
        playerShops.values().forEach(shop -> shop.tryDeliverPendingResources(server));
    }

    private void checkForBasketExpiry() {
        long now = Util.getEpochMillis();
        agents.values().forEach(agent -> agent.expireShoppingBasket(now));
    }

    public Collection<String> allServerShopNames(boolean ids) {
        return ids ?
                serverShops.keySet().stream().map(UUID::toString).sorted().toList() :
                byName.keySet().stream().map(s -> "\"" + s + "\"").sorted().toList();
    }
}
