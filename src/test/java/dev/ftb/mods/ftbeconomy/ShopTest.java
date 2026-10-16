package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResources;
import dev.ftb.mods.ftbeconomy.api.shop.PlayerShop;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResource;
import dev.ftb.mods.ftbeconomy.shop.PlayerShopImpl;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ShopTest {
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
    @DisplayName("Test basic shop creation and stock adding")
    public void shopCreation() {
        // note: all shop creation is done in Common.setupTestEnvironment()

        Shop p1Shop = Shop.forPlayer(Common.PLAYER1_ID);
        Shop p2Shop = Shop.forPlayer(Common.PLAYER2_ID);

        assertNotNull(p1Shop);
        assertNotNull(p1Shop.getStock());
        assertNotNull(p1Shop.getPaymentReceivedStore());
        assertNotNull(p1Shop.getPlayerPendingStore());

        assertEquals(p1Shop, Shop.forPlayer(Common.PLAYER1_ID));
        assertEquals(p1Shop, api.getPlayerShop(Common.PLAYER1_ID));
        assertNotEquals(p1Shop, p2Shop);

        ResourceStore stock = p1Shop.getStock();

        assertTrue(stock.adjustStock(FTBCoinResource.INSTANCE, 500L));
        assertEquals(1000L, stock.getStoredAmount(FTBCoinResource.INSTANCE));
        assertFalse(stock.adjustStock(FTBCoinResource.INSTANCE, -2000L));

        var offers = p1Shop.getTradesOffering(Common.STONE.get());
        assertEquals(1, offers.size());
        List<TradeOffer> offerList = new ArrayList<>(offers);
        assertTrue(offerList.getFirst().offering().shipments().contains(Shipment.of(Common.STONE.get(), 500)));
        assertTrue(offerList.getFirst().asking().shipments().contains(Shipment.of(Common.DIAMOND.get(), 1)));
    }

    @Test
    @DisplayName("Test adding and withdrawing offers")
    public void offers() {
        Shop shop = Shop.forPlayer(Common.PLAYER1_ID);
        ResourceStore stock = shop.getStock();

        // should be 2 offers right now
        assertEquals(2, shop.allOffers().size());

        // verify the offer that offers 500 stone
        Set<TradeOffer> offerSet = shop.getTradesOffering(Common.STONE.get());
        assertEquals(1, offerSet.size());
        TradeOffer stoneOffer = offerSet.stream().findFirst().orElseThrow();
        assertEquals(500L, stoneOffer.offering().getResourcesAsMap(1).get(Common.STONE.get()));

        // check that 2 offers ask for ftbcoin & no offers offer diamonds
        assertEquals(2, shop.getTradesAsking(TradeResources.ftbCoin()).size());
        assertEquals(0, shop.getTradesOffering(Common.DIAMOND.get()).size());

        // check the stone offer can be withdrawn
        assertTrue(shop.withdrawOffer(stoneOffer, true));
        assertEquals(1, shop.allOffers().size());
        assertEquals(0, shop.getTradesOffering(Common.STONE.get()).size());

        // withdrawing again should fail, offer is already gone
        assertFalse(shop.withdrawOffer(stoneOffer, true));

        // check stone was ejected from stock into payment-received
        assertEquals(0L, stock.getStoredAmount(Common.STONE.get()));
        assertEquals(123456L, shop.getPaymentReceivedStore().getStoredAmount(Common.STONE.get()));
    }

    @Test
    @DisplayName("Test shop/store/resource serialization/deserialization")
    public void serialization() {
        PlayerShop shop = Shop.forPlayer(Common.PLAYER1_ID);

        // we don't have registry access available so using a plain NbtOps here
        //  this is OK as long as we don't try to touch any dynamic registries (e.g. enchantments)
        var regOps = NbtOps.INSTANCE;

        // check serialization for a resource store
        ResourceStore stock = shop.getStock();
        Tag tag = ResourceStoreImpl.CODEC.encodeStart(regOps, stock).getOrThrow();
        assertNotNull(tag);
        assertTrue(tag instanceof CompoundTag c && !c.isEmpty());

        ResourceStore stock1 = ResourceStoreImpl.CODEC.parse(regOps, tag).getOrThrow();
        assertNotNull(stock1);

        stock.getAllStored().keySet().forEach(key ->
                assertEquals(stock.getStoredAmount(key), stock1.getStoredAmount(key))
        );

        // check serialization for a whole shop
        assertEquals(2, shop.allOffers().size());

        Tag tag2 = PlayerShopImpl.CODEC.encodeStart(regOps, (PlayerShopImpl) shop).getOrThrow();
        assertNotNull(tag2);

        PlayerShopImpl shop2 = PlayerShopImpl.CODEC.parse(regOps, tag2).getOrThrow();
        assertNotNull(shop2);

        assertEquals(2, shop2.allOffers().size());

        Set<TradeOffer> offerSet = shop2.getTradesOffering(Common.STONE.get());
        assertEquals(1, offerSet.size());

        assertEquals(shop.getStock().getAllStored().size(), shop2.getStock().getAllStored().size());
        shop.getStock().getAllStored().keySet().forEach(key ->
                assertEquals(shop.getStock().getStoredAmount(key), shop2.getStock().getStoredAmount(key))
        );

        // check deserialization from invalid nbt
        assertThrows(IllegalStateException.class, () -> PlayerShopImpl.CODEC.parse(regOps, new CompoundTag()).getOrThrow());
    }
}
