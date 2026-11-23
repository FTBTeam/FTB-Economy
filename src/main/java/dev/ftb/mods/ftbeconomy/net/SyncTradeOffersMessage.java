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

/**
 * Sent by server when opening a shop GUI, when a trade offer has been edited, or when a player logs in (server shop
 * trades only).
 *
 * @param offers the offers to sync
 * @param op how to update the clientside view of the offers
 */
public record SyncTradeOffersMessage(Collection<TradeOffer> offers, SyncOp op, boolean serverShops) implements CustomPacketPayload {
    static final Type<SyncTradeOffersMessage> TYPE = new Type<>(FTBEconomyAPI.id("sync_trade_offers"));

    static final StreamCodec<RegistryFriendlyByteBuf, SyncTradeOffersMessage> STREAM_CODEC = StreamCodec.composite(
            TradeOfferImpl.STREAM_CODEC.apply(ByteBufCodecs.collection(ArrayList::new)), SyncTradeOffersMessage::offers,
            NeoForgeStreamCodecs.enumCodec(SyncOp.class), SyncTradeOffersMessage::op,
            ByteBufCodecs.BOOL, SyncTradeOffersMessage::serverShops,
            SyncTradeOffersMessage::new
    );

    static void handle(SyncTradeOffersMessage message, IPayloadContext ignoredContext) {
        SyncedResources.updateOffers(message.offers, message.op, message.serverShops);
        FTBEconomyClient.refreshGuiIfOpen();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public enum SyncOp {
        REPLACE_ALL,    // remove all clientside offers and replace with the synced list
        UPDATE,         // just replace with the synced list
        REMOVE          // remove all the synced offers, leave others in place
    }
}
