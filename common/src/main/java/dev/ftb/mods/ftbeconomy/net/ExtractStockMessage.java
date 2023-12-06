package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.MessageType;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.registry.menu.ReceivingStationMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

/**
 * Sent from Receiving Station gui when the extract button is pressed on a resource
 */
public class ExtractStockMessage extends AbstractC2SResourceMessage {
    public ExtractStockMessage(TradeResourceKey<?> key, long amount) {
        super(key, amount);
    }

    public ExtractStockMessage(FriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.EXTRACT_STOCK;
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (key != null && context.getPlayer() instanceof ServerPlayer sp && sp.containerMenu instanceof ReceivingStationMenu menu) {
            FTBEconomy.LOGGER.info("extract stock {} {} x {}", context.getPlayer().getGameProfile().getName(), amount, key);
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
}
