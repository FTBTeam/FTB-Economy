package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResource;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResource;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PurchaseTest {
    static FTBEconomyAPI.API api;

    @BeforeAll
    public static void setupAll() {
        api = Common.basicInit();
    }

    @BeforeEach
    public void setupTest() {
        Common.setupTestEnvironment();
    }

    @Test
    @DisplayName("Test shopping baskets")
    public void testBaskets() {
        Shop p1Shop = Shop.forPlayer(Common.PLAYER1_ID);

        TradeOffer stoneOffer = p1Shop.getTradesOffering(Common.STONE).stream().findFirst().orElseThrow();

        assertTrue(stoneOffer.offering().shipments().getFirst().resource() instanceof ItemTradeResource itr
                && itr.getStack().getItem() == Blocks.STONE.asItem());

        PurchasingAgent p2Agent = PurchasingAgent.forPlayer(Common.PLAYER2_ID);
        PurchasingAgent p3Agent = PurchasingAgent.forPlayer(Common.PLAYER3_ID);

        // should fail, PLAYER3 has no resources in stock
        assertFalse(p3Agent.addToBasket(stoneOffer, 1));

        // should succeed, PLAYER2 has the resources
        assertTrue(p2Agent.addToBasket(stoneOffer, 1));

        // ensure stone was moved from stock to reserved
        assertEquals(123456L - 500L, p1Shop.getStock().getStoredAmount(Common.STONE));
        assertEquals(500L, p1Shop.getReservedStore(Common.PLAYER2_ID).getStoredAmount(Common.STONE));
        assertEquals(0L, p1Shop.getReservedStore(Common.PLAYER3_ID).getStoredAmount(Common.STONE));

        // should fail, PLAYER1 doesn't have enough stone in stock for this
        assertFalse(p2Agent.addToBasket(stoneOffer, 1000));

        assertTrue(p2Agent.removeFromBasket(stoneOffer));

        // ensure stone was moved back from reserved to stock
        assertTrue(p2Agent.getShoppingBasket().isEmpty());
        assertEquals(123456L, p1Shop.getStock().getStoredAmount(Common.STONE));
        assertEquals(0L, p1Shop.getReservedStore(Common.PLAYER2_ID).getStoredAmount(Common.STONE));

        // ensure offer is removed from baskets if withdrawn
        assertTrue(p2Agent.addToBasket(stoneOffer, 10));
        assertTrue(p1Shop.withdrawOffer(stoneOffer, true));
        assertTrue(p2Agent.getShoppingBasket().isEmpty());

        // ensure stock was ejected to payment-received
        assertEquals(0L, p1Shop.getStock().getStoredAmount(Common.STONE));
        assertEquals(123456L, p1Shop.getPaymentReceivedStore().getStoredAmount(Common.STONE));
    }

    @Test
    @DisplayName("Test purchasing an order")
    public void testPurchase() {
        Shop p1Shop = Shop.forPlayer(Common.PLAYER1_ID);
        Shop p2Shop = Shop.forPlayer(Common.PLAYER2_ID);

        TradeOffer offer = p1Shop.getTradesOffering(Common.STONE).stream().findFirst().orElseThrow();
        TradeOffer offer2 = p1Shop.getTradesOffering(Common.DAMAGED_SWORD).stream().findFirst().orElseThrow();

        // player 2 is buying from player 1's shop: 5 units of [500 stone for 1 diamond & 500 ftbcoin]
        //   and 1 unit of [1 damaged sword for 1 sword and 100000 ftbcoin] (player 2 is an idiot :P )
        PurchasingAgent p2Agent = PurchasingAgent.forPlayer(Common.PLAYER2_ID);

        // ftbcoin in player 2's account should be taken first when they pay
        PlayerAccount p2Account = PlayerAccount.forPlayer(Common.PLAYER2_ID);
        assertEquals(20_000L, p2Account.getBalance());

        // player 3 can't afford to add offer to basket
        PurchasingAgent p3Agent = PurchasingAgent.forPlayer(Common.PLAYER3_ID);
        assertFalse(p3Agent.addToBasket(offer, 1));

        // nothing in basket yet, should be a no-op
        var result = p2Agent.completePurchase(p1Shop, true);
        assertEquals(0, result.offersTried());
        assertEquals(0, result.offersFulfilled());

        // ensure stock is reserved after basket addition
        assertTrue(p2Agent.addToBasket(offer, 5));
        assertTrue(p2Agent.addToBasket(offer2, 1));
        assertEquals(5 * 500L, p1Shop.getReservedStore(Common.PLAYER2_ID).getStoredAmount(Common.STONE));

        // check consistency of basket
        assertEquals(2, p2Agent.getShoppingBasket().size());
        assertEquals(2, p2Agent.getShoppingBasket(p1Shop.getOwnerId()).size());
        assertEquals(0, p2Agent.getShoppingBasket(p2Shop.getOwnerId()).size());

        // remove sword from player2's stock, so purchase won't be completed
        assertTrue(p2Shop.getStock().adjustStock(Common.SWORD, -1));

        // ensure 1 offer was removed from basket on purchase completion
        result = p2Agent.completePurchase(p1Shop, true);
        assertEquals(2, result.offersTried());
        assertEquals(1, result.offersFulfilled());
        assertEquals(1, p2Agent.getShoppingBasket().size());

        // ensure player 2 now has 500 stone pending
        assertEquals(5 * 500L, p2Shop.getPlayerPendingStore().getStoredAmount(Common.STONE));

        // ensure payment was taken from player 2 (no coins taken from stock; player's own account used)
        assertEquals(17_500L, p2Account.getBalance());
        assertEquals(100_000L, p2Shop.getStock().getStoredAmount(FTBCoinResource.INSTANCE));
        assertEquals(5L, p2Shop.getStock().getStoredAmount(Common.DIAMOND));

        // clean up
        p2Agent.clearBasket();
        p2Shop.getStock().clear();
        assertTrue(p2Account.withdrawFunds(p2Account.getBalance()));
    }

    @Test
    @DisplayName("Test an offer with infinite stock")
    public void testInfiniteStockOffer() {
        Shop serverShop = api.getShopManager().getServerShopByName(Common.SERVER1_NAME).orElseThrow();
        TradeOffer offer = serverShop.getTradesOffering(Common.COBBLE).stream().findFirst().orElseThrow();

        PurchasingAgent p2Agent = PurchasingAgent.forPlayer(Common.PLAYER2_ID);

        assertEquals(1000, serverShop.getStock().getStoredAmount(Common.COBBLE));

        assertTrue(p2Agent.addToBasket(offer, 10));
        var result = p2Agent.completePurchase(serverShop, false);
        assertEquals(1, result.offersTried());
        assertEquals(1, result.offersFulfilled());

        // should still be 1000 cobble (infinite stocked offer)
        assertEquals(1000, serverShop.getStock().getStoredAmount(Common.COBBLE));
    }
}
