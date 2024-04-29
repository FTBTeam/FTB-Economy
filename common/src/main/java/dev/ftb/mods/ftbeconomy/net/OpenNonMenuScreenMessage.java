package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Sent by server in response to a RequestGUIChangeMessage with op = OPEN_ADD_TRADE or OPEN_BASKET
 */
public class OpenNonMenuScreenMessage extends BaseS2CMessage {
    private final BlockPos pos;
    private final RequestGUIChangeMessage.OpenOp op;

    public OpenNonMenuScreenMessage(BlockPos pos, RequestGUIChangeMessage.OpenOp op) {
        this.pos = pos;
        this.op = op;
    }

    public OpenNonMenuScreenMessage(FriendlyByteBuf buf) {
        pos = buf.readNullable(FriendlyByteBuf::readBlockPos);
        op = buf.readEnum(RequestGUIChangeMessage.OpenOp.class);
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.OPEN_NON_MENU_SCREEN;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeNullable(pos, FriendlyByteBuf::writeBlockPos);
        buf.writeEnum(op);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        switch (op) {
            case OPEN_CHECKOUT -> FTBEconomyClient.openCheckoutScreen(pos);
            case OPEN_ADD_TRADE -> {

            }
            default -> {
                FTBEconomy.LOGGER.error("unsupported op {}", op);
            }
        }
    }
}
