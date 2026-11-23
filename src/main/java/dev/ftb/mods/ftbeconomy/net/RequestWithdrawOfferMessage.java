package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/**
 * Sent by shop GUI when player clicks the Withdraw Offer button.
 */
public record RequestWithdrawOfferMessage(long offerId, boolean ejectUnusedStock) implements CustomPacketPayload {
    static final Type<RequestWithdrawOfferMessage> TYPE = new Type<>(FTBEconomyAPI.id("request_withdraw_offer"));
    static final StreamCodec<FriendlyByteBuf, RequestWithdrawOfferMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, RequestWithdrawOfferMessage::offerId,
            ByteBufCodecs.BOOL, RequestWithdrawOfferMessage::ejectUnusedStock,
            RequestWithdrawOfferMessage::new
    );

    static void handle(RequestWithdrawOfferMessage message, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer serverPlayer && serverPlayer.containerMenu instanceof ShopMenu menu) {
            menu.getConnectedShop().ifPresent(shop ->
                    shop.getOfferById(message.offerId).ifPresentOrElse(offer -> {
                        if (shop.withdrawOffer(offer, message.ejectUnusedStock)) {
                            PacketDistributor.sendToPlayer(serverPlayer, new SyncTradeOffersMessage(List.of(offer), SyncTradeOffersMessage.SyncOp.REMOVE, false));
                        }
                    }, () -> serverPlayer.displayClientMessage(Component.literal("Unknown offer ID " + message.offerId).withStyle(ChatFormatting.RED), false)));
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
