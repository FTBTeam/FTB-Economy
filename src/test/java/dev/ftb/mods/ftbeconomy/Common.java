package dev.ftb.mods.ftbeconomy;

import dev.ftb.mods.ftbeconomy.api.FTBEconomyAPI;
import dev.ftb.mods.ftbeconomy.api.account.Account;
import dev.ftb.mods.ftbeconomy.api.account.PlayerAccount;
import dev.ftb.mods.ftbeconomy.api.resource.Shipment;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResource;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResourceBundle;
import dev.ftb.mods.ftbeconomy.api.resource.TradeResources;
import dev.ftb.mods.ftbeconomy.api.shop.*;
import dev.ftb.mods.ftbeconomy.resource.keys.FTBCoinResource;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Common {
    static final UUID PLAYER1_ID = UUID.fromString("e5d2d00a-c77e-40b2-abb9-95ea6cc5a717");
    static final UUID PLAYER2_ID = UUID.fromString("3b6f5557-b5f9-4265-8c6f-923073b48088");
    static final UUID PLAYER3_ID = UUID.fromString("b11910fb-3562-4907-becd-f71f181f6d38");
    static final String SERVER1_NAME = "server1";

    static final List<UUID> PLAYER_IDS = List.of(PLAYER1_ID, PLAYER2_ID, PLAYER3_ID);

    // builtin registries are bootstrapped but there is no dynamic registry access available in testing
    // so do not add any items which require that, e.g. enchanted items
    static final TradeResource STONE = TradeResources.item(Items.STONE);
    static final TradeResource DIAMOND = TradeResources.item(Items.DIAMOND);
    static final TradeResource SWORD = TradeResources.item(Items.IRON_SWORD);
    static final TradeResource DAMAGED_SWORD = TradeResources.item(damagedSword());
    static final TradeResource COBBLE = TradeResources.item(Items.COBBLESTONE);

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
        Shop server1Shop = api.getShopManager().getServerShopByName(SERVER1_NAME).orElseGet(() ->
                api.getShopManager().createServerShop(SERVER1_NAME, Component.literal("Server1 Shop")));
        assertTrue(server1Shop.isServerShop());

        // reset everything to a known state
        PLAYER_IDS.forEach(p -> clearAccount(PlayerAccount.forPlayer(p)));
        PLAYER_IDS.forEach(p -> {
            clearAccount(PlayerAccount.forPlayer(p));
            Shop.forPlayer(p).clearAll();
            PurchasingAgent.forPlayer(p).clearBasket();
        });
        api.getShopManager().getServerShop(server1Shop.getOwnerId()).orElseThrow().clearAll();
        server1Shop.getStock().adjustStock(COBBLE, 1000);

        addTestStock1(Shop.forPlayer(PLAYER1_ID).getStock());
        addTestStock2(Shop.forPlayer(PLAYER2_ID).getStock());

        PlayerAccount.forPlayer(PLAYER2_ID).depositFunds(20_000L);
        PlayerAccount.forPlayer(PLAYER3_ID).depositFunds(300L);

        addTestOffer1(Shop.forPlayer(PLAYER1_ID));
        addTestOffer2(Shop.forPlayer(PLAYER1_ID));

        addTestOfferServer1(api.getShopManager().getServerShop(server1Shop.getOwnerId()).orElseThrow());
    }

    private static void clearAccount(Account account) {
        if (account.getBalance() > 0L) {
            account.withdrawFunds(account.getBalance());
        }
    }

    static void addTestStock1(ResourceStore stock) {
        assertTrue(stock.adjustStock(FTBCoinResource.INSTANCE, 500L));
        assertTrue(stock.adjustStock(STONE, 123456L));
        assertTrue(stock.adjustStock(DIAMOND, 10L));
        assertTrue(stock.adjustStock(SWORD, 5L));
        assertTrue(stock.adjustStock(DAMAGED_SWORD, 1L));

        assertEquals(500L, stock.getStoredAmount(TradeResources.ftbCoin()));
        assertEquals(123456L, stock.getStoredAmount(STONE));
        assertEquals(10L, stock.getStoredAmount(DIAMOND));
        assertEquals(5L, stock.getStoredAmount(SWORD));
        assertEquals(1L, stock.getStoredAmount(DAMAGED_SWORD));
    }

    private static void addTestStock2(ResourceStore stock) {
        stock.adjustStock(FTBCoinResource.INSTANCE, 100_000L);
        stock.adjustStock(Common.DIAMOND, 10L);
        stock.adjustStock(Common.SWORD, 1L);

        assertEquals(100_000L, stock.getStoredAmount(TradeResources.ftbCoin()));
        assertEquals(10L, stock.getStoredAmount(DIAMOND));
        assertEquals(1L, stock.getStoredAmount(SWORD));
    }

    private static void addTestOfferServer1(ServerShop shop) {
        shop.addOffer(TradeOffer.builder(shop,
                TradeResourceBundle.of(Shipment.of(COBBLE, 64)),
                TradeResourceBundle.of(Shipment.of(TradeResources.ftbCoin(), 2))
        ).infinite(true).build());
    }

    static void addTestOffer1(Shop shop) {
        TradeResourceBundle offering = TradeResourceBundle.of(List.of(
                Shipment.of(Common.STONE, 500L)
        ));
        TradeResourceBundle asking = TradeResourceBundle.of(List.of(
                Shipment.of(Common.DIAMOND, 1L),
                Shipment.of(FTBCoinResource.INSTANCE, 500L)
        ));
        Optional<TradeOffer> offer = shop.addOffer(TradeOffer.create(shop, offering, asking));
        assertTrue(offer.isPresent());
    }

    static void addTestOffer2(Shop shop) {
        TradeResourceBundle offering = TradeResourceBundle.of(List.of(
                Shipment.of(Common.DAMAGED_SWORD, 1L)
        ));
        TradeResourceBundle asking = TradeResourceBundle.of(List.of(
                Shipment.of(Common.SWORD, 1L),
                Shipment.of(FTBCoinResource.INSTANCE, 100_000L)
        ));
        Optional<TradeOffer> offer = shop.addOffer(TradeOffer.create(shop, offering, asking));
        assertTrue(offer.isPresent());
    }
}
