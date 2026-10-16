package dev.ftb.mods.ftbeconomy.api.shop;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/**
 * Tracks all known shops on the server. Get an instance of this with {@link FTBEconomyAPI.API#getShopManager()}.
 */
public interface ShopManager {
    Optional<Shop> getShop(UUID shopId);

    Optional<PlayerShop> getPlayerShop(UUID playerId);

    Optional<ServerShop> getServerShop(UUID shopId);

    Optional<ServerShop> getServerShopByName(String shopName);

    @NotNull PlayerShop getOrCreatePlayerShop(UUID playerId, String playerName);

    @NotNull ServerShop createServerShop(String shortName, Component displayName);

    boolean deleteServerShop(ServerShop serverShop);

    Collection<PlayerShop> allPlayerShops();

    Collection<ServerShop> allServerShops();

    Optional<TradeOffer> getOfferById(long offerId);
}
