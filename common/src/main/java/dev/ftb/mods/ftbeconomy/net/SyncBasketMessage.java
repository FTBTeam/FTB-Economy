package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.shop.PurchasingAgentImpl;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class SyncBasketMessage extends BaseS2CMessage {
    private final Map<? extends TradeOffer, PurchasingAgent.BasketEntry> shoppingBasket;
    private final Component statusMsg;

    public SyncBasketMessage(Map<? extends TradeOffer, PurchasingAgent.BasketEntry> shoppingBasket, @Nullable Component statusMsg) {
        this.shoppingBasket = shoppingBasket;
        this.statusMsg = statusMsg;
    }

    public SyncBasketMessage(FriendlyByteBuf buf) {
        shoppingBasket = PurchasingAgentImpl.readBasket(buf);
        statusMsg = buf.readNullable(FriendlyByteBuf::readComponent);
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.SYNC_BASKET;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        PurchasingAgentImpl.writeBasket(buf, shoppingBasket);
        buf.writeNullable(statusMsg, FriendlyByteBuf::writeComponent);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        SyncedResources.updateBasket(shoppingBasket);
        FTBEconomyClient.refreshGuiIfOpen(statusMsg);
    }

    public static void syncTo(ServerPlayer player, @Nullable Component statusMsg) {
        new SyncBasketMessage(FTBEconomyAPI.api().getPurchasingAgent(player).getShoppingBasket(), statusMsg).sendTo(player);
    }
}
