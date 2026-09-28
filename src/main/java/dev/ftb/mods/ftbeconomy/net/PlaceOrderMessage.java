package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent by client when the "Place Order" button in the checkout screen is clicked
 */
public record PlaceOrderMessage(BlockPos pos) implements CustomPacketPayload {
    static final Type<PlaceOrderMessage> TYPE = new Type<>(FTBEconomyAPI.id("place_order"));
    public static final StreamCodec<FriendlyByteBuf, PlaceOrderMessage> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, PlaceOrderMessage::pos,
            PlaceOrderMessage::new
    );

    static void handle(PlaceOrderMessage message, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer sp && sp.containerMenu instanceof ShopMenu) {
            int nBasket = FTBEconomyAPI.api().getPurchasingAgent(sp).getShoppingBasket().size();
            int nSuccessful = FTBEconomyAPI.api().getPurchasingAgent(sp).completePurchase();

            SyncBasketMessage.syncTo(sp, Component.translatable("ftbeconomy.message.basket.order_placed", nSuccessful, nBasket));
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
