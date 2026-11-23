package dev.ftb.mods.ftbeconomy.shop;

import com.mojang.serialization.Codec;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.FTBEconomyAPIImpl;
import dev.ftb.mods.ftbeconomy.api.event.TradeOfferEvent;
import dev.ftb.mods.ftbeconomy.api.shop.*;
import dev.ftb.mods.ftbeconomy.net.SyncTradeOffersMessage;
import dev.ftb.mods.ftbeconomy.util.FileLoader;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public enum ShopManagerImpl implements ShopManager {
    INSTANCE;

    private final Map<UUID, PlayerShopImpl> playerShops = new Object2ObjectOpenHashMap<>();
    private final Map<UUID, ServerShopImpl> serverShops = new Object2ObjectOpenHashMap<>();
    private final Map<UUID, PurchasingAgentImpl> agents = new Object2ObjectOpenHashMap<>();
    private final Map<String, ServerShopImpl> byShortName = new Object2ObjectOpenHashMap<>();
    private final Map<Long, TradeOffer> globalOfferMap = new Long2ObjectOpenHashMap<>();

    public static <T extends AbstractShop> T deserialize(Tag tag, Codec<T> codec, HolderLookup.Provider registryAccess) {
        return codec.parse(registryAccess.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow();
    }

    @Override
    public Optional<Shop> getShop(UUID shopId) {
        Shop shop = playerShops.get(shopId);
        if (shop == null) {
            shop = serverShops.get(shopId);
        }
        return Optional.ofNullable(shop);
    }

    @Override
    public Optional<PlayerShop> getPlayerShop(UUID playerId) {
        return Optional.ofNullable(playerShops.get(playerId));
    }

    @Override
    public Optional<ServerShop> getServerShop(UUID shopId) {
        return Optional.ofNullable(serverShops.get(shopId));
    }

    @Override
    public Optional<ServerShop> getServerShopByName(String shortName) {
        return Optional.ofNullable(byShortName.get(shortName));
    }

    @Override
    @NotNull
    public PlayerShop getOrCreatePlayerShop(UUID playerId, String playerName) {
        return getPlayerShop(playerId).orElseGet(() -> {
            PlayerShopImpl shop = new PlayerShopImpl(playerId, Component.translatable("ftbeconomy.misc.player_shop", playerName));
            playerShops.put(playerId, shop);
            shop.needSave();
            return shop;
        });
    }

    @Override
    @NotNull
    public ServerShop createServerShop(String shortName, Component displayName) {
        if (byShortName.containsKey(shortName)) {
            throw new IllegalArgumentException("server shop with shortname '" + shortName + "' already exists!");
        }
        var shop = new ServerShopImpl(UUID.randomUUID(), shortName, displayName);
        shop.needSave();
        serverShops.put(shop.getOwnerId(), shop);
        byShortName.put(shortName, shop);

        return shop;
    }

    @Override
    public boolean deleteServerShop(ServerShop serverShop) {
        UUID id = serverShop.getOwnerId();
        if (serverShops.containsKey(id)) {
            serverShops.get(id).onDeleted();
            serverShops.remove(id);
            byShortName.remove(serverShop.getShortName());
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

    public PurchasingAgent getOrCreatePurchasingAgent(UUID playerId) {
        return agents.computeIfAbsent(playerId, k -> new PurchasingAgentImpl(playerId));
    }

    Path getPath() {
        //noinspection resource
        return FTBEconomyAPIImpl.INSTANCE.getServer().orElseThrow()
                .getWorldPath(FTBEconomy.ECONOMY_DIR).resolve("shops");
    }

    public void loadShops(MinecraftServer server) {
        // order is important here: load player & server shops first, then build global offers, then load basket data

        playerShops.clear();
        Path playerDir = getPath().resolve(PlayerShopImpl.PLAYER_PATH);
        FileLoader.loadSNBTFiles(playerDir, playerShops, (tag, registryAccess) ->
                deserialize(tag, PlayerShopImpl.CODEC, registryAccess), server.registryAccess());

        serverShops.clear();
        byShortName.clear();
        Path serverDir = getPath().resolve(ServerShopImpl.SERVER_PATH);
        FileLoader.loadSNBTFiles(serverDir, serverShops, (tag, registryAccess) ->
                deserialize(tag, ServerShopImpl.CODEC, registryAccess), server.registryAccess());
        serverShops.values().forEach(shop -> byShortName.put(shop.getShortName(), shop));

        globalOfferMap.clear();
        playerShops.values().forEach(shop -> shop.allOffers()
                .forEach(offer -> globalOfferMap.put(offer.getOfferId(), offer)));
        serverShops.values().forEach(shop -> shop.allOffers()
                .forEach(offer -> globalOfferMap.put(offer.getOfferId(), offer)));

        agents.clear();
        Path agentsDir = getPath().resolve(PurchasingAgentImpl.AGENT_PATH);
        FileLoader.loadSNBTFiles(agentsDir, agents, PurchasingAgentImpl::fromNBT, server.registryAccess());
    }

    public void saveShops(HolderLookup.Provider registryAccess) {
        playerShops.values().forEach(s -> s.saveIfNeeded(s, PlayerShopImpl.CODEC, registryAccess));
        serverShops.values().forEach(s -> s.saveIfNeeded(s, ServerShopImpl.CODEC, registryAccess));
        agents.values().forEach(PurchasingAgentImpl::saveIfNeeded);
    }

    public void onOfferAdded(TradeOfferEvent.AfterAdd event) {
        globalOfferMap.put(event.getOffer().getOfferId(), event.getOffer());

        if (event.getOffer().getShop().isServerShop() && FTBEconomyAPIImpl.INSTANCE.getServer().isPresent()) {
            PacketDistributor.sendToAllPlayers(new SyncTradeOffersMessage(List.of(event.getOffer()), SyncTradeOffersMessage.SyncOp.UPDATE, true));
        }
    }

    public void onOfferUpdated(TradeOfferEvent.AfterUpdate event) {
        if (event.getOffer().getShop().isServerShop() && FTBEconomyAPIImpl.INSTANCE.getServer().isPresent()) {
            PacketDistributor.sendToAllPlayers(new SyncTradeOffersMessage(List.of(event.getOffer()), SyncTradeOffersMessage.SyncOp.UPDATE, true));
        }
    }

    public void onOfferWithdrawn(TradeOfferEvent.Withdrawn event) {
        agents.values().forEach(agent -> agent.removeFromBasket(event.getOffer()));
        globalOfferMap.remove(event.getOffer().getOfferId());

        if (event.getOffer().getShop().isServerShop() && FTBEconomyAPIImpl.INSTANCE.getServer().isPresent()) {
            PacketDistributor.sendToAllPlayers(new SyncTradeOffersMessage(List.of(event.getOffer()), SyncTradeOffersMessage.SyncOp.REMOVE, true));
        }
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
                byShortName.keySet().stream().sorted().toList();
    }

    public Collection<TradeOffer> allServerOffers() {
        return serverShops.values().stream()
                .flatMap(shop -> shop.allOffers().stream())
                .collect(Collectors.toList());
    }
}
