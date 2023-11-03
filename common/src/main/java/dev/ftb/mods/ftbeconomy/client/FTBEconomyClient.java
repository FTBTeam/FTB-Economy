package dev.ftb.mods.ftbeconomy.client;

import dev.architectury.event.events.client.ClientLifecycleEvent;
import dev.architectury.registry.menu.MenuRegistry;
import dev.ftb.mods.ftbeconomy.api.event.client.TradeResourceKeyIconEvent;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKey;
import dev.ftb.mods.ftbeconomy.client.gui.ReceivingStationScreen;
import dev.ftb.mods.ftbeconomy.client.gui.StockManagerScreen;
import dev.ftb.mods.ftbeconomy.registry.ModMenuTypes;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.FluidTradeResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResourceKey;
import dev.ftb.mods.ftbeconomy.resource.keys.PlayerXPResourceKey;
import dev.ftb.mods.ftblibrary.icon.*;
import dev.ftb.mods.ftblibrary.util.client.ClientUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

import java.util.Map;
import java.util.function.Function;

public class FTBEconomyClient {
    private static final Map<ResourceLocation, Function<TradeResourceKey<?>,Icon>> resourceKeyIcons = new Object2ObjectOpenHashMap<>();

    public static void init() {
        ClientLifecycleEvent.CLIENT_SETUP.register(FTBEconomyClient::clientSetup);

        TradeResourceKeyIconEvent.REGISTER_ICONS.register(FTBEconomyClient::registerIcons);
    }

    private static void clientSetup(Minecraft minecraft) {
        setupScreens();

        resourceKeyIcons.clear();
        TradeResourceKeyIconEvent.REGISTER_ICONS.invoker().accept(new TradeResourceKeyIconEvent(resourceKeyIcons::put));
    }

    private static void setupScreens() {
        MenuRegistry.registerScreenFactory(ModMenuTypes.STOCK_MANAGER.get(), StockManagerScreen::new);
        MenuRegistry.registerScreenFactory(ModMenuTypes.RECEIVING_STATION.get(), ReceivingStationScreen::new);
    }

    private static void registerIcons(TradeResourceKeyIconEvent event) {
        event.register(ItemTradeResourceKey.ID, Util.memoize(key ->
                ItemIcon.getItemIcon(ItemTradeResourceKey.getStack(key)))
        );
        event.register(FluidTradeResourceKey.ID, Util.memoize(key ->
                Icon.getIcon(ClientUtils.getStillTexture(FluidTradeResourceKey.getFluidStack(key)))
                        .withTint(Color4I.rgb(ClientUtils.getFluidColor(FluidTradeResourceKey.getFluidStack(key)))))
        );
        event.register(FTBCoinResourceKey.ID, Icons.MONEY_BAG);
        event.register(PlayerXPResourceKey.ID, ItemIcon.getItemIcon(Items.EXPERIENCE_BOTTLE));
    }

    public static Icon getResourceKeyIcon(TradeResourceKey<?> key) {
        return resourceKeyIcons.getOrDefault(key.getId(), k -> new ImageIcon(ImageIcon.MISSING_IMAGE))
                .apply(key);
    }
}
