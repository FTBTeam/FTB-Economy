package dev.ftb.mods.ftbeconomy.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.MessageType;
import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.registry.menu.StockManagerMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

/**
 * Sent from Stock Manager gui when the eject button is pressed on a resource
 */
public class EjectStockMessage extends AbstractC2SResourceMessage {
    public EjectStockMessage(TradeResourceKey<?> key, long amount) {
       super(key, amount);
    }

    public EjectStockMessage(FriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public MessageType getType() {
        return FTBEconomyNet.EJECT_STOCK;
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (key != null && context.getPlayer() instanceof ServerPlayer sp && sp.containerMenu instanceof StockManagerMenu menu) {
            FTBEconomy.LOGGER.info("eject stock {} {} x {}", context.getPlayer().getGameProfile().getName(), amount, key);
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
