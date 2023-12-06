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

import java.util.Map;

public class SyncBasketMessage extends BaseS2CMessage {
    private final boolean success;
    private final Map<? extends TradeOffer, PurchasingAgent.BasketEntry> shoppingBasket;
    private final Component problem;

    public SyncBasketMessage(boolean success, Map<? extends TradeOffer, PurchasingAgent.BasketEntry> shoppingBasket, Component problem) {
        this.success = success;
        this.shoppingBasket = shoppingBasket;
        this.problem = problem;
    }

    public SyncBasketMessage(FriendlyByteBuf buf) {
        success = buf.readBoolean();
        shoppingBasket = PurchasingAgentImpl.readBasket(buf);
        problem = success ? Component.empty() : buf.readComponent();
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.SYNC_BASKET;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(success);
        PurchasingAgentImpl.writeBasket(buf, shoppingBasket);
        if (!success) buf.writeComponent(problem);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        SyncedResources.updateBasket(shoppingBasket);
        FTBEconomyClient.refreshGuiIfOpen(problem);
    }

    public static void syncTo(ServerPlayer player, boolean success, Component problem) {
        new SyncBasketMessage(success, FTBEconomyAPI.api().getPurchasingAgent(player).getShoppingBasket(), problem).sendTo(player);
    }
}
