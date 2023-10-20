package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResourceKey;
import dev.ftb.mods.ftbeconomy.shop.PlayerShop;
import dev.ftb.mods.ftbeconomy.shop.ResourceStoreImpl;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ShopTest {
    @BeforeAll
    public static void setupAll() {
        Common.basicInit();
    }

    @Test
    @DisplayName("Test basic shop creation and stock adding")
    public void shopCreation() {
        Shop shop = FTBEconomyAPI.api().getOrCreatePlayerShop(Common.PLAYER1_ID);

        assertNotNull(shop);
        assertNotNull(shop.getStock());
        assertNotNull(shop.getPaymentReceivedStore());
        assertNotNull(shop.getPlayerPendingStore());

        assertEquals(shop, FTBEconomyAPI.api().getOrCreatePlayerShop(Common.PLAYER1_ID));
        assertNotEquals(shop, FTBEconomyAPI.api().getOrCreatePlayerShop(Common.PLAYER2_ID));

        ResourceStore stock = shop.getStock();
        Common.clearAndAddTestStock(stock);

        assertTrue(stock.adjustStock(FTBCoinResourceKey.INSTANCE, 500L));
        assertEquals(1000L, stock.getStoredAmount(FTBCoinResourceKey.INSTANCE));
        assertFalse(stock.adjustStock(FTBCoinResourceKey.INSTANCE, -2000L));
    }

    @Test
    @DisplayName("Test adding and withdrawing offers")
    public void offers() {
        Shop shop = FTBEconomyAPI.api().getOrCreatePlayerShop(Common.PLAYER1_ID);

        ResourceStore stock = shop.getStock();
        Common.clearAndAddTestStock(stock);

        TradeOffer offer = addTestOffer(shop);
        assertEquals(1, shop.allOffers().size());

        Set<TradeOffer> offerSet = shop.getTradesOffering(Common.STONE.get());
        assertEquals(offerSet.size(), 1);
        TradeOffer stoneOffer = offerSet.stream().findFirst().orElseThrow();
        assertEquals(stoneOffer.getOfferId(), offer.getOfferId());

        assertEquals(1, shop.getTradesAsking(FTBCoinResourceKey.INSTANCE).size());
        assertEquals(0, shop.getTradesOffering(Common.DIAMOND.get()).size());

        assertTrue(shop.withdrawOffer(offer, true));
        assertEquals(shop.allOffers().size(), 0);

        assertEquals(0, shop.getTradesOffering(Common.STONE.get()).size());

        assertFalse(shop.withdrawOffer(offer, true));

        assertEquals(0L, stock.getStoredAmount(Common.STONE.get()));
        // stone should have moved out of stock and into payment received
        assertEquals(123456L, shop.getPaymentReceivedStore().getStoredAmount(Common.STONE.get()));
    }

    @Test
    @DisplayName("Test shop/store/resource serialization/deserialization")
    public void serialization() {
        Shop shop = FTBEconomyAPI.api().getOrCreatePlayerShop(Common.PLAYER1_ID);

        ResourceStore stock = shop.getStock();
        Common.clearAndAddTestStock(stock);

        CompoundTag tag = ((ResourceStoreImpl) stock).toNBT();
        assertNotNull(tag);

        ResourceStore stock1 = ResourceStoreImpl.fromNBT(tag);
        assertNotNull(stock1);

        stock.getAllStored().keySet().forEach(key ->
                assertEquals(stock.getStoredAmount(key), stock1.getStoredAmount(key))
        );

        addTestOffer(shop);
        assertEquals(1, shop.allOffers().size());

        CompoundTag tag2 = ((PlayerShop) shop).toNBT();
        assertNotNull(tag2);

        PlayerShop shop2 = PlayerShop.fromNBT(tag2);
        assertNotNull(shop2);

        Set<TradeOffer> offerSet = shop2.getTradesOffering(Common.STONE.get());
        assertEquals(1, offerSet.size());

        PlayerShop shop3 = PlayerShop.fromNBT(new CompoundTag());
        assertNull(shop3);
    }

    private TradeOffer addTestOffer(Shop shop) {
        TradeResourceBundle offering = FTBEconomyAPI.api().makeBundle(List.of(
                Shipment.of(Common.STONE.get(), 500L)
        ));
        TradeResourceBundle asking = FTBEconomyAPI.api().makeBundle(List.of(
                Shipment.of(Common.DIAMOND.get(), 1L),
                Shipment.of(FTBCoinResourceKey.INSTANCE, 500L)
        ));
        Optional<TradeOffer> offer = shop.addOffer(offering, asking);
        assertTrue(offer.isPresent());
        return offer.get();
    }
}
