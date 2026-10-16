package dev.ftb.mods.ftbeconomy.net;

import com.google.common.collect.Maps;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent.BasketEntry;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.shop.TradeOfferImpl;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;

public record SyncBasketMessage(Map<TradeOffer, BasketEntry> shoppingBasket, Optional<Component> statusMsg) implements CustomPacketPayload {
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncBasketMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(Maps::newHashMapWithExpectedSize, TradeOfferImpl.STREAM_CODEC, BasketEntry.STREAM_CODEC), SyncBasketMessage::shoppingBasket,
            ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC), SyncBasketMessage::statusMsg,
            SyncBasketMessage::new
    );
    static final Type<SyncBasketMessage> TYPE = new Type<>(FTBEconomyAPI.id("sync_basket"));

    static void handle(SyncBasketMessage message, IPayloadContext ignored) {
        SyncedResources.updateBasket(message.shoppingBasket);
        FTBEconomyClient.refreshGuiIfOpen(message.statusMsg.orElse(Component.empty()));
    }

    public static void syncTo(ServerPlayer player) {
        syncTo(player, null);
    }

    public static void syncTo(ServerPlayer player, @Nullable Component statusMsg) {
        PacketDistributor.sendToPlayer(player,
                new SyncBasketMessage(FTBEconomyAPI.api().getPurchasingAgent(player).getShoppingBasket(), Optional.ofNullable(statusMsg))
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
