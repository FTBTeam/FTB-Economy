package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Sent by client when the "Place Order" button in the checkout screen is clicked
 */
public class PlaceOrderMessage extends BaseC2SMessage {
    private final BlockPos pos;

    public PlaceOrderMessage(BlockPos pos) {
        this.pos = pos;
    }

    public PlaceOrderMessage(FriendlyByteBuf buf) {
        pos = buf.readBlockPos();
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.PLACE_ORDER;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (context.getPlayer() instanceof ServerPlayer sp && sp.containerMenu instanceof ShopMenu) {
            int nBasket = FTBEconomyAPI.api().getPurchasingAgent(sp).getShoppingBasket().size();
            int nSuccessful = FTBEconomyAPI.api().getPurchasingAgent(sp).completePurchase();

            SyncBasketMessage.syncTo(sp, Component.translatable("ftbeconomy.message.basket.order_placed", nSuccessful, nBasket));
        }
    }
}
