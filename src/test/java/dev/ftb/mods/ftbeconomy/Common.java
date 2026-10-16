package dev.ftb.mods.ftbeconomy;

import com.google.common.base.Suppliers;
import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.account.Account;
import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResources;
import dev.ftb.mods.ftbeconomy.api.shop.PurchasingAgent;
import dev.ftb.mods.ftbeconomy.api.shop.ResourceStore;
import dev.ftb.mods.ftbeconomy.api.shop.Shop;
import dev.ftb.mods.ftbeconomy.api.shop.TradeOffer;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResource;
import dev.ftb.mods.ftbeconomy.resource.keys.ItemTradeResource;
import dev.ftb.mods.ftbeconomy.shop.AbstractShop;
import net.minecraft.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Common {
    static final UUID PLAYER1_ID = UUID.fromString("e5d2d00a-c77e-40b2-abb9-95ea6cc5a717");
    static final UUID PLAYER2_ID = UUID.fromString("3b6f5557-b5f9-4265-8c6f-923073b48088");
    static final UUID PLAYER3_ID = UUID.fromString("b11910fb-3562-4907-becd-f71f181f6d38");

    static final List<UUID> PLAYER_IDS = List.of(PLAYER1_ID, PLAYER2_ID, PLAYER3_ID);

    // builtin registries are bootstrapped but there is no dynamic registry access available in testing
    // so do not add any items which require that, e.g. enchanted items
    static final Supplier<ItemTradeResource> STONE
            = Suppliers.memoize(() -> new ItemTradeResource(Items.STONE));
    static final Supplier<ItemTradeResource> DIAMOND
            = Suppliers.memoize(() -> new ItemTradeResource(Items.DIAMOND));
    static final Supplier<ItemTradeResource> SWORD
            = Suppliers.memoize(() -> new ItemTradeResource(Items.IRON_SWORD));
    static final Supplier<ItemTradeResource> DAMAGED_SWORD
            = Suppliers.memoize(() -> new ItemTradeResource(damagedSword()));

    static FTBEconomyAPI.API basicInit() {
        return FTBEconomyAPI.api();
    }

    private static ItemStack damagedSword() {
        return Util.make(new ItemStack(Items.IRON_SWORD), stack -> stack.setDamageValue(50));
    }

    static void setupTestEnvironment() {
        var api = FTBEconomyAPI.api();

        api.getOrCreatePlayerShop(Common.PLAYER1_ID, "player1");
        api.getOrCreatePlayerShop(Common.PLAYER2_ID, "player2");
        api.getOrCreatePlayerShop(Common.PLAYER3_ID, "player3");

        // reset everything to a known state
        PLAYER_IDS.forEach(p -> clearAccount(PlayerAccount.forPlayer(p)));
        PLAYER_IDS.forEach(p -> {
            clearAccount(PlayerAccount.forPlayer(p));
            ((AbstractShop) Shop.forPlayer(p)).clearAll();
            PurchasingAgent.forPlayer(p).clearBasket();
        });

        addTestStock1(Shop.forPlayer(PLAYER1_ID).getStock());
        addTestStock2(Shop.forPlayer(PLAYER2_ID).getStock());

        PlayerAccount.forPlayer(PLAYER2_ID).depositFunds(20_000L);
        PlayerAccount.forPlayer(PLAYER3_ID).depositFunds(300L);

        addTestOffer1(Shop.forPlayer(PLAYER1_ID));
        addTestOffer2(Shop.forPlayer(PLAYER1_ID));
    }

    private static void clearAccount(Account account) {
        if (account.getBalance() > 0L) {
            account.withdrawFunds(account.getBalance());
        }
    }

    static void addTestStock1(ResourceStore stock) {
        assertTrue(stock.adjustStock(FTBCoinResource.INSTANCE, 500L));
        assertTrue(stock.adjustStock(STONE.get(), 123456L));
        assertTrue(stock.adjustStock(DIAMOND.get(), 10L));
        assertTrue(stock.adjustStock(SWORD.get(), 5L));
        assertTrue(stock.adjustStock(DAMAGED_SWORD.get(), 1L));

        assertEquals(500L, stock.getStoredAmount(TradeResources.ftbCoin()));
        assertEquals(123456L, stock.getStoredAmount(STONE.get()));
        assertEquals(10L, stock.getStoredAmount(DIAMOND.get()));
        assertEquals(5L, stock.getStoredAmount(SWORD.get()));
        assertEquals(1L, stock.getStoredAmount(DAMAGED_SWORD.get()));
    }

    private static void addTestStock2(ResourceStore stock) {
        stock.adjustStock(FTBCoinResource.INSTANCE, 100_000L);
        stock.adjustStock(Common.DIAMOND.get(), 10L);
        stock.adjustStock(Common.SWORD.get(), 1L);

        assertEquals(100_000L, stock.getStoredAmount(TradeResources.ftbCoin()));
        assertEquals(10L, stock.getStoredAmount(DIAMOND.get()));
        assertEquals(1L, stock.getStoredAmount(SWORD.get()));
    }

    static void addTestOffer1(Shop shop) {
        TradeResourceBundle offering = TradeResourceBundle.of(List.of(
                Shipment.of(Common.STONE.get(), 500L)
        ));
        TradeResourceBundle asking = TradeResourceBundle.of(List.of(
                Shipment.of(Common.DIAMOND.get(), 1L),
                Shipment.of(FTBCoinResource.INSTANCE, 500L)
        ));
        Optional<TradeOffer> offer = shop.addOffer(offering, asking, false);
        assertTrue(offer.isPresent());
    }

    static void addTestOffer2(Shop shop) {
        TradeResourceBundle offering = TradeResourceBundle.of(List.of(
                Shipment.of(Common.DAMAGED_SWORD.get(), 1L)
        ));
        TradeResourceBundle asking = TradeResourceBundle.of(List.of(
                Shipment.of(Common.SWORD.get(), 1L),
                Shipment.of(FTBCoinResource.INSTANCE, 100_000L)
        ));
        Optional<TradeOffer> offer = shop.addOffer(offering, asking, false);
        assertTrue(offer.isPresent());
    }
}
