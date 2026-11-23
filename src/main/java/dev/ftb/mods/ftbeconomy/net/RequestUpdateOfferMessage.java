package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.config.FTBEconomyServerConfig;
import dev.ftb.mods.ftbeconomy.net.SyncTradeOffersMessage.SyncOp;
import dev.ftb.mods.ftbeconomy.registry.menu.ShopMenu;
import dev.ftb.mods.ftbeconomy.shop.TradeOfferImpl;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/**
 * Sent by shop GUI when resources in an existing trade offer are being edited, or when a new offer is being added.
 * Offer ID will be zero for a new offer, non-zero to update an existing offer.
 */
public record RequestUpdateOfferMessage(TradeOffer offer) implements CustomPacketPayload {
    static final Type<RequestUpdateOfferMessage> TYPE = new Type<>(FTBEconomyAPI.id("request_update_offer"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestUpdateOfferMessage> STREAM_CODEC = StreamCodec.composite(
            TradeOfferImpl.STREAM_CODEC, RequestUpdateOfferMessage::offer,
            RequestUpdateOfferMessage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RequestUpdateOfferMessage message, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer serverPlayer && serverPlayer.containerMenu instanceof ShopMenu shopMenu) {
            shopMenu.getConnectedShop().ifPresent(shop -> {
                if (message.offer.getShopId().equals(shop.getOwnerId()) && (shop.isServerShop() || !message.offer.isInfiniteOffer())) {
                    if (message.offer.getOfferId() == 0L) {
                        // adding a new offer
                        if (shop.allOffers().size() < FTBEconomyServerConfig.getMaxTradeOffers(shop)) {
                            TradeOffer.Builder builder = TradeOffer.builder(shop, message.offer.offering(), message.offer.asking())
                                    .infinite(message.offer.isInfiniteOffer())
                                    .gameStage(message.offer.getGameStage());
                            var toAdd = FTBEconomyAPI.api().makeTradeOffer(builder);
                            shop.addOffer(toAdd).ifPresent(newOffer ->
                                    PacketDistributor.sendToPlayer(serverPlayer, new SyncTradeOffersMessage(List.of(newOffer), SyncOp.UPDATE, false))
                            );
                        }
                    } else {
                        // updating an existing offer
                        if (shop.updateOffer(message.offer)) {
                            shop.getOfferById(message.offer.getOfferId()).ifPresent(updatedOffer ->
                                    PacketDistributor.sendToPlayer(serverPlayer, new SyncTradeOffersMessage(List.of(updatedOffer), SyncOp.UPDATE, false)));
                        }
                    }
                }
            });
        }
    }
}
