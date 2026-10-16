package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.shop.TradeOfferImpl;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.Collection;

public record SyncTradeOffersMessage(Collection<TradeOffer> offers, SyncOp op) implements CustomPacketPayload {
    static final Type<SyncTradeOffersMessage> TYPE = new Type<>(FTBEconomyAPI.id("sync_trade_offers"));

    static final StreamCodec<RegistryFriendlyByteBuf, SyncTradeOffersMessage> STREAM_CODEC = StreamCodec.composite(
            TradeOfferImpl.STREAM_CODEC.apply(ByteBufCodecs.collection(ArrayList::new)), SyncTradeOffersMessage::offers,
            NeoForgeStreamCodecs.enumCodec(SyncOp.class), SyncTradeOffersMessage::op,
            SyncTradeOffersMessage::new
    );

    static void handle(SyncTradeOffersMessage message, IPayloadContext context) {
        SyncedResources.updateOffers(message.offers, message.op);
        FTBEconomyClient.refreshGuiIfOpen();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public enum SyncOp {
        REPLACE_ALL,
        UPDATE,
        REMOVE
    }
}
