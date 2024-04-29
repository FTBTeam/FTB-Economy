package dev.ftb.mods.ftbeconomy.api.shop;

import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface ShopManager {
    default Optional<PlayerShop> getPlayerShop(Player player) {
        return getPlayerShop(player.getUUID());
    }

    Optional<PlayerShop> getPlayerShop(UUID playerId);

    Optional<ServerShop> getServerShop(UUID shopId);

    Optional<ServerShop> getServerShopByName(String shopName);

    @NotNull PlayerShop getOrCreatePlayerShop(UUID playerId);

    @NotNull ServerShop getOrCreateServerShop(UUID shopId);

    boolean deleteServerShop(ServerShop serverShop);

    Collection<PlayerShop> allPlayerShops();

    Collection<ServerShop> allServerShops();

    Optional<TradeOffer> getOfferById(long offerId);
}
