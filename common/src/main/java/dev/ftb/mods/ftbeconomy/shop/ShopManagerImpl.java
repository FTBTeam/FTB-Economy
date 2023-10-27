package dev.ftb.mods.ftbeconomy.shop;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.ShopManager;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.impl.FTBEconomyAPIImpl;
import dev.ftb.mods.ftbeconomy.util.FileLoader;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

public enum ShopManagerImpl implements ShopManager {
    INSTANCE;

    private final Map<UUID, PlayerShop> playerShops = new HashMap<>();
    private final Map<UUID, ServerShop> serverShops = new HashMap<>();
    private final Map<UUID, PurchasingAgentImpl> agents = new HashMap<>();

    @Override
    public Optional<Shop> getPlayerShop(UUID playerId) {
        return Optional.ofNullable(playerShops.get(playerId));
    }

    @Override
    public Optional<Shop> getServerShop(UUID shopId) {
        return Optional.ofNullable(serverShops.get(shopId));
    }

    @Override
    @NotNull
    public Shop getOrCreatePlayerShop(UUID playerId) {
        return getOrCreateShop(playerId, playerShops, PlayerShop::new);
    }

    @Override
    @NotNull
    public Shop getOrCreateServerShop(UUID shopId) {
        return getOrCreateShop(shopId, serverShops, ServerShop::new);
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
        playerShops.clear();
        Path playerDir = getPath().resolve(PlayerShop.PLAYER_PATH);
        FileLoader.loadSNBTFiles(playerDir, playerShops, PlayerShop::fromNBT);

        serverShops.clear();
        Path serverDir = getPath().resolve(ServerShop.SERVER_PATH);
        FileLoader.loadSNBTFiles(serverDir, serverShops, ServerShop::fromNBT);
    }

    public void saveShops() {
        playerShops.values().forEach(AbstractShop::saveIfNeeded);
        serverShops.values().forEach(AbstractShop::saveIfNeeded);
    }

    public void onOfferWithdrawn(TradeOffer offer) {
        agents.values().forEach(agent -> agent.removeFromBasket(offer));
    }
}
