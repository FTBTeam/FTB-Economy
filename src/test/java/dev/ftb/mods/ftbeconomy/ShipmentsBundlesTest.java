package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResources;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResource;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ShipmentsBundlesTest {
    private static FTBEconomyAPI.API api;

    @BeforeAll
    public static void setupAll() {
        api = Common.basicInit();
    }

    @BeforeEach
    public void setupTest() {
        Common.setupTestEnvironment();
    }

    @Test
    @DisplayName("Shipment tests")
    void shipmentTests() {
        Shipment s1 = Shipment.of(Common.COBBLE, 64);
        assertEquals(64, s1.amount());
        assertTrue(s1.resource() instanceof ItemTradeResource itr && itr.getStack().getItem() == Items.COBBLESTONE);

        ResourceStore store = ResourceStore.createAdhocStore(List.of(s1));
        assertEquals(64, store.getStoredAmount(Common.COBBLE));

        var shipments = store.asShipmentList();
        assertEquals(1, shipments.size());
        assertEquals(Common.COBBLE, shipments.getFirst().resource());
    }

    @Test
    @DisplayName("Bundle tests")
    void bundleTests() {
        TradeResourceBundle b1 = TradeResourceBundle.of(
                Shipment.of(Common.DIAMOND, 2),
                Shipment.of(Common.STONE, 64),
                Shipment.of(TradeResources.playerXP(), 10)
        );
        ResourceStore store1 = ResourceStore.createAdhocStore(b1.multipleOf(5).shipments());
        ResourceStore store2 = ResourceStore.createAdhocStore();

        assertEquals(3, b1.shipments().size());
        assertEquals(10, store1.getStoredAmount(Common.DIAMOND));
        assertEquals(0, store1.getStoredAmount(Common.COBBLE));

        assertTrue(store1.moveResources(store2, b1, 1));
        assertEquals(8, store1.getStoredAmount(Common.DIAMOND));
        assertEquals(2, store2.getStoredAmount(Common.DIAMOND));

        assertFalse(store1.moveResources(store2, b1, 5));
        assertEquals(8, store1.getStoredAmount(Common.DIAMOND));
        assertEquals(256, store1.getStoredAmount(Common.STONE));

        store2.adjustStock(Common.STONE, -1);
        assertFalse(store2.moveResources(store1, b1, 1));
    }
}
