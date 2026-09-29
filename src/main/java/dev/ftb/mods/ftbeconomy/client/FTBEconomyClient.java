package dev.ftb.mods.ftbeconomy.client;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyRegistries;
import dev.ftb.mods.ftbeconomy.api.event.client.TradeResourceIconEvent;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.client.gui.*;
import dev.ftb.mods.ftbeconomy.client.util.EconomyClientUtil;
import dev.ftb.mods.ftbeconomy.registry.ModMenuTypes;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResource;
import dev.ftb.mods.ftbeconomy.resource.keys.FluidTradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.PlayerXPResource;
import dev.ftb.mods.ftblibrary.icon.*;
import dev.ftb.mods.ftblibrary.util.client.ClientUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

@Mod(value = FTBEconomy.MOD_ID, dist = Dist.CLIENT)
public class FTBEconomyClient {
    private static final Map<ResourceLocation, Function<TradeResource,Icon>> resourceKeyIcons = new ConcurrentHashMap<>();

    public FTBEconomyClient(IEventBus modBus) {
        modBus.addListener(FMLClientSetupEvent.class, FTBEconomyClient::clientSetup);
        modBus.addListener(RegisterMenuScreensEvent.class, FTBEconomyClient::setupScreens);

        NeoForge.EVENT_BUS.addListener(TradeResourceIconEvent.class, FTBEconomyClient::registerIcons);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, FTBEconomyClient::onLogout);
    }

    private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        SyncedResources.clear();
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        resourceKeyIcons.clear();

        NeoForge.EVENT_BUS.post(new TradeResourceIconEvent(resourceKeyIcons::put));
    }

    private static void setupScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.STOCK_MANAGER.get(), StockManagerScreen.Wrapper::new);
        event.register(ModMenuTypes.RECEIVING_STATION.get(), ReceivingStationScreen.Wrapper::new);
        event.register(ModMenuTypes.SHOP.get(), ShopScreen.Wrapper::new);
    }

    private static void registerIcons(TradeResourceIconEvent event) {
        event.registerMemoized(ItemTradeResource.ID, key ->
                ItemIcon.getItemIcon(ItemTradeResource.getStackForKey(key))
        );
        event.registerMemoized(FluidTradeResource.ID, key ->
                Icon.getIcon(EconomyClientUtil.getStillTexture(FluidTradeResource.getFluidStackForKey(key)))
                        .withTint(Color4I.rgb(EconomyClientUtil.getFluidColor(FluidTradeResource.getFluidStackForKey(key))))
        );
        event.register(FTBCoinResource.ID, Icons.MONEY_BAG);
        event.register(PlayerXPResource.ID, ItemIcon.getItemIcon(Items.EXPERIENCE_BOTTLE));
    }

    public static Icon getResourceKeyIcon(TradeResource key) {
        var id = FTBEconomyRegistries.TRADE_RESOURCE_KEY_REGISTRY.getKey(key.type());
        if (id == null) {
            return Icon.empty();
        }
        return resourceKeyIcons.getOrDefault(id, k -> new ImageIcon(ImageIcon.MISSING_IMAGE))
                .apply(key);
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
