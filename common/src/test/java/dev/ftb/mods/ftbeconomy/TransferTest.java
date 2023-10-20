package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.ResourceSink;
import dev.ftb.mods.ftbeconomy.api.resource.ResourceSource;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResourceKey;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TransferTest {
    @BeforeAll
    public static void setupAll() {
        Common.basicInit();
    }

    @Test
    @DisplayName("Basic test for ResourceSource")
    public void source() {
        FTBEconomyAPI.API api = FTBEconomyAPI.api();

        TradeResourceBundle bundle = api.makeBundle(List.of(
                Shipment.of(Common.DIAMOND.get(), 1L),
                Shipment.of(FTBCoinResourceKey.INSTANCE, 500L)
        ));

        Shop p1Shop = api.getOrCreatePlayerShop(Common.PLAYER1_ID);
        p1Shop.getStock().clear();

        ResourceSource p1Source = api.sourcesAndSinks().shopStockSource(Common.PLAYER1_ID);

        assertFalse(p1Source.hasTransaction());
        bundle.getResources().forEach(s ->
                assertFalse(p1Source.canProvide(s))
        );

        assertFalse(p1Source.extractResources(Shipment.of(Common.STONE.get(), 5L)));

        Common.clearAndAddTestStock(p1Shop.getStock());

        bundle.getResources().forEach(s ->
                assertTrue(p1Source.canProvide(s))
        );

        // test rolled-back transaction
        assertEquals(10L, p1Source.available(Common.DIAMOND.get()));
        p1Source.startTransaction();
        assertThrows(IllegalStateException.class, p1Source::startTransaction);
        assertTrue(p1Source.hasTransaction());
        assertTrue(p1Source.extractResources(Shipment.of(Common.DIAMOND.get(), 1L)));
        assertEquals(9L, p1Source.available(Common.DIAMOND.get()));
        assertFalse(p1Source.canProvide(Shipment.of(Common.DIAMOND.get(), 10L)));
        p1Source.rollback();
        assertEquals(10L, p1Source.available(Common.DIAMOND.get()));
        assertFalse(p1Source.hasTransaction());

        // test committed transaction
        assertEquals(10L, p1Source.available(Common.DIAMOND.get()));
        p1Source.startTransaction();
        assertTrue(p1Source.extractResources(Shipment.of(Common.DIAMOND.get(), 1L)));
        assertEquals(9L, p1Source.available(Common.DIAMOND.get()));
        p1Source.commit();
        assertEquals(9L, p1Source.available(Common.DIAMOND.get()));
        assertFalse(p1Source.hasTransaction());

        // test without transaction
        assertTrue(p1Source.extractResources(Shipment.of(Common.DIAMOND.get(), 4L)));
        assertEquals(5L, p1Source.available(Common.DIAMOND.get()));

        assertThrows(IllegalStateException.class, p1Source::rollback);
    }

    @Test
    @DisplayName("Test source -> sink transfers via TradeResourceBundle")
    public void transfer() {
        FTBEconomyAPI.API api = FTBEconomyAPI.api();

        TradeResourceBundle bundle = api.makeBundle(List.of(
                Shipment.of(Common.DIAMOND.get(), 1L),
                Shipment.of(FTBCoinResourceKey.INSTANCE, 500L)
        ));

        Shop p1Shop = api.getOrCreatePlayerShop(Common.PLAYER1_ID);
        p1Shop.getStock().clear();

        ResourceSource p1Source = api.sourcesAndSinks().shopStockSource(Common.PLAYER1_ID);
        ResourceSink p2Sink = api.sourcesAndSinks().shopStockSink(Common.PLAYER2_ID);

        // should fail, source has no resources
        assertFalse(bundle.transfer(p1Source, p2Sink));

        Common.clearAndAddTestStock(p1Shop.getStock());

        // should succeed, source has all the resource it needs
        assertTrue(bundle.transfer(p1Source, p2Sink));

        assertEquals(9L, p1Source.available(Common.DIAMOND.get()));
        assertEquals(0L, p1Shop.getStock().getStoredAmount(FTBCoinResourceKey.INSTANCE));

        Shop p2Shop = api.getOrCreatePlayerShop(Common.PLAYER2_ID);
        assertEquals(1L, p2Shop.getStock().getStoredAmount(Common.DIAMOND.get()));
        assertEquals(500L, p2Shop.getStock().getStoredAmount(FTBCoinResourceKey.INSTANCE));
        assertEquals(0L, p2Shop.getStock().getStoredAmount(Common.STONE.get()));

        // should fail, source now has diamonds, but no ftbcoin
        assertFalse(bundle.transfer(p1Source, p2Sink));

        // stock should be unchanged (last transfer failed, so no diamonds transferred!)
        assertEquals(9L, p1Shop.getStock().getStoredAmount(Common.DIAMOND.get()));
        assertEquals(0L, p1Shop.getStock().getStoredAmount(FTBCoinResourceKey.INSTANCE));
        assertEquals(1L, p2Shop.getStock().getStoredAmount(Common.DIAMOND.get()));
        assertEquals(500L, p2Shop.getStock().getStoredAmount(FTBCoinResourceKey.INSTANCE));
    }

}
