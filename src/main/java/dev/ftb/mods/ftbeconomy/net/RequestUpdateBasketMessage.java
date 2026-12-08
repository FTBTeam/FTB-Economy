package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent by client from shop GUI to update the amount of an offer in the basket
 */
public record RequestUpdateBasketMessage(long offerId, int adjustment) implements CustomPacketPayload {
    static final Type<RequestUpdateBasketMessage> TYPE = new Type<>(FTBEconomyAPI.id("request_update_basket"));
    public static final StreamCodec<FriendlyByteBuf, RequestUpdateBasketMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, RequestUpdateBasketMessage::offerId,
            ByteBufCodecs.VAR_INT, RequestUpdateBasketMessage::adjustment,
            RequestUpdateBasketMessage::new
    );

    static void handle(RequestUpdateBasketMessage message, IPayloadContext context) {
        if (message.adjustment != 0 && context.player() instanceof ServerPlayer serverPlayer && serverPlayer.containerMenu instanceof ShopMenu shopMenu) {
            shopMenu.getConnectedShop().ifPresent(shop -> {
                shop.getOfferById(message.offerId).ifPresentOrElse(offer -> {
                    if (offer.isGameStageOK(serverPlayer)) {
                        // game stage should always be OK at this point, unless client is doing something naughty
                        PurchasingAgent purchasingAgent = FTBEconomyAPI.api().getPurchasingAgent(serverPlayer);
                        boolean ok = message.adjustment > 0 ?
                                purchasingAgent.addToBasket(offer, message.adjustment) :
                                purchasingAgent.removeFromBasket(offer, -message.adjustment);
                        SyncBasketMessage.syncTo(serverPlayer, ok ? null : purchasingAgent.getLastProblem());
                    }
                }, () -> serverPlayer.displayClientMessage(Component.literal("Unknown offer " + message.offerId).withStyle(ChatFormatting.RED), false));
            });
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
