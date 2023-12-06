package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * Sent by shop GUI when player clicks the Withdraw Offer button.
 */
public class RequestWithdrawOfferMessage extends BaseC2SMessage {
    private final long offerId;
    private final boolean ejectUnusedStock;

    public RequestWithdrawOfferMessage(long offerId, boolean ejectUnusedStock) {
        this.offerId = offerId;
        this.ejectUnusedStock = ejectUnusedStock;
    }

    public RequestWithdrawOfferMessage(FriendlyByteBuf buf) {
        offerId = buf.readLong();
        ejectUnusedStock = buf.readBoolean();
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.REQUEST_WITHDRAW_OFFER;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeLong(offerId);
        buf.writeBoolean(ejectUnusedStock);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (context.getPlayer() instanceof ServerPlayer serverPlayer && serverPlayer.containerMenu instanceof ShopMenu menu) {
            menu.getConnectedShop().ifPresent(shop -> {
                shop.getOfferById(offerId).ifPresentOrElse(offer -> {
                    if (shop.withdrawOffer(offer, ejectUnusedStock)) {
                        new SyncTradeOffersMessage(List.of(offer), SyncTradeOffersMessage.SyncOp.REMOVE).sendTo(serverPlayer);
                    }
                }, () -> serverPlayer.displayClientMessage(Component.literal("Unknown offer ID " + offerId).withStyle(ChatFormatting.RED), false));
            });
        }
    }
}
