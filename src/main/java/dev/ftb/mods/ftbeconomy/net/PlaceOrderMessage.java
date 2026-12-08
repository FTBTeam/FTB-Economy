package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent by client when the "Place Order" button in the checkout screen is clicked
 */
public record PlaceOrderMessage(boolean directToPlayer) implements CustomPacketPayload {
    static final Type<PlaceOrderMessage> TYPE = new Type<>(FTBEconomyAPI.id("place_order"));
    public static final StreamCodec<FriendlyByteBuf, PlaceOrderMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, PlaceOrderMessage::directToPlayer,
            PlaceOrderMessage::new
    );

    static void handle(PlaceOrderMessage message, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer sp && sp.containerMenu instanceof ShopMenu shopMenu) {
            var result = FTBEconomyAPI.api().getPurchasingAgent(sp).completePurchase(shopMenu.getShopId(), message.directToPlayer);

            SyncBasketMessage.syncTo(sp, Component.translatable("ftbeconomy.message.basket.order_placed",
                    result.offersFulfilled(), result.offersTried()));
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
