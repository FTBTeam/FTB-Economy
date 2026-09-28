package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceKeys;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResourceKey;
import dev.ftb.mods.ftbeconomy.shop.PlayerShopImpl;
import dev.ftb.mods.ftbeconomy.resource.ResourceStoreImpl;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
        Shop shop = api.getOrCreatePlayerShop(Common.PLAYER1_ID);

        assertNotNull(shop);
        assertNotNull(shop.getStock());
        assertNotNull(shop.getPaymentReceivedStore());
        assertNotNull(shop.getPlayerPendingStore());

        assertEquals(shop, Shop.forPlayer(Common.PLAYER1_ID));
        assertEquals(shop, api.getOrCreatePlayerShop(Common.PLAYER1_ID));
        assertNotEquals(shop, api.getOrCreatePlayerShop(Common.PLAYER2_ID));

        ResourceStore stock = shop.getStock();

        assertTrue(stock.adjustStock(FTBCoinResourceKey.INSTANCE, 500L));
        assertEquals(1000L, stock.getStoredAmount(FTBCoinResourceKey.INSTANCE));
        assertFalse(stock.adjustStock(FTBCoinResourceKey.INSTANCE, -2000L));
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
        assertEquals(offerSet.size(), 1);
        TradeOffer stoneOffer = offerSet.stream().findFirst().orElseThrow();
        assertEquals(500L, stoneOffer.offering().getResourcesAsMap(1).get(Common.STONE.get()));

        // check that 2 offers ask for ftbcoin & no offers offer diamonds
        assertEquals(2, shop.getTradesAsking(TradeResourceKeys.ftbCoin()).size());
        assertEquals(0, shop.getTradesOffering(Common.DIAMOND.get()).size());

        // check the stone offer can be withdrawn
        assertTrue(shop.withdrawOffer(stoneOffer, true));
        assertEquals(shop.allOffers().size(), 1);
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
        Shop shop = Shop.forPlayer(Common.PLAYER1_ID);

        var server = ServerLifecycleHooks.getCurrentServer();
        assertNotNull(server);
        RegistryOps<Tag> regOps = server.registryAccess().createSerializationContext(NbtOps.INSTANCE);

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
        PlayerShopImpl shop3 = PlayerShopImpl.CODEC.parse(regOps, new CompoundTag()).getOrThrow();
        assertNull(shop3);
    }
}
