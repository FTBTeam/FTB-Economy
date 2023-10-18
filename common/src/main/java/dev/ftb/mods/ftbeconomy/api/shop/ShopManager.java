package dev.ftb.mods.ftbeconomy.api.shop;

import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

public interface ShopManager {
    default Optional<Shop> getPlayerShop(Player player) {
        return getPlayerShop(player.getUUID());
    }

    Optional<Shop> getPlayerShop(UUID playerId);

    Optional<Shop> getServerShop(UUID shopId);

    @NotNull Shop getOrCreatePlayerShop(UUID playerId);

    @NotNull Shop getOrCreateServerShop(UUID shopId);
}
