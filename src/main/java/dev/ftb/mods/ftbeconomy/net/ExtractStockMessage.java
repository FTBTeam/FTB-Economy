package dev.ftb.mods.ftbeconomy.net;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.registry.menu.ReceivingStationMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent from Receiving Station gui when the extract button is pressed on a resource
 */
public class ExtractStockMessage extends AbstractC2SResourceMessage {
    static final Type<ExtractStockMessage> TYPE = new Type<>(FTBEconomyAPI.id("extract_stock"));
    static final StreamCodec<RegistryFriendlyByteBuf, ExtractStockMessage> STREAM_CODEC
            = AbstractC2SResourceMessage.streamCodec(ExtractStockMessage::new);

    public ExtractStockMessage(TradeResourceKey key, long amount) {
        super(key, amount);
    }

    public static void handle(ExtractStockMessage message, IPayloadContext context) {
        var key = message.key;
        var amount = message.amount;

        if (key != null && context.player() instanceof ServerPlayer sp && sp.containerMenu instanceof ReceivingStationMenu menu) {
            FTBEconomy.LOGGER.info("extract stock {} {} x {}", context.player().getGameProfile().getName(), amount, key);
            menu.getConnectedShop().ifPresent(shop -> {
                ResourceStore received = shop.getPaymentReceivedStore();
                long toExtract = amount < 0 ? received.getStoredAmount(key) : Math.min(received.getStoredAmount(key), amount);
                if (toExtract > 0) {
                    key.createShipment(toExtract)
                            .deliverToPlayer(sp, false)
                            .onSuccess(transferContext -> {
                                received.adjustStock(key, -transferContext.transferred());
                                transferContext.apply();
                                sp.getInventory().setChanged();
                            });
                }
            });
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
