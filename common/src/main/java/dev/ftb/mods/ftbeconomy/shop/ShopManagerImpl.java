package dev.ftb.mods.ftbeconomy.shop;

import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.ShopManager;
import org.jetbrains.annotations.NotNull;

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

    private boolean needsSave;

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

    private <T extends Shop> T getOrCreateShop(UUID shopId, Map<UUID,T> map, Function<UUID,T> factory) {
        T shop = map.get(shopId);
        if (shop == null) {
            T newShop = factory.apply(shopId);
            map.put(shopId, newShop);
            markDirty();
            return newShop;
        } else {
            return shop;
        }
    }

    public void markDirty() {
        needsSave = true;
    }

    public void saveIfChanged() {
        if (needsSave) {
            // TODO save it!
            needsSave = false;
        }
    }

    public PurchasingAgent getOrCreatePurchasingAgent(UUID playerId) {
        return agents.computeIfAbsent(playerId, k -> new PurchasingAgentImpl(playerId));
    }
}
