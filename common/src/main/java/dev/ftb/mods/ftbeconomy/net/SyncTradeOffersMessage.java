package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.client.util.GuiUtil;
import dev.ftb.mods.ftbeconomy.shop.TradeOfferImpl;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Collection;

public class SyncTradeOffersMessage extends BaseS2CMessage {
    private final Collection<? extends TradeOffer> offers;
    private final SyncOp op;

    public SyncTradeOffersMessage(Collection<? extends TradeOffer> offers, SyncOp op) {
        this.offers = offers;
        this.op = op;
    }

    public SyncTradeOffersMessage(FriendlyByteBuf buf) {
        offers = buf.readList(TradeOfferImpl.Serializer::fromNetwork);
        op = buf.readEnum(SyncOp.class);
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.SYNC_TRADE_OFFERS;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeCollection(offers, TradeOfferImpl.Serializer::toNetwork);
        buf.writeEnum(op);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        SyncedResources.updateOffers(offers, op);
        FTBEconomyClient.refreshGuiIfOpen();
    }

    public enum SyncOp {
        REPLACE,
        ADD,
        REMOVE
    }
}
