package dev.ftb.mods.ftbeconomy.net;

import com.google.common.collect.Maps;
import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.MessageType;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent.BasketEntry;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import dev.ftb.mods.ftbeconomy.client.SyncedResources;
import dev.ftb.mods.ftbeconomy.shop.PurchasingAgentImpl;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public record SyncBasketMessage(Map<? extends TradeOffer, BasketEntry> shoppingBasket, Component statusMsg) implements CustomPacketPayload {
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncBasketMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(Maps::newHashMapWithExpectedSize, PurchasingAgentImpl.BASKET_STREAM_CODEC, BasketEntry.STREAM_CODEC), SyncBasketMessage::shoppingBasket,
            ComponentSerialization.STREAM_CODEC, SyncBasketMessage::statusMsg,
            SyncBasketMessage::new
    );
    private static final Type<SyncBasketMessage> TYPE = new Type<>(FTBEconomyAPI.rl("sync_basket"));

    public SyncBasketMessage(Map<? extends TradeOffer, BasketEntry> shoppingBasket, @Nullable Component statusMsg) {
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

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
