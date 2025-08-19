package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import dev.ftb.mods.ftbeconomy.client.FTBEconomyClient;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

import java.util.List;

/**
 * Sent by server in response to a RequestGUIChangeMessage with op = OPEN_SHOP_SELECT
 */
public class OpenShopSelectMessage extends BaseS2CMessage {
    private final BlockPos pos;
    private final List<String> shopNames;

    public OpenShopSelectMessage(BlockPos pos, List<String> shopNames) {
        this.pos = pos;
        this.shopNames = shopNames;
    }

    public OpenShopSelectMessage(FriendlyByteBuf buf) {
        pos = buf.readNullable(FriendlyByteBuf::readBlockPos);
        shopNames = buf.readList(FriendlyByteBuf::readUtf);
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.OPEN_SHOP_SELECT;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeNullable(pos, FriendlyByteBuf::writeBlockPos);
        buf.writeCollection(shopNames, FriendlyByteBuf::writeUtf);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        FTBEconomyClient.showShopSelectionPanel(pos, shopNames);
//        FTBEconomyClient.openShopSelectionScreen(pos, shopNames);
    }
}
