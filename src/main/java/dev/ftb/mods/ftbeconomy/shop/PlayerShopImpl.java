package dev.ftb.mods.ftbeconomy.shop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.PlayerShop;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayerShopImpl extends AbstractShop implements PlayerShop {
    public static final String PLAYER_PATH = "player";

    public static final Codec<PlayerShopImpl> CODEC = RecordCodecBuilder.create(
            builder -> baseShopFields(builder).apply(builder, PlayerShopImpl::new)
    );

    public PlayerShopImpl(UUID ownerId, Component displayName) {
        super(ownerId, displayName);
    }

    private PlayerShopImpl(UUID ownerId, Component displayName, ResourceStore stock, ResourceStore paymentReceived, ResourceStore playerPending, Map<UUID, ResourceStore> reserved, Map<Long, TradeOfferImpl> offers) {
        super(ownerId, displayName, stock, paymentReceived, playerPending, reserved, offers);
    }

    @Override
    protected String getSaveSubPath() {
        return PLAYER_PATH;
    }

    @Override
    public void tryDeliverPendingResources(MinecraftServer server) {
        ServerPlayer sp = server.getPlayerList().getPlayer(getOwnerId());
        if (sp != null) {
            ResourceStore pending = getPlayerPendingStore();
            pending.stream().forEach(shipment -> {
                if (shipment.resource().getPlayerTransferHandler().isPresent()) {
                    shipment.deliverToPlayer(sp, false)
                            .onSuccess(transferContext -> {
                                pending.adjustStock(shipment.resource(), -transferContext.transferred());
                                transferContext.apply();
                                sp.getInventory().setChanged();
                            });
                } else {
                    pending.moveResources(getPaymentReceivedStore(), shipment);
                }
            });
        }
    }
}
