package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.NetworkManager;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent by server in response to a RequestGUIChangeMessage with op = OPEN_ADD_TRADE or OPEN_BASKET
 */
public record OpenNonMenuScreenMessage(BlockPos pos, RequestGUIChangeMessage.OpenOp op) implements CustomPacketPayload {
    static final Type<OpenNonMenuScreenMessage> TYPE = new Type<>(FTBEconomyAPI.id("open_non_menu_screen"));
    static final StreamCodec<FriendlyByteBuf, OpenNonMenuScreenMessage> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, OpenNonMenuScreenMessage::pos,
            NeoForgeStreamCodecs.enumCodec(RequestGUIChangeMessage.OpenOp.class), OpenNonMenuScreenMessage::op,
            OpenNonMenuScreenMessage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void handle(OpenNonMenuScreenMessage message, IPayloadContext ignored) {
        switch (message.op) {
            case OPEN_CHECKOUT -> FTBEconomyClient.openCheckoutScreen(message.pos);
            case OPEN_ADD_TRADE -> {
                // TODO
            }
            default -> {
                FTBEconomy.LOGGER.error("unsupported op {}", message.op);
            }
        }
    }
}
