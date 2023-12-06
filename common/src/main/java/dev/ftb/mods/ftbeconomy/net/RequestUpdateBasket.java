package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Sent by client from shop GUI to update the amount of an offer in the basket
 */
public class RequestUpdateBasket extends BaseC2SMessage {
    private final long offerId;
    private final int count;

    public RequestUpdateBasket(long offerId, int count) {
        this.offerId = offerId;
        this.count = count;
    }

    public RequestUpdateBasket(FriendlyByteBuf buf) {
        offerId = buf.readLong();
        count = buf.readVarInt();
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.REQUEST_UPDATE_BASKET;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeLong(offerId);
        buf.writeVarInt(count);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (context.getPlayer() instanceof ServerPlayer serverPlayer && serverPlayer.containerMenu instanceof ShopMenu shopMenu) {
            shopMenu.getConnectedShop().ifPresent(shop -> {
                shop.getOfferById(offerId).ifPresentOrElse(offer -> {
                    PurchasingAgent purchasingAgent = FTBEconomyAPI.api().getPurchasingAgent(serverPlayer);
                    boolean added = purchasingAgent.addToBasket(offer, count);
                    SyncBasketMessage.syncTo(serverPlayer, added, added ? Component.empty() : purchasingAgent.getLastProblem());
                }, () -> serverPlayer.displayClientMessage(Component.literal("Unknown offer " + offerId).withStyle(ChatFormatting.RED), false));
            });
        }
    }
}
