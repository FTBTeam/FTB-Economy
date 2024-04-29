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
    private final int adjustment;

    public RequestUpdateBasket(long offerId, int adjustment) {
        this.offerId = offerId;
        this.adjustment = adjustment;
    }

    public RequestUpdateBasket(FriendlyByteBuf buf) {
        offerId = buf.readLong();
        adjustment = buf.readVarInt();
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.REQUEST_UPDATE_BASKET;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeLong(offerId);
        buf.writeVarInt(adjustment);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (adjustment != 0 && context.getPlayer() instanceof ServerPlayer serverPlayer && serverPlayer.containerMenu instanceof ShopMenu shopMenu) {
            shopMenu.getConnectedShop().ifPresent(shop -> {
                shop.getOfferById(offerId).ifPresentOrElse(offer -> {
                    PurchasingAgent purchasingAgent = FTBEconomyAPI.api().getPurchasingAgent(serverPlayer);
                    boolean ok = adjustment > 0 ?
                            purchasingAgent.addToBasket(offer, adjustment) :
                            purchasingAgent.removeFromBasket(offer, -adjustment);
                    SyncBasketMessage.syncTo(serverPlayer, ok ? null : purchasingAgent.getLastProblem());
                }, () -> serverPlayer.displayClientMessage(Component.literal("Unknown offer " + offerId).withStyle(ChatFormatting.RED), false));
            });
        }
    }
}
