package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Sent by server in response to a RequestGUIChangeMessage with op = OPEN_SHOP_SELECT
 */
public record OpenShopSelectMessage(Map<String, UUID> shopNames) implements CustomPacketPayload {
    static final Type<OpenShopSelectMessage> TYPE = new Type<>(FTBEconomyAPI.id("open_shop_select"));
    static final StreamCodec<FriendlyByteBuf, OpenShopSelectMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, UUIDUtil.STREAM_CODEC), OpenShopSelectMessage::shopNames,
            OpenShopSelectMessage::new
    );

    static void handle(OpenShopSelectMessage message, IPayloadContext ignored) {
        FTBEconomyClient.showShopSelectionMenu(message.shopNames);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
