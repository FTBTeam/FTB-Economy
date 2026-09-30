package dev.ftb.mods.ftbeconomy.client;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.client.gui.*;
import dev.ftb.mods.ftbeconomy.registry.ModMenuTypes;
import dev.ftb.mods.ftblibrary.util.client.ClientUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Mod(value = FTBEconomy.MOD_ID, dist = Dist.CLIENT)
public class FTBEconomyClient {
    public FTBEconomyClient(IEventBus modBus) {
        modBus.addListener(RegisterMenuScreensEvent.class, FTBEconomyClient::setupScreens);

        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, FTBEconomyClient::onLogout);
    }

    private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        SyncedResources.clear();
    }

    private static void setupScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.STOCK_MANAGER.get(), StockManagerScreen.Wrapper::new);
        event.register(ModMenuTypes.RECEIVING_STATION.get(), ReceivingStationScreen.Wrapper::new);
        event.register(ModMenuTypes.SHOP.get(), ShopScreen.Wrapper::new);
    }

    public static void openShopSelectionScreen(BlockPos pos, List<String> serverNames) {
//        Minecraft.getInstance().setScreen(new ShopSelectionScreenOLD(pos, serverNames));
    }

    public static void openCheckoutScreen(BlockPos pos) {
//        Minecraft.getInstance().setScreen(new CheckoutScreenOLD(pos));
    }

    public static void refreshGuiIfOpen() {
        refreshGuiIfOpen(null);
    }

    public static void refreshGuiIfOpen(@Nullable Component statusMsg) {
        SyncListeningScreen screen = ClientUtils.getCurrentGuiAs(SyncListeningScreen.class);
        if (screen != null) {
            screen.onDataSynced();
            if (statusMsg != null) {
                screen.notifyProblem(statusMsg);
            }
        } else if (statusMsg != null) {
            Minecraft.getInstance().player.displayClientMessage(statusMsg, false);
        }
    }

    public static void showShopSelectionPanel(BlockPos pos, List<String> shopNames) {
        AbstractEconomyScreen<?,?> screen = ClientUtils.getCurrentGuiAs(AbstractEconomyScreen.class);
        if (screen != null) {
            screen.showShopSelectionPanel(shopNames);
        }
    }
}
