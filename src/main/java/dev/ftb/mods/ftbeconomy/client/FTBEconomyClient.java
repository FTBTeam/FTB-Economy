package dev.ftb.mods.ftbeconomy.client;

import dev.ftb.mods.ftbeconomy.FTBEconomy;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.client.FTBEconomyClientAPI;
import dev.ftb.mods.ftbeconomy.api.client.ShipmentSelectorFactory;
import dev.ftb.mods.ftbeconomy.api.client.event.RegisterShipmentCreatorEvent;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.client.gui.*;
import dev.ftb.mods.ftbeconomy.client.util.EconomyClientUtil;
import dev.ftb.mods.ftbeconomy.registry.ModMenuTypes;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResource;
import dev.ftb.mods.ftbeconomy.resource.keys.FluidTradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResource;
import dev.ftb.mods.ftbeconomy.resource.keys.PlayerXPResource;
import dev.ftb.mods.ftblibrary.config.FluidConfig;
import dev.ftb.mods.ftblibrary.config.ItemStackConfig;
import dev.ftb.mods.ftblibrary.config.ui.resource.ModalFluidStackSelector;
import dev.ftb.mods.ftblibrary.config.ui.resource.ModalItemStackSelector;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.GuiHelper;
import dev.ftb.mods.ftblibrary.ui.MenuScreenWrapper;
import dev.ftb.mods.ftblibrary.ui.ModalPanel;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.util.TextComponentUtils;
import dev.ftb.mods.ftblibrary.util.client.ClientUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

@Mod(value = FTBEconomy.MOD_ID, dist = Dist.CLIENT)
public class FTBEconomyClient implements FTBEconomyClientAPI {
    private static boolean selectorsInited = false;
    private static final Map<ResourceLocation, ShipmentSelectorFactory> tradeResourceSelectors = new ConcurrentHashMap<>();

    public FTBEconomyClient(IEventBus modBus) {
        FTBEconomyAPI._initClient(this);

        modBus.addListener(RegisterMenuScreensEvent.class, FTBEconomyClient::setupScreens);

        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, FTBEconomyClient::onLogout);
        NeoForge.EVENT_BUS.addListener(RegisterShipmentCreatorEvent.class, FTBEconomyClient::registerClientTradeResources);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Render.Post.class, FTBEconomyClient::onScreenRender);
    }

    private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        SyncedResources.clear();
    }

    private static void registerClientTradeResources(RegisterShipmentCreatorEvent event) {
        event.register(ItemTradeResource.ID, (parent, resource, amount, consumer) -> {
            ItemStackConfig config = EconomyClientUtil.createItemConfig(resource, amount);
            return new ModalItemStackSelector(parent, config, accepted -> {
                if (accepted) {
                    consumer.accept(Shipment.of(FTBEconomyAPI.api().makeItemResource(config.getValue()), config.getResource().getCount()));
                }
            });
        });

        event.register(FluidTradeResource.ID, (parent, resource, amount, consumer) -> {
            FluidConfig config = EconomyClientUtil.createFluidConfig(resource, amount);
            return new ModalFluidStackSelector(parent, config, accepted -> {
                if (accepted) {
                    FluidStack fluidStack = new FluidStack(config.getValue().getFluid(), (int) config.getResource().getCount());
                    consumer.accept(Shipment.of(FTBEconomyAPI.api().makeFluidResource(fluidStack), config.getResource().getCount()));
                }
            });
        });

        event.registerSimple(FTBCoinResource.ID);

        event.registerSimple(PlayerXPResource.ID);
    }

    private static void setupScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.STOCK_MANAGER.get(), StockManagerScreen.Wrapper::new);
        event.register(ModMenuTypes.RECEIVING_STATION.get(), ReceivingStationScreen.Wrapper::new);
        event.register(ModMenuTypes.SHOP.get(), ShopScreen.Wrapper::new);
    }

    private static void onScreenRender(ScreenEvent.Render.Post event) {
        if (shouldRenderBalanceOnScreen(event.getScreen()) && event.getScreen() instanceof AbstractContainerScreen<?> menuScreen) {
            // TODO some kind of mechanism to move this around?
            Component txt = FTBEconomyAPI.api().ftbCoinResource().getDescription(SyncedResources.getPlayerBalance());
            GuiGraphics graphics = event.getGuiGraphics();
            Font font = Minecraft.getInstance().font;
            int width = 25 + font.width(txt);
            int yPos = 4;
            int xPos = (event.getScreen().width - width) / 2;
            GuiHelper.drawHollowRect(graphics, xPos, yPos, width, 16, Color4I.rgb(0xb08000), true);
            GuiHelper.drawGradientRect(graphics, xPos + 1, yPos + 1, width - 2, 14, Color4I.rgb(0x806000), Color4I.BLACK);
            Icons.MONEY.draw(graphics, xPos + 4, yPos + 2, 12, 12);
            graphics.drawString(font, txt, xPos + 20, yPos + 1 + (16 - font.lineHeight) / 2, Color4I.WHITE.rgba());
        }
    }

    private static boolean shouldRenderBalanceOnScreen(Screen screen) {
        // TODO some kind of whitelist/blacklist config?
        return screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen
                || screen instanceof MenuScreenWrapper<?> w && w.getGui() instanceof AbstractEconomyScreen<?,?>;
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
            if (statusMsg != null && !TextComponentUtils.isComponentEmpty(statusMsg)) {
                screen.notifyProblem(statusMsg);
            }
        } else if (statusMsg != null && !TextComponentUtils.isComponentEmpty(statusMsg)) {
            Minecraft.getInstance().player.displayClientMessage(statusMsg, false);
        }
    }

    public static void showShopSelectionMenu(BlockPos pos, List<String> shopNames) {
        AbstractEconomyScreen<?,?> screen = ClientUtils.getCurrentGuiAs(AbstractEconomyScreen.class);
        if (screen != null) {
            screen.showShopSelectionPanel(shopNames);
        }
    }

    public static Optional<ShipmentSelectorFactory> getSelectorFactory(ResourceLocation id) {
        if (!selectorsInited) {
            NeoForge.EVENT_BUS.post(new RegisterShipmentCreatorEvent(tradeResourceSelectors::put));
            selectorsInited = true;
        }
        return Optional.ofNullable(tradeResourceSelectors.get(id));
    }

    @Override
    public ModalPanel createSimpleResourceSelectorModal(Panel parent, TradeResource resource, long amount, Consumer<Shipment> consumer) {
        return new SimpleResourceSelectorModal(parent, resource, amount, newAmount -> consumer.accept(new Shipment(resource, newAmount)));
    }
}
