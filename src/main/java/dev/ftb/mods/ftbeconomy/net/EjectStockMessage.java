package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.registry.menu.StockManagerMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent from Stock Manager gui when the eject button is pressed on a resource
 */
public class EjectStockMessage extends AbstractC2SResourceMessage {
    static final Type<EjectStockMessage> TYPE = new Type<>(FTBEconomyAPI.id("eject_stock"));
    static final StreamCodec<RegistryFriendlyByteBuf,EjectStockMessage> STREAM_CODEC
            = AbstractC2SResourceMessage.streamCodec(EjectStockMessage::new);

    public EjectStockMessage(TradeResourceKey key, long amount) {
       super(key, amount);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(EjectStockMessage message, IPayloadContext context) {
        var key = message.key;
        var amount = message.amount;

        if (key != null && context.player() instanceof ServerPlayer sp && sp.containerMenu instanceof StockManagerMenu menu) {
            FTBEconomy.LOGGER.info("eject stock {} {} x {}", context.player().getGameProfile().getName(), amount, key);
            menu.getShop().ifPresent(shop -> {
                ResourceStore stock = shop.getStock();
                long toEject = amount < 0 ? stock.getStoredAmount(key) : Math.min(amount, stock.getStoredAmount(key));
                if (toEject > 0) {
                    stock.moveResources(shop.getPaymentReceivedStore(), key.createShipment(toEject));
                }
            });
        }
    }
}
