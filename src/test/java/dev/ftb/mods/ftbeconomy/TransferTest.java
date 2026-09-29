package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.*;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TransferTest {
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
    @DisplayName("Basic test for ResourceSource")
    public void source() {
        TradeResourceBundle bundle = api.makeBundle(List.of(
                Shipment.of(Common.DIAMOND.get(), 1L),
                Shipment.of(FTBCoinResource.INSTANCE, 500L)
        ));


        Shop p1Shop = api.getOrCreatePlayerShop(Common.PLAYER1_ID);
        Shop p3Shop = api.getOrCreatePlayerShop(Common.PLAYER3_ID);

        ResourceSource p1Source = api.sourcesAndSinks().shopStockSource(p1Shop);
        ResourceSource p3Source = api.sourcesAndSinks().shopStockSource(p3Shop);

        assertFalse(p1Source.hasTransaction());
        assertFalse(p3Source.hasTransaction());
        bundle.getResources().forEach(s ->
                assertFalse(p3Source.canProvide(s))
        );

        assertFalse(p3Source.extractResources(Shipment.of(Common.STONE.get(), 5L)));

        bundle.getResources().forEach(s ->
                assertTrue(p1Source.canProvide(s))
        );

        // test rolled-back transaction
        assertEquals(10L, p1Source.available(Common.DIAMOND.get()));
        p1Source.startTransaction();
        assertThrows(IllegalStateException.class, p1Source::startTransaction);
        assertTrue(p1Source.hasTransaction());
        assertTrue(p1Source.extractResources(Shipment.of(Common.DIAMOND.get(), 1L)));
        assertTrue(p1Source.extractResources(Shipment.of(TradeResources.ftbCoin(), 150L)));
        assertEquals(9L, p1Source.available(Common.DIAMOND.get()));
        assertEquals(350L, p1Source.available(TradeResources.ftbCoin()));
        assertFalse(p1Source.canProvide(Shipment.of(Common.DIAMOND.get(), 10L)));
        p1Source.rollback();
        assertEquals(10L, p1Source.available(Common.DIAMOND.get()));
        assertEquals(500L, p1Source.available(TradeResources.ftbCoin()));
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
        TradeResourceBundle bundle = api.makeBundle(List.of(
                Shipment.of(Common.DIAMOND.get(), 1L),
                Shipment.of(FTBCoinResource.INSTANCE, 500L)
        ));

        Shop p1Shop = api.getOrCreatePlayerShop(Common.PLAYER1_ID);
        Shop p2Shop = api.getOrCreatePlayerShop(Common.PLAYER2_ID);
        Shop p3Shop = api.getOrCreatePlayerShop(Common.PLAYER3_ID);

        ResourceSource p1Source = api.sourcesAndSinks().shopStockSource(p1Shop);
        ResourceSink p2Sink = api.sourcesAndSinks().shopStockSink(p2Shop);
        ResourceSource p3Source = api.sourcesAndSinks().shopStockSource(p3Shop);

        // should fail, source has no resources
        assertFalse(bundle.transfer(p3Source, p2Sink));

        // should succeed, source has all the resource it needs
        assertTrue(bundle.transfer(p1Source, p2Sink));

        assertEquals(9L, p1Source.available(Common.DIAMOND.get()));
        assertEquals(0L, p1Shop.getStock().getStoredAmount(FTBCoinResource.INSTANCE));

        assertEquals(11L, p2Shop.getStock().getStoredAmount(Common.DIAMOND.get()));
        assertEquals(100_500L, p2Shop.getStock().getStoredAmount(FTBCoinResource.INSTANCE));
        assertEquals(0L, p2Shop.getStock().getStoredAmount(Common.STONE.get()));

        // should fail, source now has diamonds, but no ftbcoin
        assertFalse(bundle.transfer(p1Source, p2Sink));

        // stock should be unchanged (last transfer failed, so no diamonds transferred!)
        assertEquals(9L, p1Shop.getStock().getStoredAmount(Common.DIAMOND.get()));
        assertEquals(0L, p1Shop.getStock().getStoredAmount(FTBCoinResource.INSTANCE));
        assertEquals(11L, p2Shop.getStock().getStoredAmount(Common.DIAMOND.get()));
        assertEquals(100_500L, p2Shop.getStock().getStoredAmount(FTBCoinResource.INSTANCE));
    }

    @Test
    @DisplayName("Test the ResourceStore#moveResources() method")
    void moveResources() {
        TradeResourceBundle bundle = api.makeBundle(List.of(
                Shipment.of(Common.DIAMOND.get(), 1L),
                Shipment.of(Common.STONE.get(), 100_000L)
        ));

        Shop p1Shop = Shop.forPlayer(Common.PLAYER1_ID);
        ResourceStore stock = p1Shop.getStock();
        ResourceStore reserved = p1Shop.getReservedStore(Common.PLAYER1_ID);
        stock.clear();
        reserved.clear();

        assertFalse(stock.moveResources(reserved, Shipment.of(Common.SWORD.get(), 5), 1));

        Common.addTestStock1(stock);

        assertTrue(stock.moveResources(reserved, Shipment.of(FTBCoinResource.INSTANCE, 450L)));
        assertEquals(50L, stock.getStoredAmount(FTBCoinResource.INSTANCE));
        assertEquals(450L, reserved.getStoredAmount(FTBCoinResource.INSTANCE));

        assertFalse(reserved.moveResources(stock, Shipment.of(FTBCoinResource.INSTANCE, 500L)));
        assertEquals(50L, stock.getStoredAmount(FTBCoinResource.INSTANCE));
        assertEquals(450L, reserved.getStoredAmount(FTBCoinResource.INSTANCE));

        assertTrue(stock.moveResources(reserved, bundle));
        assertEquals(9L, stock.getStoredAmount(Common.DIAMOND.get()));
        assertEquals(1L, reserved.getStoredAmount(Common.DIAMOND.get()));
        assertEquals(23_456L, stock.getStoredAmount(Common.STONE.get()));
        assertEquals(100_000L, reserved.getStoredAmount(Common.STONE.get()));

        assertFalse(stock.moveResources(reserved, bundle));
        assertEquals(9L, stock.getStoredAmount(Common.DIAMOND.get()));
        assertEquals(1L, reserved.getStoredAmount(Common.DIAMOND.get()));
        assertEquals(23_456L, stock.getStoredAmount(Common.STONE.get()));
        assertEquals(100_000L, reserved.getStoredAmount(Common.STONE.get()));

        assertTrue(reserved.moveResources(stock, bundle));
        assertFalse(reserved.moveResources(stock, bundle));
    }
}
