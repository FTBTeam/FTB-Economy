package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/**
 * Sent by server in response to a RequestGUIChangeMessage with op = OPEN_SHOP_SELECT
 */
public record OpenShopSelectMessage(BlockPos pos, List<String> shopNames) implements CustomPacketPayload {
    static final Type<OpenShopSelectMessage> TYPE = new Type<>(FTBEconomyAPI.id("open_shop_select"));
    static final StreamCodec<FriendlyByteBuf, OpenShopSelectMessage> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, OpenShopSelectMessage::pos,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), OpenShopSelectMessage::shopNames,
            OpenShopSelectMessage::new
    );

    static void handle(OpenShopSelectMessage message, IPayloadContext ignored) {
        FTBEconomyClient.showShopSelectionPanel(message.pos, message.shopNames);
//        FTBEconomyClient.openShopSelectionScreen(pos, shopNames);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
